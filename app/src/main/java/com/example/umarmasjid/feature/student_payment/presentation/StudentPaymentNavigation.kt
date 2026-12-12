package com.example.umarmasjid.feature.student_payment.presentation

import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.umarmasjid.app.navigation.ConnectedRoute
import com.example.umarmasjid.app.navigation.ListDetailScene
import com.example.umarmasjid.app.navigation.UmarMasjidNavigator

fun EntryProviderScope<NavKey>.studentPaymentNavigation(navigator: UmarMasjidNavigator) {
    entry<ConnectedRoute.StudentPaymentRoute>(
        metadata = ListDetailScene.detailPane()
    ) { key ->
        val studentId = key.studentId
        val viewModel = hiltViewModel<StudentPaymentViewModel, StudentPaymentViewModel.Factory>(
            key = "student_payment_$studentId"
        ) { factory ->
            factory.create(studentId)
        }
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        StudentPaymentScreen(
            uiState = uiState,
            onEvent = viewModel::onEvent,
            onBack = navigator::goBack
        )
    }
}
