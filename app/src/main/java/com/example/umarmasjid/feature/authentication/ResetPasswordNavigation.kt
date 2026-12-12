package com.example.umarmasjid.feature.authentication

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.umarmasjid.app.navigation.AuthenticationRoute
import com.example.umarmasjid.app.navigation.UmarMasjidNavigator

fun EntryProviderScope<NavKey>.resetPasswordNavigation(
    navigator: UmarMasjidNavigator
) {
    entry<AuthenticationRoute.ResetPasswordRoute> {
        ResetPasswordScreen(
            onNavigateBack = { navigator.goBack() }
        )
    }
}
