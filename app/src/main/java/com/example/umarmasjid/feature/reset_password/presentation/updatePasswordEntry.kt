package com.example.umarmasjid.feature.reset_password.presentation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.umarmasjid.app.navigation.AuthenticationRoute
import com.example.umarmasjid.app.navigation.ConnectedRoute
import com.example.umarmasjid.app.navigation.UmarMasjidNavigator

fun EntryProviderScope<NavKey>.updatePasswordEntry(
    navigator: UmarMasjidNavigator
) {
    entry<AuthenticationRoute.UpdatePasswordRoute> {
        UpdatePasswordScreen(
            onSuccessDone = {
                navigator.navigate(AuthenticationRoute)
            }
        )
    }
}
