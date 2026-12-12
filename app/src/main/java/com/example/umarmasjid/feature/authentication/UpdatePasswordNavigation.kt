package com.example.umarmasjid.feature.authentication

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.umarmasjid.app.navigation.AuthenticationRoute
import com.example.umarmasjid.app.navigation.ConnectedRoute
import com.example.umarmasjid.app.navigation.UmarMasjidNavigator

fun EntryProviderScope<NavKey>.updatePasswordNavigation(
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
