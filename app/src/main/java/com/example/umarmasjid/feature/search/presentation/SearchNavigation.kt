package com.example.umarmasjid.feature.search.presentation

import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.umarmasjid.app.navigation.ConnectedRoute
import com.example.umarmasjid.app.navigation.UmarMasjidNavigator

fun EntryProviderScope<NavKey>.searchNavigation(navigator: UmarMasjidNavigator) {
    entry<ConnectedRoute.SearchRoute> {
        val viewModel: SearchViewModel = hiltViewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        SearchScreen(
            searchQuery = uiState.query,
            onSearchQueryChange = viewModel::onSearchQueryChange,
            searchResults = uiState.results,
            onBackClick = { navigator.goBack() },
            navigateToPayment = { id -> navigator.navigate(ConnectedRoute.StudentPaymentRoute(id)) },
            navigateToAttendance = { id -> navigator.navigate(ConnectedRoute.AttendanceBarChartRoute(id)) },
            onEvent = viewModel::onEvent
        )
    }
}
