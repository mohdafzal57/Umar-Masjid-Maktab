package com.example.umarmasjid.app.navigation

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.umarmasjid.feature.attendance.presentation.attendanceEntry
import com.example.umarmasjid.feature.attendance_bar_chart.presentation.attendanceBarChartEntry
import com.example.umarmasjid.feature.home.presentation.homeEntry
import com.example.umarmasjid.feature.login.presentation.loginEntry
import com.example.umarmasjid.feature.payments.presentation.paymentsEntry
import com.example.umarmasjid.feature.search.presentation.searchEntry
import com.example.umarmasjid.feature.reset_password.presentation.resetPasswordEntry
import com.example.umarmasjid.feature.reset_password.presentation.updatePasswordEntry
import com.example.umarmasjid.feature.signup.presentation.signupEntry
import com.example.umarmasjid.feature.student_payment.presentation.studentPaymentEntry
import com.example.umarmasjid.feature.students.presentation.studentEntry
import com.example.umarmasjid.feature.settings.presentation.settingsEntry
import com.example.umarmasjid.feature.reports.presentation.reportsEntry
import com.example.umarmasjid.feature.sync.presentation.syncActivityEntry

fun EntryProviderScope<NavKey>.rootSection(
    navigator: UmarMasjidNavigator,
) {
    entry<AuthenticationRoute> {
        NavDisplay(
            backStack = navigator.state.authenticationBackStack,
            entryProvider = entryProvider {
                authenticationSection(navigator)
            },
        )
    }

    entry<ConnectedRoute> {
        val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>()

        SharedTransitionLayout {
            NavDisplay(
                entries = navigator.state.toDecoratedEntries(
                    entryProvider = entryProvider {
                        homeEntry(navigator)
                        attendanceEntry(navigator)
                        studentEntry(navigator)
                        paymentsEntry(navigator)
                        studentPaymentEntry(navigator)
                        attendanceBarChartEntry(navigator)
                        searchEntry(navigator)
                        settingsEntry(navigator)
                        reportsEntry(navigator)
                        syncActivityEntry(navigator)
                    }
                ),
                sceneStrategies = listOf(listDetailStrategy),
                sharedTransitionScope = this,
                onBack = {
                    navigator.goBack()
                },
                predictivePopTransitionSpec = { _ ->
                    fadeIn() togetherWith fadeOut()
                }
            )
        }
    }
}

fun EntryProviderScope<NavKey>.authenticationSection(
    navigator: UmarMasjidNavigator
) {
    loginEntry(navigator)
    signupEntry(navigator)
    resetPasswordEntry(navigator)
    updatePasswordEntry(navigator)
}

//private fun NavBackStack<NavKey>.addDetail(detailRoute: ConnectedRoute.StudentPaymentRoute) {
//
//    // Remove any existing detail routes before adding this detail route.
//    // In certain scenarios, such as when multiple detail panes can be shown at once, it may
//    // be desirable to keep existing detail routes on the back stack.
//    removeIf { it is ConnectedRoute.StudentPaymentRoute }
//    add(detailRoute)
//}

inline fun <reified T : NavKey>
        NavBackStack<NavKey>.addSingleDetail(route: T) {
    removeAll { it is T }
    add(route)
}