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
import com.band8nav.ui.theme.CardDark
import com.band8nav.ui.theme.TextPrimary
import com.band8nav.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit
) {
    val cooldownOptions = listOf(2000L to "2 giây", 3000L to "3 giây", 5000L to "5 giây")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CardDark),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Hoạt động chung",
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleSmall
                )

                ToggleOption(
                    title = "Bật Band8Nav",
                    subtitle = "Tự động theo dõi Google Maps và đẩy hướng rẽ lên Smart Band 8",
                    checked = settings.enabled,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(enabled = checked) } }
                )

                ToggleOption(
                    title = "Tự xóa thông báo khi kết thúc",
                    subtitle = "Dọn thông báo dẫn đường ngay khi bạn thoát Google Maps",
                    checked = settings.autoClearOnFinish,
                    onCheckedChange = { checked ->
                        onUpdateSettings { it.copy(autoClearOnFinish = checked) }
                    }
                )

                Column {
                    Text(
                        text = "Giãn cách tối thiểu (khi tắt chế độ chỉ báo sắp rẽ)",
                        color = TextPrimary,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        cooldownOptions.forEach { (ms, label) ->
                            FilterChip(
                                selected = settings.minAlertCooldownMs == ms,
                                onClick = { onUpdateSettings { it.copy(minAlertCooldownMs = ms) } },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = CardDark),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Về Band8Nav",
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "Phiên bản 1.0.0 · Lấy cảm hứng từ BandNav (minhngoc2512.github.io/bandnav/) và thiết kế riêng cho Xiaomi Smart Band 8.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Không thu thập dữ liệu, không quảng cáo, hoạt động hoàn toàn trên điện thoại.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun ToggleOption(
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
            Text(text = title, color = TextPrimary, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
