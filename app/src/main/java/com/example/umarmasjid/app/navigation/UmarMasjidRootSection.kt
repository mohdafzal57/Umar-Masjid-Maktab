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
import com.example.umarmasjid.feature.attendance.presentation.attendanceNavigation
import com.example.umarmasjid.feature.attendance_bar_chart.presentation.attendanceBarChartNavigation
import com.example.umarmasjid.feature.home.presentation.homeNavigation
import com.example.umarmasjid.feature.authentication.loginNavigation
import com.example.umarmasjid.feature.payment.presentation.paymentsNavigation
import com.example.umarmasjid.feature.search.presentation.searchNavigation
import com.example.umarmasjid.feature.authentication.resetPasswordNavigation
import com.example.umarmasjid.feature.authentication.updatePasswordNavigation
import com.example.umarmasjid.feature.authentication.signUpNavigation
import com.example.umarmasjid.feature.student_payment.presentation.studentPaymentNavigation
import com.example.umarmasjid.feature.student.presentation.studentNavigation
import com.example.umarmasjid.feature.settings.presentation.settingsNavigation
import com.example.umarmasjid.feature.report.presentation.reportsNavigation
import com.example.umarmasjid.feature.sync.presentation.syncActivityNavigation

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
                        homeNavigation(navigator)
                        attendanceNavigation(navigator)
                        studentNavigation(navigator)
                        paymentsNavigation(navigator)
                        studentPaymentNavigation(navigator)
                        attendanceBarChartNavigation(navigator)
                        searchNavigation(navigator)
                        settingsNavigation(navigator)
                        reportsNavigation(navigator)
                        syncActivityNavigation(navigator)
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
    loginNavigation(navigator)
    signUpNavigation(navigator)
    resetPasswordNavigation(navigator)
    updatePasswordNavigation(navigator)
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