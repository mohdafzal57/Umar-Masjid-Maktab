package com.example.umarmasjid.feature.authentication

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.umarmasjid.app.navigation.AuthenticationRoute
import com.example.umarmasjid.app.navigation.ConnectedRoute
import com.example.umarmasjid.app.navigation.UmarMasjidNavigator

fun EntryProviderScope<NavKey>.signUpNavigation(
    navigator: UmarMasjidNavigator
) {
    entry<AuthenticationRoute.SignupRoute> {
        SignUpScreen(
            onNavigateNext = { navigator.navigate(ConnectedRoute.HomeRoute) }
        )
    }
}
