package com.example.umarmasjid.feature.sync.presentation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.umarmasjid.app.navigation.ConnectedRoute
import com.example.umarmasjid.app.navigation.UmarMasjidNavigator

fun EntryProviderScope<NavKey>.syncActivityNavigation(
    navigator: UmarMasjidNavigator
) {
    entry<ConnectedRoute.SyncActivityRoute> {
        SyncActivityScreen(
            onNavigateBack = {
                navigator.goBack()
            }
        )
    }
}
