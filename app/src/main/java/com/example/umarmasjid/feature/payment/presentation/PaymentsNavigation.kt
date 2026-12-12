package com.example.umarmasjid.feature.payment.presentation

import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.umarmasjid.app.navigation.ConnectedRoute
import com.example.umarmasjid.app.navigation.UmarMasjidNavigator

fun EntryProviderScope<NavKey>.paymentsNavigation(
    navigator: UmarMasjidNavigator
) {
    entry<ConnectedRoute.PaymentRoute> {
        val viewModel = hiltViewModel<PaymentsViewModel>()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        PaymentsScreen(
            uiState = uiState,
            onSearchQueryChange = viewModel::onSearchQueryChange,
            onPaymentDone = viewModel::insertPayment
        )
    }
}
