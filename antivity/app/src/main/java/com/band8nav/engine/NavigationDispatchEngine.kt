package com.band8nav.engine

import com.band8nav.model.AppSettings
import com.band8nav.model.BandAlertPayload
import com.band8nav.model.KeepLitDuration
import com.band8nav.model.ManeuverType
import com.band8nav.model.NavigationState

/**
 * Decides WHEN to push an alert to Xiaomi Smart Band 8:
 * - Supports "Approaching-Turn-Only" mode (stays quiet on long straight roads).
 * - Triggers once per distance milestone (e.g. 300m, 200m, 100m, 50m).
 * - Supports "Keep-Lit Re-ping" so the Band 8 screen wakes and remains readable
 *   for a user-configured duration (15s / 30s / 45s / until passed).
 */
class NavigationDispatchEngine(
    private val clock: () -> Long = { System.currentTimeMillis() }
) {
    private var lastTurnSignature: String? = null
    private var latestState: NavigationState? = null
    private val triggeredMilestones = mutableSetOf<Int>()
    private var activeTurnStartMs: Long = 0L
    private var lastSentMs: Long = 0L
    private var isApproachingActiveTurn: Boolean = false

    @Synchronized
    fun evaluate(state: NavigationState, settings: AppSettings): BandAlertPayload? {
        if (!settings.enabled) return null

        val nowMs = clock()
        latestState = state
        val signature = buildTurnSignature(state)
        val isNewTurn = signature != lastTurnSignature

        if (isNewTurn) {
            lastTurnSignature = signature
            triggeredMilestones.clear()
            activeTurnStartMs = nowMs
            isApproachingActiveTurn = false
        }

        val sortedMilestones = settings.milestonesMeters.sortedDescending()
        val maxMilestone = sortedMilestones.firstOrNull() ?: 200
        val distance = state.distanceMeters

        if (settings.approachingTurnOnly) {
            // Stay silent on straight segments beyond the maximum approaching milestone.
            if (state.maneuver == ManeuverType.STRAIGHT && (distance == null || distance > maxMilestone)) {
                isApproachingActiveTurn = false
                return null
            }
            // Also stay silent on upcoming turns that are still far away (> maxMilestone).
            if (state.maneuver != ManeuverType.ARRIVE && distance != null && distance > maxMilestone) {
                isApproachingActiveTurn = false
                return null
            }
        }

        val wasApproaching = isApproachingActiveTurn
        isApproachingActiveTurn = true
        if (!wasApproaching) {
            activeTurnStartMs = nowMs
        }

        // Always alert immediately upon arrival.
        if (state.maneuver == ManeuverType.ARRIVE && isNewTurn) {
            lastSentMs = nowMs
            return Band8Formatter.format(state, settings, isKeepLitPing = false)
        }

        // Check if we crossed a new enabled distance milestone (e.g. 300 -> 200 -> 100 -> 50).
        if (distance != null && sortedMilestones.isNotEmpty()) {
            val crossedMilestone = sortedMilestones
                .filter { m -> distance <= m && m !in triggeredMilestones }
                .minOrNull()

            if (crossedMilestone != null) {
                // Mark this and all larger milestones as triggered so we don't fire backwards.
                sortedMilestones.filter { it >= crossedMilestone }.forEach { triggeredMilestones.add(it) }
                if (activeTurnStartMs == 0L) activeTurnStartMs = nowMs
                lastSentMs = nowMs
                return Band8Formatter.format(state, settings, isKeepLitPing = false)
            }
        }

        // If approachingTurnOnly is OFF, allow new turns or cooldown-spaced updates to pass through.
        if (!settings.approachingTurnOnly) {
            if (isNewTurn || nowMs - lastSentMs >= settings.minAlertCooldownMs) {
                lastSentMs = nowMs
                return Band8Formatter.format(state, settings, isKeepLitPing = false)
            }
        } else if (isNewTurn && distance == null) {
            // Turn without parsed distance (rare edge case) - still show once.
            lastSentMs = nowMs
            return Band8Formatter.format(state, settings, isKeepLitPing = false)
        }

        return null
    }

    /**
     * Returns a refreshed [BandAlertPayload] if Keep-Lit Re-ping is enabled and
     * the interval + duration window conditions are met.
     */
    @Synchronized
    fun shouldSendKeepLitPing(settings: AppSettings): BandAlertPayload? {
        if (!settings.enabled) return null
        if (settings.keepLitDuration == KeepLitDuration.OFF) return null
        if (!isApproachingActiveTurn) return null

        val state = latestState ?: return null
        if (state.maneuver == ManeuverType.ARRIVE) return null

        val nowMs = clock()
        if (lastSentMs == 0L) return null

        val intervalMs = settings.keepLitIntervalSec * 1000L
        if (nowMs - lastSentMs < intervalMs) return null

        val withinDurationWindow = when (settings.keepLitDuration) {
            KeepLitDuration.OFF -> false
            KeepLitDuration.UNTIL_PASSED -> true
            else -> (nowMs - activeTurnStartMs) <= settings.keepLitDuration.seconds * 1000L
        }

        if (!withinDurationWindow) return null

        lastSentMs = nowMs
        return Band8Formatter.format(state, settings, isKeepLitPing = true)
    }

    @Synchronized
    fun reset() {
        lastTurnSignature = null
        latestState = null
        triggeredMilestones.clear()
        activeTurnStartMs = 0L
        lastSentMs = 0L
        isApproachingActiveTurn = false
    }

    private fun buildTurnSignature(state: NavigationState): String {
        val normalizedStreet = state.streetName.trim().lowercase()
        return "${state.maneuver.name}::$normalizedStreet"
    }
}
