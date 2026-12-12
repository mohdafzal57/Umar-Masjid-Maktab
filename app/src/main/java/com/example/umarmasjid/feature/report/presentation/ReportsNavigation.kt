package com.example.umarmasjid.feature.report.presentation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.umarmasjid.app.navigation.ConnectedRoute
import com.example.umarmasjid.app.navigation.UmarMasjidNavigator

fun EntryProviderScope<NavKey>.reportsNavigation(
    navigator: UmarMasjidNavigator
) {
    entry<ConnectedRoute.ReportsRoute> {
        ReportScreen(
            onNavigateBack = { navigator.goBack() }
        )
    }
}
