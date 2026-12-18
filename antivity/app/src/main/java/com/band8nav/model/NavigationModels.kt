package com.band8nav.model

enum class ManeuverType(val arrow: String, val labelVi: String) {
    TURN_LEFT("⬅", "Rẽ trái"),
    TURN_RIGHT("➡", "Rẽ phải"),
    SLIGHT_LEFT("↖", "Chếch trái"),
    SLIGHT_RIGHT("↗", "Chếch phải"),
    SHARP_LEFT("↙", "Quặt trái"),
    SHARP_RIGHT("↘", "Quặt phải"),
    UTURN("↩", "Quay đầu"),
    ROUNDABOUT("🔄", "Vòng xuyến"),
    MERGE("⤴", "Nhập làn"),
    STRAIGHT("⬆", "Đi thẳng"),
    ARRIVE("🏁", "Đích đến"),
    UNKNOWN("➤", "Tiếp tục")
}

enum class BandDisplayStyle(val labelVi: String, val descriptionVi: String) {
    COMPACT("Gọn", "Mũi tên + mét + tên đường ngắn gọn"),
    DETAILED("Đầy đủ", "Mũi tên, hướng dẫn, tên đường và ETA"),
    LARGE_ARROW("Mũi tên lớn", "Nhân đôi mũi tên và chữ in hoa dễ nhìn")
}

enum class DeliveryMode(val labelVi: String) {
    MI_FITNESS_NOTIFICATION("Mi Fitness (Khuyên dùng)"),
    GADGETBRIDGE_INTENT("Gadgetbridge")
}

enum class KeepLitDuration(val seconds: Int, val labelVi: String) {
    OFF(0, "Tắt"),
    SEC_15(15, "15 giây"),
    SEC_30(30, "30 giây"),
    SEC_45(45, "45 giây"),
    UNTIL_PASSED(-1, "Đến khi qua ngã rẽ")
}

data class NavigationState(
    val maneuver: ManeuverType,
    val distanceMeters: Int?,
    val distanceText: String,
    val streetName: String,
    val subText: String,
    val etaText: String,
    val rawTitle: String,
    val rawText: String,
    val timestampMs: Long
)

data class BandAlertPayload(
    val title: String,
    val body: String,
    val maneuver: ManeuverType,
    val distanceMeters: Int?,
    val isKeepLitPing: Boolean = false
)

data class AppSettings(
    val enabled: Boolean = true,
    val deliveryMode: DeliveryMode = DeliveryMode.MI_FITNESS_NOTIFICATION,
    val displayStyle: BandDisplayStyle = BandDisplayStyle.DETAILED,
    val showEta: Boolean = true,
    val stripDiacritics: Boolean = false,
    val approachingTurnOnly: Boolean = true,
    val milestonesMeters: Set<Int> = setOf(300, 200, 100, 50),
    val keepLitDuration: KeepLitDuration = KeepLitDuration.SEC_30,
    val keepLitIntervalSec: Int = 8,
    val autoClearOnFinish: Boolean = true,
    val minAlertCooldownMs: Long = 3000L
)
