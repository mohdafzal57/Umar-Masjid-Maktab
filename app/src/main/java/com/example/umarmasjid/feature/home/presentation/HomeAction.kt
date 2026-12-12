package com.example.umarmasjid.feature.home.presentation

sealed interface HomeNavigation {
    data object Attendance : HomeNavigation
    data object CreateStudent : HomeNavigation
    data object FeeManagement : HomeNavigation
    data object Reports : HomeNavigation
    data object Settings : HomeNavigation
    data object SyncActivity : HomeNavigation
}
