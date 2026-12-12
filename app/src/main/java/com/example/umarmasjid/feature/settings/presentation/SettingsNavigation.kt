package com.example.umarmasjid.feature.settings.presentation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.umarmasjid.app.navigation.ConnectedRoute
import com.example.umarmasjid.app.navigation.UmarMasjidNavigator

fun EntryProviderScope<NavKey>.settingsNavigation(
    navigator: UmarMasjidNavigator
) {
    entry<ConnectedRoute.SettingsRoute> {
        SettingsScreen(
            onBack = { navigator.goBack() }
        )
    }
}
