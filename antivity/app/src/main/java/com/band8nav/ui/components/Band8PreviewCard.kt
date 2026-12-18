package com.band8nav.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.band8nav.engine.Band8Formatter
import com.band8nav.model.AppSettings
import com.band8nav.model.BandAlertPayload
import com.band8nav.model.ManeuverType
import com.band8nav.model.NavigationState
import com.band8nav.ui.theme.BorderSubtle
import com.band8nav.ui.theme.CardDark
import com.band8nav.ui.theme.CardElevated
import com.band8nav.ui.theme.EmeraldAccent
import com.band8nav.ui.theme.EmeraldSoft
import com.band8nav.ui.theme.TextPrimary
import com.band8nav.ui.theme.TextSecondary

/**
 * Capsule-shaped Xiaomi Smart Band 8 live screen preview (192x490 proportions).
 */
@Composable
fun Band8PreviewCard(
    settings: AppSettings,
    lastPayload: BandAlertPayload?,
    modifier: Modifier = Modifier
) {
    val previewPayload = lastPayload ?: Band8Formatter.format(
        state = NavigationState(
            maneuver = ManeuverType.TURN_RIGHT,
            distanceMeters = 100,
            distanceText = "100 m",
            streetName = "Phố Huế",
            subText = "12 phút · 4,2 km",
            etaText = "12 phút · 4,2 km",
            rawTitle = "100 m · Rẽ phải",
            rawText = "vào Phố Huế",
            timestampMs = 0L
        ),
        settings = settings
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Pill-shaped Band 8 bezel
            Box(
                modifier = Modifier
                    .width(126.dp)
                    .height(276.dp)
                    .clip(RoundedCornerShape(63.dp))
                    .background(Color(0xFF040608))
                    .border(3.dp, Color(0xFF2A313D), RoundedCornerShape(63.dp))
                    .padding(horizontal = 12.dp, vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Band8Nav",
                        color = EmeraldAccent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = previewPayload.maneuver.arrow,
                        color = Color.White,
                        fontSize = 36.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = previewPayload.title,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0xFF1F2937))
                    )
                    Text(
                        text = previewPayload.body,
                        color = Color(0xFF86EFAC),
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Side metadata
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = EmeraldSoft,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = if (lastPayload == null) "Xem trước mẫu" else "Đang hiển thị thực tế",
                        color = EmeraldAccent,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = "Hiển thị trên Smart Band 8",
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "Chế độ: ${settings.deliveryMode.labelVi}",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )

                Surface(
                    color = CardElevated,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = if (settings.approachingTurnOnly) {
                                "Chỉ báo khi sắp rẽ (${settings.milestonesMeters.sortedDescending().joinToString(" / ") { "${it}m" }})"
                            } else {
                                "Báo liên tục mọi chặng"
                            },
                            color = TextPrimary,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Giữ sáng: ${settings.keepLitDuration.labelVi}" +
                                if (settings.keepLitDuration.seconds != 0) " (nhắc mỗi ${settings.keepLitIntervalSec}s)" else "",
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}
