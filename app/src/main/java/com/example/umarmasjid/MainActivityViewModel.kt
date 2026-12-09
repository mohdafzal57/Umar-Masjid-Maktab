package com.example.umarmasjid

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.umarmasjid.core.data.preferences.DarkThemeConfig
import com.example.umarmasjid.core.data.preferences.PrayerSettingsPreferences
import com.example.umarmasjid.core.data.preferences.SystemSettingsPreferences
import com.example.umarmasjid.core.domain.repository.AuthRepository
import com.example.umarmasjid.core.domain.repository.AuthState
import com.example.umarmasjid.core.domain.repository.LocationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.net.URI
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    private val locationRepository: LocationRepository,
    private val preferences: PrayerSettingsPreferences,
    private val settings: SystemSettingsPreferences,
    private val authRepository: AuthRepository,
) : ViewModel() {

    val uiState: StateFlow<MainActivityUiState> =
        combine(
            authRepository.authState,
            settings.settings.map { it.darkThemeConfig },
            preferences.isLocationInitialized(),
            authRepository.passwordRecovery,
        ) { authState, darkThemeConfig, isLocationInitialized, passwordRecovery ->
            MainActivityUiState(
                authState = authState,
                darkThemeConfig = darkThemeConfig,
                isLocationInitialized = isLocationInitialized,
                isPasswordRecovery = passwordRecovery
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MainActivityUiState(),
        )


    fun handleDeepLink(deepLink: String?) {
        val uri = deepLink?.let { runCatching { URI.create(it) }.getOrNull() } ?: return
        if (uri.scheme != "umarmasjid" || uri.host != "auth") return

        viewModelScope.launch {
            authRepository.handleDeeplink(deepLink)
        }
    }

    fun fetchLocationOnce() {
        viewModelScope.launch {
            locationRepository.fetchAndSaveCurrentLocation()
        }
    }
}

data class MainActivityUiState(
    val authState: AuthState = AuthState.Initializing,
    val darkThemeConfig: DarkThemeConfig = DarkThemeConfig.FOLLOW_SYSTEM,
    val isLocationInitialized: Boolean? = null,
    val isPasswordRecovery: Boolean = false,
) {

    fun shouldKeepSplashScreen(): Boolean = authState is AuthState.Initializing

    fun shouldUseDarkTheme(
        isSystemDarkTheme: Boolean,
    ): Boolean {
        return when (darkThemeConfig) {
            DarkThemeConfig.FOLLOW_SYSTEM -> isSystemDarkTheme
            DarkThemeConfig.LIGHT -> false
            DarkThemeConfig.DARK -> true
        }
    }
}