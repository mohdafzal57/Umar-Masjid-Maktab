package com.example.umarmasjid.feature.search

import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.umarmasjid.navigation.ConnectedRoute
import com.example.umarmasjid.navigation.UmarMasjidNavigator

fun EntryProviderScope<NavKey>.searchEntry(navigator: UmarMasjidNavigator) {
    entry<ConnectedRoute.SearchRoute> {
        val viewModel: SearchViewModel = hiltViewModel()
        val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
        val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()

        SearchScreen(
            searchQuery = searchQuery,
            onSearchQueryChange = viewModel::onSearchQueryChange,
            searchResults = searchResults,
            onBackClick = { navigator.goBack() },
            navigateToPayment = { id -> navigator.navigate(ConnectedRoute.StudentPaymentRoute(id)) },
            navigateToAttendance = { id -> navigator.navigate(ConnectedRoute.AttendanceBarChartRoute(id)) },
            onEvent = viewModel::onEvent
        )
    }
}
