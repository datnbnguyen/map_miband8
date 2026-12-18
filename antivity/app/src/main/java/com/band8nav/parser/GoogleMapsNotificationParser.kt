package com.band8nav.parser

import com.band8nav.model.ManeuverType
import com.band8nav.model.NavigationState
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Parses Google Maps turn-by-turn Android notifications (Vietnamese & English)
 * into structured [NavigationState] objects.
 */
object GoogleMapsNotificationParser {

    private val DISTANCE_REGEX = Regex(
        pattern = """(\d+(?:[.,]\d+)?)\s*(km|m|mét|met|mi|ft)\b""",
        option = RegexOption.IGNORE_CASE
    )

    private val ACTION_PREFIX_REGEX = Regex(
        pattern = """^(?:rẽ\s+trái|rẽ\s+phải|chếch\s+sang\s+trái|chếch\s+trái|chếch\s+sang\s+phải|chếch\s+phải|quặt\s+trái|quặt\s+phải|quay\s+đầu|đi\s+thẳng|tiếp\s+tục|nhập\s+làn|vào\s+vòng\s+xuyến|vòng\s+xuyến|bùng\s+binh|đã\s+đến|đích\s+đến|slight\s+left|slight\s+right|sharp\s+left|sharp\s+right|turn\s+left|turn\s+right|keep\s+left|keep\s+right|make\s+a\s+u-turn|u-turn|roundabout|enter\s+roundabout|merge|continue|head\s+\w+|arrive\s+at|arriving\s+at|destination)\s*""",
        option = RegexOption.IGNORE_CASE
    )

    private val CONNECTOR_PREFIX_REGEX = Regex(
        pattern = """^(?:vào|lên|qua|tại|theo|hướng|sang|về\s+phía|onto|on|to|toward|towards|into|at)\s+""",
        option = RegexOption.IGNORE_CASE
    )

    private val ETA_HINT_REGEX = Regex(
        pattern = """(\d+\s*(?:phút|giờ|min|hr|hrs|h|m)\b|\bETA\b|\b\d{1,2}:\d{2}\b)""",
        option = RegexOption.IGNORE_CASE
    )

    fun parse(
        title: String,
        text: String,
        subText: String = "",
        bigText: String = "",
        timestampMs: Long = System.currentTimeMillis()
    ): NavigationState? {
        val cleanTitle = title.trim()
        val cleanText = text.trim()
        val cleanSub = subText.trim()
        val cleanBig = bigText.trim()

        if (cleanTitle.isEmpty() && cleanText.isEmpty() && cleanBig.isEmpty()) {
            return null
        }

        val combined = listOf(cleanTitle, cleanText, cleanBig)
            .filter { it.isNotEmpty() }
            .joinToString(" | ")

        val maneuver = detectManeuver(combined)
        val distanceMatch = DISTANCE_REGEX.find(cleanTitle)
            ?: DISTANCE_REGEX.find(cleanText)
            ?: DISTANCE_REGEX.find(cleanBig)

        val distanceMeters = distanceMatch?.let { parseDistanceToMeters(it.groupValues[1], it.groupValues[2]) }
        val distanceText = distanceMeters?.let { formatMeters(it) }
            ?: distanceMatch?.value?.trim().orEmpty()

        // Reject non-navigation Maps notifications (no maneuver keyword and no distance).
        if (maneuver == ManeuverType.UNKNOWN && distanceMeters == null) {
            return null
        }

        val streetName = extractStreetName(cleanTitle, cleanText, cleanBig)
        val etaText = extractEtaText(cleanSub, cleanText, cleanBig)

        return NavigationState(
            maneuver = maneuver,
            distanceMeters = distanceMeters,
            distanceText = distanceText,
            streetName = streetName,
            subText = cleanSub,
            etaText = etaText,
            rawTitle = cleanTitle,
            rawText = cleanText,
            timestampMs = timestampMs
        )
    }

