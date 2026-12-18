package com.band8nav.simulator

import android.content.Context
import com.band8nav.data.NavigationRuntimeState
import com.band8nav.data.SettingsRepository
import com.band8nav.dispatch.BandDispatcher
import com.band8nav.engine.Band8Formatter
import com.band8nav.engine.NavigationDispatchEngine
import com.band8nav.model.ManeuverType
import com.band8nav.model.NavigationState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Provides one-tap test alert and a realistic turn-by-turn simulation
 * so users can verify Band 8 screen appearance, milestones, and Keep-Lit behavior.
 */
class NavigationSimulator(context: Context) {

    private val appContext = context.applicationContext
    private val settingsRepository = SettingsRepository.getInstance(appContext)
    private val dispatcher = BandDispatcher(appContext)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var simJob: Job? = null

    fun sendSingleTestAlert() {
        val settings = settingsRepository.settings.value
        val sampleState = NavigationState(
            maneuver = ManeuverType.TURN_RIGHT,
            distanceMeters = 100,
            distanceText = "100 m",
            streetName = "Phố Huế",
            subText = "12 phút · 4,2 km",
            etaText = "12 phút · 4,2 km",
            rawTitle = "100 m · Rẽ phải",
            rawText = "vào Phố Huế",
            timestampMs = System.currentTimeMillis()
        )
        NavigationRuntimeState.updateNavState(sampleState)
        val payload = Band8Formatter.format(sampleState, settings, isKeepLitPing = false)
        dispatcher.sendAlert(payload, settings.deliveryMode)
    }

    fun toggleSimulation() {
        if (NavigationRuntimeState.isSimulating.value) {
            stopSimulation()
        } else {
            startSimulation()
        }
    }

    fun startSimulation() {
        stopSimulation()
        NavigationRuntimeState.setSimulating(true)
        NavigationRuntimeState.addLog("Bắt đầu mô phỏng hành trình qua 2 ngã rẽ...")

        val engine = NavigationDispatchEngine()
        val steps = listOf(
            // Long straight road (should be skipped when approachingTurnOnly = true)
            Step(ManeuverType.STRAIGHT, 850, "850 m", "Giải Phóng", "15 phút · 5,1 km", 2000L),
            // Approaching Turn 1
            Step(ManeuverType.TURN_RIGHT, 280, "280 m", "Phố Huế", "14 phút · 4,5 km", 2500L),
            Step(ManeuverType.TURN_RIGHT, 200, "200 m", "Phố Huế", "13 phút · 4,4 km", 2500L),
            Step(ManeuverType.TURN_RIGHT, 150, "150 m", "Phố Huế", "13 phút · 4,3 km", 3000L),
            Step(ManeuverType.TURN_RIGHT, 100, "100 m", "Phố Huế", "12 phút · 4,2 km", 3000L),
            Step(ManeuverType.TURN_RIGHT, 50, "50 m", "Phố Huế", "12 phút · 4,1 km", 3500L),
            // Approaching Turn 2
            Step(ManeuverType.TURN_LEFT, 180, "180 m", "Hai Bà Trưng", "9 phút · 2,8 km", 2500L),
            Step(ManeuverType.TURN_LEFT, 80, "80 m", "Hai Bà Trưng", "8 phút · 2,7 km", 2500L),
            // Arrived
            Step(ManeuverType.ARRIVE, 0, "0 m", "Hồ Hoàn Kiếm", "Đã đến nơi", 2000L)
        )

        simJob = scope.launch {
            try {
                for (step in steps) {
                    if (!isActive) break
                    val settings = settingsRepository.settings.value
                    val state = NavigationState(
                        maneuver = step.maneuver,
                        distanceMeters = step.distanceMeters,
                        distanceText = step.distanceText,
                        streetName = step.streetName,
                        subText = step.eta,
                        etaText = step.eta,
                        rawTitle = "${step.distanceText} · ${step.maneuver.labelVi}",
                        rawText = step.streetName,
                        timestampMs = System.currentTimeMillis()
                    )
                    NavigationRuntimeState.updateNavState(state)
                    val payload = engine.evaluate(state, settings)
                    if (payload != null) {
                        dispatcher.sendAlert(payload, settings.deliveryMode)
                    }

                    // Poll keep-lit during the step's dwell time in 1-second slices.
                    val slices = (step.dwellMs / 1000L).toInt().coerceAtLeast(1)
                    repeat(slices) {
                        delay(1000L)
                        val latestSettings = settingsRepository.settings.value
                        val ping = engine.shouldSendKeepLitPing(latestSettings)
                        if (ping != null) {
                            dispatcher.sendAlert(ping, latestSettings.deliveryMode)
                        }
                    }
                }
            } finally {
                NavigationRuntimeState.setSimulating(false)
                NavigationRuntimeState.addLog("Kết thúc mô phỏng hành trình.")
            }
        }
    }

    fun stopSimulation() {
        simJob?.cancel()
        simJob = null
        NavigationRuntimeState.setSimulating(false)
    }

    private data class Step(
        val maneuver: ManeuverType,
        val distanceMeters: Int,
        val distanceText: String,
        val streetName: String,
        val eta: String,
        val dwellMs: Long
    )
}
