package com.band8nav.engine

import com.band8nav.model.AppSettings
import com.band8nav.model.BandAlertPayload
import com.band8nav.model.BandDisplayStyle
import com.band8nav.model.NavigationState
import java.text.Normalizer

/**
 * Formats a [NavigationState] into a compact, readable [BandAlertPayload]
 * tailored for Xiaomi Smart Band 8's narrow capsule screen (192x490).
 */
object Band8Formatter {

    private val DIACRITICS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")

    fun format(
        state: NavigationState,
        settings: AppSettings,
        isKeepLitPing: Boolean = false
    ): BandAlertPayload {
        val distance = state.distanceText.ifBlank { "" }
        val street = state.streetName.ifBlank { state.rawText.ifBlank { state.maneuver.labelVi } }
        val maneuverLabel = state.maneuver.labelVi
        val arrow = state.maneuver.arrow

        var title: String
        var body: String

        when (settings.displayStyle) {
            BandDisplayStyle.COMPACT -> {
                title = listOf(arrow, distance).filter { it.isNotEmpty() }.joinToString(" ")
                body = listOf(maneuverLabel, street)
                    .filter { it.isNotEmpty() }
                    .distinct()
                    .joinToString(" · ")
            }

            BandDisplayStyle.DETAILED -> {
                title = buildString {
                    append(arrow)
                    if (distance.isNotEmpty()) append(" ").append(distance)
                    append(" · ").append(maneuverLabel)
                }
                val etaLine = if (settings.showEta && state.etaText.isNotEmpty()) {
                    "\n${state.etaText}"
                } else {
                    ""
                }
                body = street + etaLine
            }

            BandDisplayStyle.LARGE_ARROW -> {
                title = listOf(arrow, arrow, distance).filter { it.isNotEmpty() }.joinToString(" ")
                body = "${maneuverLabel.uppercase()}\n$street"
            }
        }

        if (settings.stripDiacritics) {
            title = removeVietnameseDiacritics(title)
            body = removeVietnameseDiacritics(body)
        }

        return BandAlertPayload(
            title = title.trim(),
            body = body.trim(),
            maneuver = state.maneuver,
            distanceMeters = state.distanceMeters,
            isKeepLitPing = isKeepLitPing
        )
    }

    fun removeVietnameseDiacritics(input: String): String {
        val replaced = input
            .replace('đ', 'd')
            .replace('Đ', 'D')
        val normalized = Normalizer.normalize(replaced, Normalizer.Form.NFD)
        return DIACRITICS_REGEX.replace(normalized, "")
    }
}
