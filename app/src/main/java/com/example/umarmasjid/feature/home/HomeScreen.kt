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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HomeScreen(
    navigateToAttendance: () -> Unit,
    navigateToStudentManagement: () -> Unit,
    navigateToFeeManagement: () -> Unit,
    navigateToReports: () -> Unit,
    navigateToSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    HomeScreenContent(
        state = state,
        onAction = { action ->
            when (action) {
                is HomeAction.NavigateToAttendance -> navigateToAttendance()
                is HomeAction.NavigateToStudents -> navigateToStudentManagement()
                is HomeAction.NavigateToFees -> navigateToFeeManagement()
                is HomeAction.NavigateToReports -> navigateToReports()
                is HomeAction.NavigateToStudent -> navigateToStudentManagement()
                is HomeAction.NavigateToSettings -> navigateToSettings()
                else -> viewModel.onAction(action)
            }
        },
    )
}

@Composable
internal fun HomeScreenContent(
    state: HomeUiState,
    onAction: (HomeAction) -> Unit,
) {
    val lazyState = rememberLazyListState()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color(0xFF094328))
    ) {
        val isWideScreen = maxWidth >= 600.dp

        Column(modifier = Modifier.fillMaxSize()) {
            HomeTopBar(
                onSettingsClick = { onAction(HomeAction.NavigateToSettings) },
                modifier = Modifier.statusBarsPadding()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(MaterialTheme.colorScheme.background)
            ) {
                LazyColumn(
                    state = lazyState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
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
                                        PrayerTimesCard(prayerTimes = state.prayerTimes)
                                        StudentOverviewSection(
                                            stats = state.stats,
                                            onViewStudentsClick = { onAction(HomeAction.NavigateToStudents) },
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(20.dp),
                                    ) {
                                        QuickActionsSection(
                                            onAddStudentClick = { onAction(HomeAction.NavigateToStudents) },
                                            onAttendanceClick = { onAction(HomeAction.NavigateToAttendance) },
                                            onFeesClick = { onAction(HomeAction.NavigateToFees) },
                                            onReportsClick = { onAction(HomeAction.NavigateToReports) },
                                            isWideScreen = true,
                                        )
                                    }
                                }
                            } else {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(20.dp),
                                ) {
                                    PrayerTimesCard(prayerTimes = state.prayerTimes)

                                        QuickActionsSection(
                                        onAddStudentClick = { onAction(HomeAction.NavigateToStudents) },
                                        onAttendanceClick = { onAction(HomeAction.NavigateToAttendance) },
                                        onFeesClick = { onAction(HomeAction.NavigateToFees) },
                                        onReportsClick = { onAction(HomeAction.NavigateToReports) },
                                        isWideScreen = false,
                                    )

                                    StudentOverviewSection(
                                        stats = state.stats,
                                        onViewStudentsClick = { onAction(HomeAction.NavigateToStudents) },
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.safeDrawing))
                    }
                }
            }
        }
    }
}

