package com.example.umarmasjid.feature.payments.presentation.components


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.umarmasjid.feature.payments.presentation.PaymentStatus
import com.example.umarmasjid.core.designsystem.theme.UmarMasjidTheme

@Composable
fun PaymentStatusTabRow(
    selectedTabIndex: Int,
    paidCount: Int,
    unpaidCount: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val primaryColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant

    val tabs = listOf(
        PaymentStatus.PAID to paidCount,
        PaymentStatus.UNPAID to unpaidCount
    )

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(
            thickness = 1.dp,
            color = dividerColor
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(surfaceVariant),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, (status, count) ->
                val selected = selectedTabIndex == index

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onTabSelected(index) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(
                                    if (selected) primaryColor
                                    else inactiveColor.copy(alpha = 0.5f)
                                )
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "${status.label.uppercase()} [$count]",
                            color = if (selected) {
                                primaryColor
                            } else {
                                inactiveColor
                            },
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = if (selected) {
                                FontWeight.Bold
                            } else {
                                FontWeight.Medium
                            },
                            letterSpacing = 1.2.sp,
                            maxLines = 1
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(
                                if (selected) primaryColor
                                else Color.Transparent
                            )
                    )
                }
            }
        }

        HorizontalDivider(
            thickness = 1.dp,
            color = dividerColor
        )
    }
}


@Preview(name = "Payment Tabs - Light")
@Composable
private fun PaymentStatusTabRowLightPreview() {
    UmarMasjidTheme(dynamicColor = false) {
        Surface(
            color = MaterialTheme.colorScheme.background
        ) {
            PaymentStatusTabRow(
                selectedTabIndex = 0,
                paidCount = 24,
                unpaidCount = 8,
                onTabSelected = {}
            )
        }
    }
}

@Preview(name = "Payment Tabs - Dark")
@Composable
private fun PaymentStatusTabRowDarkPreview() {
    UmarMasjidTheme(
        darkTheme = true,
        dynamicColor = false
    ) {
        Surface(
            color = MaterialTheme.colorScheme.background
        ) {
            PaymentStatusTabRow(
                selectedTabIndex = 1,
                paidCount = 24,
                unpaidCount = 8,
                onTabSelected = {}
            )
        }
    }
}
