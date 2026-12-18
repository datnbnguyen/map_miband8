package com.band8nav.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.band8nav.data.NavigationRuntimeState
import com.band8nav.model.AppSettings
import com.band8nav.model.BandAlertPayload
import com.band8nav.ui.components.Band8PreviewCard
import com.band8nav.ui.theme.AmberSoft
import com.band8nav.ui.theme.AmberWarning
import com.band8nav.ui.theme.CardDark
import com.band8nav.ui.theme.EmeraldAccent
import com.band8nav.ui.theme.EmeraldSoft
import com.band8nav.ui.theme.TextPrimary
import com.band8nav.ui.theme.TextSecondary
import com.band8nav.util.PermissionHelper
import com.band8nav.util.PermissionStatus

@Composable
fun HomeScreen(
    settings: AppSettings,
    permissionStatus: PermissionStatus,
    isListenerConnected: Boolean,
    isSimulating: Boolean,
    lastPayload: BandAlertPayload?,
    recentLogs: List<String>,
    onSendTestAlert: () -> Unit,
    onToggleSimulation: () -> Unit,
    onOpenDeviceTab: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Status Banner
        val ready = permissionStatus.readyForBand8
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (ready) EmeraldSoft else AmberSoft
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (ready) Icons.Default.CheckCircle else Icons.Default.Warning,
                    contentDescription = null,
                    tint = if (ready) EmeraldAccent else AmberWarning
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            !ready -> "Chưa cấp đủ quyền cho Band 8"
                            !settings.enabled -> "Band8Nav đang tạm tắt"
                            isListenerConnected -> "Sẵn sàng nhận chỉ đường Google Maps"
                            else -> "Đã cấp quyền · Đang chờ dịch vụ lắng nghe"
                        },
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = if (ready) {
                            "Mở Google Maps và bấm Bắt đầu để tự động đẩy ngã rẽ lên vòng tay."
                        } else {
                            "Vào tab Thiết bị để hoàn tất cấp quyền Đọc & Gửi thông báo."
                        },
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (!ready) {
                    TextButton(onClick = onOpenDeviceTab) {
                        Text("Thiết lập", color = AmberWarning)
                    }
                }
            }
        }

        // Band 8 Live Preview
        Band8PreviewCard(
            settings = settings,
            lastPayload = lastPayload
        )

        // Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onSendTestAlert,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.NotificationsActive, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Gửi thử Band 8", maxLines = 1)
            }

            OutlinedButton(
                onClick = onToggleSimulation,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = if (isSimulating) Icons.Default.Stop else Icons.Default.PlayArrow,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isSimulating) "Dừng mô phỏng" else "Mô phỏng ngã rẽ", maxLines = 1)
            }
        }

        OutlinedButton(
            onClick = { PermissionHelper.openGoogleMaps(context) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.Map, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Mở Google Maps")
        }

        // Recent Logs
        Card(
            colors = CardDefaults.cardColors(containerColor = CardDark),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Nhật ký hoạt động",
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleSmall
                    )
                    if (recentLogs.isNotEmpty()) {
                        TextButton(onClick = { NavigationRuntimeState.clearLogs() }) {
                            Text("Xóa log")
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                if (recentLogs.isEmpty()) {
                    Text(
                        text = "Chưa có sự kiện nào. Hãy bấm \"Gửi thử Band 8\" hoặc \"Mô phỏng ngã rẽ\" để kiểm tra ngay.",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    recentLogs.take(10).forEach { entry ->
                        Text(
                            text = entry,
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
