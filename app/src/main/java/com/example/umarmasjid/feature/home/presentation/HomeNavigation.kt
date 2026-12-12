package com.example.umarmasjid.feature.home.presentation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.umarmasjid.app.navigation.ConnectedRoute
import com.example.umarmasjid.app.navigation.UmarMasjidNavigator

fun EntryProviderScope<NavKey>.homeNavigation(
    navigator: UmarMasjidNavigator
) {
    entry<ConnectedRoute.HomeRoute> {
        HomeScreen(
            onNavigate = { destination ->
                when (destination) {
                    HomeNavigation.Attendance ->
                        navigator.navigate(ConnectedRoute.AttendanceRoute)

                    HomeNavigation.CreateStudent ->
                        navigator.navigate(ConnectedRoute.StudentRoute)

                    HomeNavigation.FeeManagement ->
                        navigator.navigate(ConnectedRoute.PaymentRoute)

                    HomeNavigation.Reports ->
                        navigator.navigate(ConnectedRoute.ReportsRoute)

                    HomeNavigation.Settings ->
                        navigator.navigate(ConnectedRoute.SettingsRoute)

                    HomeNavigation.SyncActivity ->
                        navigator.navigate(ConnectedRoute.SyncActivityRoute)
                }
            }
        )
    }
}