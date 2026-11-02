package com.example.umarmasjid.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowWidthSizeClass

@Composable
fun HomeScreen(
    onNavigate: (HomeNavigation) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF094328))
    ) {
        HomeTopBar(
            onSettingsClick = {
                onNavigate(HomeNavigation.Settings)
            },
            modifier = Modifier.statusBarsPadding()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp
                    )
                )
                .background(MaterialTheme.colorScheme.background)
        ) {
            LazyColumn(
                state = lazyState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = 16.dp,
                    bottom = 32.dp
                ),
            ) {
                item {
                    IslamicDateBannerCard(
                        islamicDate = state.islamicDate,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }

                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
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

                item {
                    Spacer(
                        Modifier.windowInsetsBottomHeight(
                            WindowInsets.safeDrawing
                        )
                    )
                }
            }
        }
    }
}