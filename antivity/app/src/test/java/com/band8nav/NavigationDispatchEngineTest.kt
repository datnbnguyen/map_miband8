package com.band8nav

import com.band8nav.engine.NavigationDispatchEngine
import com.band8nav.model.AppSettings
import com.band8nav.model.KeepLitDuration
import com.band8nav.model.ManeuverType
import com.band8nav.model.NavigationState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationDispatchEngineTest {

    private fun navState(
        maneuver: ManeuverType,
        distanceMeters: Int?,
        street: String = "Phố Huế"
    ) = NavigationState(
        maneuver = maneuver,
        distanceMeters = distanceMeters,
        distanceText = distanceMeters?.let { "$it m" }.orEmpty(),
        streetName = street,
        subText = "10 phút",
        etaText = "10 phút",
        rawTitle = "",
        rawText = street,
        timestampMs = 0L
    )

    @Test
    fun approachingTurnOnlySuppressesFarRoadsAndTriggersMilestonesOnce() {
        var nowMs = 1_000L
        val engine = NavigationDispatchEngine(clock = { nowMs })
        val settings = AppSettings(
            approachingTurnOnly = true,
            milestonesMeters = setOf(300, 200, 100, 50)
        )

        // Straight road at 900m -> silent
        assertNull(engine.evaluate(navState(ManeuverType.STRAIGHT, 900, "Giải Phóng"), settings))

        // Far turn at 450m -> silent
        assertNull(engine.evaluate(navState(ManeuverType.TURN_RIGHT, 450, "Phố Huế"), settings))

        // Enters 300m milestone -> alerts
        nowMs += 5_000L
        val alert300 = engine.evaluate(navState(ManeuverType.TURN_RIGHT, 280, "Phố Huế"), settings)
        assertNotNull(alert300)
        assertEquals(280, alert300!!.distanceMeters)

        // Still between 300m and 200m -> no duplicate
        nowMs += 2_000L
        assertNull(engine.evaluate(navState(ManeuverType.TURN_RIGHT, 250, "Phố Huế"), settings))

        // Crosses 200m -> alerts
        nowMs += 2_000L
        val alert200 = engine.evaluate(navState(ManeuverType.TURN_RIGHT, 195, "Phố Huế"), settings)
        assertNotNull(alert200)
        assertEquals(195, alert200!!.distanceMeters)

        // Jumps straight to 45m -> triggers 50m milestone cleanly without re-firing 100m
        nowMs += 2_000L
        val alert50 = engine.evaluate(navState(ManeuverType.TURN_RIGHT, 45, "Phố Huế"), settings)
        assertNotNull(alert50)
        assertEquals(45, alert50!!.distanceMeters)

        // Staying at 40m -> no duplicate
        nowMs += 1_000L
        assertNull(engine.evaluate(navState(ManeuverType.TURN_RIGHT, 40, "Phố Huế"), settings))
    }

    @Test
    fun keepLitPingsAtIntervalAndStopsAfterConfiguredDuration() {
        var nowMs = 10_000L
        val engine = NavigationDispatchEngine(clock = { nowMs })
        val settings = AppSettings(
            approachingTurnOnly = true,
            milestonesMeters = setOf(200, 100, 50),
            keepLitDuration = KeepLitDuration.SEC_15,
            keepLitIntervalSec = 6
        )

        // Trigger initial turn at t = 10s
        val initial = engine.evaluate(navState(ManeuverType.TURN_LEFT, 190, "Hai Bà Trưng"), settings)
        assertNotNull(initial)

        // t = 14s (4s elapsed < 6s interval) -> no ping
        nowMs = 14_000L
        assertNull(engine.shouldSendKeepLitPing(settings))

        // t = 16s (6s elapsed, within 15s window) -> keep-lit ping fires
        nowMs = 16_000L
        val ping1 = engine.shouldSendKeepLitPing(settings)
        assertNotNull(ping1)
        assertTrue(ping1!!.isKeepLitPing)

        // t = 22s (6s since ping1, 12s <= 15s window) -> keep-lit ping fires
        nowMs = 22_000L
        val ping2 = engine.shouldSendKeepLitPing(settings)
        assertNotNull(ping2)
        assertTrue(ping2!!.isKeepLitPing)

        // t = 28s (18s elapsed > 15s window) -> stops pinging
        nowMs = 28_000L
        assertNull(engine.shouldSendKeepLitPing(settings))
    }

    @Test
    fun newTurnResetsMilestonesAndKeepLitWindow() {
        var nowMs = 1_000L
        val engine = NavigationDispatchEngine(clock = { nowMs })
        val settings = AppSettings(
            approachingTurnOnly = true,
            milestonesMeters = setOf(200, 100, 50),
            keepLitDuration = KeepLitDuration.SEC_15,
            keepLitIntervalSec = 8
        )

        assertNotNull(engine.evaluate(navState(ManeuverType.TURN_RIGHT, 180, "Phố Huế"), settings))

        // Advance past 15s window
        nowMs = 30_000L
        assertNull(engine.shouldSendKeepLitPing(settings))

        // New turn arrives -> triggers immediately and gets a fresh 15s window
        val nextTurn = engine.evaluate(navState(ManeuverType.TURN_LEFT, 150, "Tràng Tiền"), settings)
        assertNotNull(nextTurn)

        nowMs = 38_000L
        val ping = engine.shouldSendKeepLitPing(settings)
        assertNotNull(ping)
        assertTrue(ping!!.isKeepLitPing)
    }
}
