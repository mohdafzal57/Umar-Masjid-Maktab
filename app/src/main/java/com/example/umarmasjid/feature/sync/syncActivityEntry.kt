package com.example.umarmasjid.feature.sync

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.umarmasjid.navigation.ConnectedRoute
import com.example.umarmasjid.navigation.UmarMasjidNavigator

fun EntryProviderScope<NavKey>.syncActivityEntry(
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