    internal fun detectManeuver(raw: String): ManeuverType {
        val lower = raw.lowercase(Locale.getDefault())
        return when {
            containsAny(lower, "đã đến", "đích đến", "nằm bên", "arrived", "arriving at", "destination is") ->
                ManeuverType.ARRIVE
            containsAny(lower, "quay đầu", "u-turn", "uturn") ->
                ManeuverType.UTURN
            containsAny(lower, "vòng xuyến", "bùng binh", "roundabout", "traffic circle") ->
                ManeuverType.ROUNDABOUT
            containsAny(lower, "quặt trái", "ngoặt trái", "rẽ gắt sang trái", "sharp left") ->
                ManeuverType.SHARP_LEFT
            containsAny(lower, "quặt phải", "ngoặt phải", "rẽ gắt sang phải", "sharp right") ->
                ManeuverType.SHARP_RIGHT
            containsAny(lower, "chếch sang trái", "chếch trái", "lách trái", "giữ làn trái", "slight left", "keep left") ->
                ManeuverType.SLIGHT_LEFT
            containsAny(lower, "chếch sang phải", "chếch phải", "lách phải", "giữ làn phải", "slight right", "keep right") ->
                ManeuverType.SLIGHT_RIGHT
            containsAny(lower, "rẽ trái", "sang trái", "turn left", "left onto", "left toward") ->
                ManeuverType.TURN_LEFT
            containsAny(lower, "rẽ phải", "sang phải", "turn right", "right onto", "right toward") ->
                ManeuverType.TURN_RIGHT
            containsAny(lower, "nhập làn", "merge") ->
                ManeuverType.MERGE
            containsAny(lower, "đi thẳng", "tiếp tục", "continue", "head north", "head south", "head east", "head west", "straight") ->
                ManeuverType.STRAIGHT
            else -> ManeuverType.UNKNOWN
        }
    }

    internal fun parseDistanceToMeters(numberRaw: String, unitRaw: String): Int? {
        val normalizedNumber = numberRaw.replace(',', '.').toDoubleOrNull() ?: return null
        val meters = when (unitRaw.lowercase(Locale.ROOT)) {
            "km" -> normalizedNumber * 1000.0
            "m", "mét", "met" -> normalizedNumber
            "mi" -> normalizedNumber * 1609.34
            "ft" -> normalizedNumber * 0.3048
            else -> return null
        }
        return meters.roundToInt().coerceAtLeast(0)
    }

    internal fun formatMeters(meters: Int): String {
        return if (meters >= 1000) {
            val km = meters / 1000.0
            if (meters % 1000 == 0) "${meters / 1000} km"
            else String.format(Locale.US, "%.1f km", km)
        } else {
            "$meters m"
        }
    }

    private fun extractStreetName(title: String, text: String, bigText: String): String {
        val candidates = listOf(text, bigText, title)
            .flatMap { it.split("·", "|", "\n", "-") }
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        for (candidate in candidates) {
            var cleaned = DISTANCE_REGEX.replace(candidate, "").trim()
            cleaned = cleaned.trim('·', '-', ':', ',', ' ')
            cleaned = ACTION_PREFIX_REGEX.replace(cleaned, "").trim()
            cleaned = CONNECTOR_PREFIX_REGEX.replace(cleaned, "").trim()
            cleaned = cleaned.trim('·', '-', ':', ',', ' ')

            if (cleaned.isNotEmpty() && !ETA_HINT_REGEX.matches(cleaned) && cleaned.length >= 2) {
                return cleaned
            }
        }
        return ""
    }

    private fun extractEtaText(subText: String, text: String, bigText: String): String {
        if (subText.isNotEmpty()) return subText
        val line = listOf(text, bigText)
            .flatMap { it.split("\n") }
            .firstOrNull { ETA_HINT_REGEX.containsMatchIn(it) && !DISTANCE_REGEX.matches(it.trim()) }
        return line?.trim().orEmpty()
    }

    private fun containsAny(haystack: String, vararg needles: String): Boolean {
        return needles.any { haystack.contains(it) }
    }
}
