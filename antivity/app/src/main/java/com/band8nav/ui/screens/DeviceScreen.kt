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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.band8nav.model.AppSettings
import com.band8nav.model.DeliveryMode
import com.band8nav.ui.theme.CardDark
import com.band8nav.ui.theme.EmeraldAccent
import com.band8nav.ui.theme.EmeraldSoft
import com.band8nav.ui.theme.TextPrimary
import com.band8nav.ui.theme.TextSecondary
import com.band8nav.util.PermissionHelper
import com.band8nav.util.PermissionStatus

@Composable
fun DeviceScreen(
    settings: AppSettings,
    permissionStatus: PermissionStatus,
    onRequestPostNotificationPermission: () -> Unit,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hardware explanation card
        Card(
            colors = CardDefaults.cardColors(containerColor = EmeraldSoft),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(14.dp)) {
                Icon(Icons.Default.Info, contentDescription = null, tint = EmeraldAccent)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Đặc thù Xiaomi Smart Band 8",
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Smart Band 8 (bản thường chạy RTOS) không hỗ trợ cài app .rpk như Band 9/10 và firmware không hiển thị ảnh đính kèm trong thông báo. Band8Nav tối ưu bằng mũi tên lớn + khoảng cách + tên đường, kết hợp tính năng chỉ báo khi sắp rẽ và tự động nhắc lại để giữ sáng màn hình.",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // Delivery Mode Selection
        Card(
            colors = CardDefaults.cardColors(containerColor = CardDark),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Kênh gửi lên Smart Band 8",
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleSmall
                )

                DeliveryModeRow(
                    title = "Mi Fitness (Khuyên dùng)",
                    subtitle = "Giữ nguyên Mi Fitness, không cần trích xuất Auth Key hay gỡ dịch vụ Xiaomi.",
                    selected = settings.deliveryMode == DeliveryMode.MI_FITNESS_NOTIFICATION,
                    onClick = {
                        onUpdateSettings { it.copy(deliveryMode = DeliveryMode.MI_FITNESS_NOTIFICATION) }
                    }
                )

                DeliveryModeRow(
                    title = "Gadgetbridge",
                    subtitle = "Dành cho máy đã ghép nối Smart Band 8 qua Gadgetbridge (Generic Notification).",
                    selected = settings.deliveryMode == DeliveryMode.GADGETBRIDGE_INTENT,
                    onClick = {
                        onUpdateSettings { it.copy(deliveryMode = DeliveryMode.GADGETBRIDGE_INTENT) }
                    }
                )
            }
        }

        // 4-step Setup Checklist
        Card(
            colors = CardDefaults.cardColors(containerColor = CardDark),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "4 bước thiết lập nhanh",
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleSmall
                )

                SetupStepRow(
                    stepNumber = 1,
                    title = "Cấp quyền Đọc thông báo",
                    description = "Cho phép Band8Nav đọc thông báo dẫn đường từ Google Maps.",
                    completed = permissionStatus.notificationListenerGranted,
                    actionLabel = if (permissionStatus.notificationListenerGranted) "Đã cấp" else "Mở cài đặt",
                    onAction = { PermissionHelper.openNotificationListenerSettings(context) }
                )

                SetupStepRow(
                    stepNumber = 2,
                    title = "Cấp quyền Gửi thông báo",
                    description = "Cần thiết trên Android 13+ để đẩy thông báo ngã rẽ sang Mi Fitness.",
                    completed = permissionStatus.postNotificationGranted,
                    actionLabel = if (permissionStatus.postNotificationGranted) "Đã cấp" else "Cấp quyền",
                    onAction = onRequestPostNotificationPermission
                )

                SetupStepRow(
                    stepNumber = 3,
                    title = "Tắt tối ưu hóa pin",
                    description = "Giữ Band8Nav chạy ổn định khi tắt màn hình điện thoại.",
                    completed = permissionStatus.batteryOptimizationIgnored,
                    actionLabel = if (permissionStatus.batteryOptimizationIgnored) "Đã bật" else "Cho phép",
                    onAction = { PermissionHelper.requestIgnoreBatteryOptimization(context) }
                )

                SetupStepRow(
                    stepNumber = 4,
                    title = "Bật Band8Nav trong Mi Fitness",
                    description = "Vào Mi Fitness → Thiết bị → Thông báo ứng dụng → bật Band8Nav. Trên Band 8 chỉnh Tự động tắt màn hình lên 10–15 giây.",
                    completed = false,
                    actionLabel = "Mở Mi Fitness",
                    onAction = { PermissionHelper.openMiFitness(context) }
                )
            }
        }
    }
}

@Composable
private fun DeliveryModeRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = TextPrimary, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SetupStepRow(
    stepNumber: Int,
    title: String,
    description: String,
    completed: Boolean,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = if (completed) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (completed) EmeraldAccent else TextSecondary
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "$stepNumber. $title",
                color = TextPrimary,
                fontWeight = FontWeight.Medium,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = description,
                color = TextSecondary,
                style = MaterialTheme.typography.bodySmall
            )
        }
        OutlinedButton(onClick = onAction, shape = RoundedCornerShape(10.dp)) {
            Text(actionLabel, maxLines = 1)
        }
    }
}
