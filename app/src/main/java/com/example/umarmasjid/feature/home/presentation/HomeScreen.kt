package com.example.umarmasjid.feature.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowSizeClass
import com.example.umarmasjid.core.designsystem.theme.UmarMasjidTheme

@Composable
fun HomeScreen(
    onNavigate: (HomeNavigation) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreenContent(
        state = state,
        onNavigate = onNavigate,
    )
}

@Composable
internal fun HomeScreenContent(
    state: HomeUiState,
    onNavigate: (HomeNavigation) -> Unit,
) {
    val lazyState = rememberLazyListState()

    val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass

    val isWideScreen = windowSizeClass.isWidthAtLeastBreakpoint(
        WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND
    )

    Scaffold(
        topBar = {
            HomeTopBar(
                onSettingsClick = {
                    onNavigate(HomeNavigation.Settings)
                },
                onSyncClick = {
                    onNavigate(HomeNavigation.SyncActivity)
                },
                pendingSyncCount = state.pendingSyncCount,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        LazyColumn(
            state = lazyState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(
                top = 16.dp,
                bottom = 32.dp
            ),
        ) {
            item(key = "header") {
                Column(
                    modifier = Modifier.widthIn(max = 840.dp)
                ) {
                    IslamicDateBannerCard(
                        islamicDate = state.islamicDate,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }

            item(key = "dashboard") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                ) {
                    if (isWideScreen) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(20.dp),
                            ) {
                                PrayerTimesCard(
                                    prayerTimes = state.prayerTimes
                                )

                                StudentOverviewSection(
                                    stats = state.stats,
                                    onViewStudentsClick = {
                                        onNavigate(HomeNavigation.CreateStudent)
                                    },
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(20.dp),
                            ) {
                                QuickActionsSection(
                                    onAddStudentClick = {
                                        onNavigate(HomeNavigation.CreateStudent)
                                    },
                                    onAttendanceClick = {
                                        onNavigate(HomeNavigation.Attendance)
                                    },
                                    onFeesClick = {
                                        onNavigate(HomeNavigation.FeeManagement)
                                    },
                                    onReportsClick = {
                                        onNavigate(HomeNavigation.Reports)
                                    },
                                )
                            }
                        }
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(20.dp),
                        ) {
                            PrayerTimesCard(
                                prayerTimes = state.prayerTimes
                            )

                            QuickActionsSection(
                                onAddStudentClick = {
                                    onNavigate(HomeNavigation.CreateStudent)
                                },
                                onAttendanceClick = {
                                    onNavigate(HomeNavigation.Attendance)
                                },
                                onFeesClick = {
                                    onNavigate(HomeNavigation.FeeManagement)
                                },
                                onReportsClick = {
                                    onNavigate(HomeNavigation.Reports)
                                },
                            )

                            StudentOverviewSection(
                                stats = state.stats,
                                onViewStudentsClick = {
                                    onNavigate(HomeNavigation.CreateStudent)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenContentPreview() {
    UmarMasjidTheme(darkTheme = false) {
        HomeScreenContent(
            state = HomeUiState(
                islamicDate = IslamicDate(
                    hijriDate = "14 Shawwal 1446",
                    gregorianDate = "14 Apr 2025 • Monday"
                ),
                prayerTimes = listOf(
                    PrayerTime(name = "Fajr", time = "05:15 AM", isNext = false),
                    PrayerTime(name = "Dhuhr", time = "12:30 PM", isNext = true),
                    PrayerTime(name = "Asr", time = "04:15 PM", isNext = false),
                    PrayerTime(name = "Maghrib", time = "06:45 PM", isNext = false),
                    PrayerTime(name = "Isha", time = "08:00 PM", isNext = false),
                ),
                stats = DashboardStats(
                    totalStudents = 120,
                    studentDelta = 5,
                    presentToday = 110,
                    attendanceRate = "91.6%",
                    feesCollected = "₹45,000",
                    feesCollectedPeriod = "This month",
                    pendingFees = "₹5,000",
                    pendingStudentsCount = 10,
                ),
                pendingSyncCount = 2,
            ),
            onNavigate = {},
        )
    }
}