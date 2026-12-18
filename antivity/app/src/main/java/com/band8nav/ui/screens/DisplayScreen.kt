package com.band8nav.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.band8nav.model.AppSettings
import com.band8nav.model.BandAlertPayload
import com.band8nav.model.BandDisplayStyle
import com.band8nav.model.KeepLitDuration
import com.band8nav.ui.components.Band8PreviewCard
import com.band8nav.ui.theme.CardDark
import com.band8nav.ui.theme.TextPrimary
import com.band8nav.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DisplayScreen(
    settings: AppSettings,
    lastPayload: BandAlertPayload?,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit
) {
    val availableMilestones = listOf(300, 200, 100, 50)
    val availableIntervals = listOf(6, 8, 10)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Band8PreviewCard(settings = settings, lastPayload = lastPayload)

        // Display Format
        Card(
            colors = CardDefaults.cardColors(containerColor = CardDark),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Kiểu hiển thị trên Band 8",
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleSmall
                )

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BandDisplayStyle.entries.forEach { style ->
                        FilterChip(
                            selected = settings.displayStyle == style,
                            onClick = { onUpdateSettings { it.copy(displayStyle = style) } },
                            label = { Text(style.labelVi) }
                        )
                    }
                }

                Text(
                    text = settings.displayStyle.descriptionVi,
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )

                SettingSwitchRow(
                    title = "Hiện thời gian đến (ETA)",
                    subtitle = "Hiển thị thêm phút & km còn lại ở dòng dưới",
                    checked = settings.showEta,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(showEta = checked) } }
                )

                SettingSwitchRow(
                    title = "Bỏ dấu tiếng Việt",
                    subtitle = "Hữu ích nếu firmware Band bị lỗi font hoặc khó đọc nhanh",
                    checked = settings.stripDiacritics,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(stripDiacritics = checked) } }
                )
            }
        }

        // Approaching Turn Only + Milestones
        Card(
            colors = CardDefaults.cardColors(containerColor = CardDark),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SettingSwitchRow(
                    title = "Chỉ báo khi chuẩn bị đến ngã rẽ",
                    subtitle = "Im lặng trên đường thẳng dài, chỉ bật khi đến các mốc rẽ",
                    checked = settings.approachingTurnOnly,
                    onCheckedChange = { checked ->
                        onUpdateSettings { it.copy(approachingTurnOnly = checked) }
                    }
                )

                Text(
                    text = "Các mốc khoảng cách sẽ báo lên Band",
                    color = TextPrimary,
                    style = MaterialTheme.typography.labelLarge
                )

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    availableMilestones.forEach { meters ->
                        val selected = meters in settings.milestonesMeters
                        FilterChip(
                            selected = selected,
                            onClick = {
                                onUpdateSettings { current ->
                                    val updated = current.milestonesMeters.toMutableSet()
                                    if (selected && updated.size > 1) {
                                        updated.remove(meters)
                                    } else {
                                        updated.add(meters)
                                    }
                                    current.copy(milestonesMeters = updated)
                                }
                            },
                            label = { Text("${meters} m") }
                        )
                    }
                }
            }
        }

        // Keep-Lit Duration (Sáng trong bao lâu)
        Card(
            colors = CardDefaults.cardColors(containerColor = CardDark),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Giữ sáng màn hình Band khi sắp rẽ",
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "Band 8 tự tắt màn hình theo cài đặt đồng hồ (5–15 giây). Khi bật tính năng này, app sẽ nhắc lại thông báo ngã rẽ để màn hình tiếp tục sáng trong khoảng thời gian bạn chọn.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KeepLitDuration.entries.forEach { duration ->
                        FilterChip(
                            selected = settings.keepLitDuration == duration,
                            onClick = { onUpdateSettings { it.copy(keepLitDuration = duration) } },
                            label = { Text(duration.labelVi) }
                        )
                    }
                }

                if (settings.keepLitDuration != KeepLitDuration.OFF) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Chu kỳ nhắc lại để giữ sáng",
                        color = TextPrimary,
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        availableIntervals.forEach { sec ->
                            FilterChip(
                                selected = settings.keepLitIntervalSec == sec,
                                onClick = { onUpdateSettings { it.copy(keepLitIntervalSec = sec) } },
                                label = { Text("Mỗi ${sec} giây") }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, color = TextPrimary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
