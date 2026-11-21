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
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Alignment
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
            onSyncClick = {
                onNavigate(HomeNavigation.SyncActivity)
            },
            pendingSyncCount = state.pendingSyncCount,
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
                        Text(
                            text = "Assalamu Alaikum",
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Cursive,
                            fontSize = 36.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                        )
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

                item(key = "bottom_spacer") {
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