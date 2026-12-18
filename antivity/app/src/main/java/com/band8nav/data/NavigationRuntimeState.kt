package com.band8nav.data

import com.band8nav.model.BandAlertPayload
import com.band8nav.model.NavigationState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Shared in-memory runtime state observed by the Compose UI and updated by the listener/simulator.
 */
object NavigationRuntimeState {
    private const val MAX_LOGS = 30

    private val _isListenerConnected = MutableStateFlow(false)
    val isListenerConnected: StateFlow<Boolean> = _isListenerConnected.asStateFlow()

    private val _isSimulating = MutableStateFlow(false)
    val isSimulating: StateFlow<Boolean> = _isSimulating.asStateFlow()

    private val _currentNavState = MutableStateFlow<NavigationState?>(null)
    val currentNavState: StateFlow<NavigationState?> = _currentNavState.asStateFlow()

    private val _lastAlertPayload = MutableStateFlow<BandAlertPayload?>(null)
    val lastAlertPayload: StateFlow<BandAlertPayload?> = _lastAlertPayload.asStateFlow()

    private val _recentLogs = MutableStateFlow<List<String>>(emptyList())
    val recentLogs: StateFlow<List<String>> = _recentLogs.asStateFlow()

    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    fun setListenerConnected(connected: Boolean) {
        _isListenerConnected.value = connected
    }

    fun setSimulating(simulating: Boolean) {
        _isSimulating.value = simulating
    }

    fun updateNavState(state: NavigationState?) {
        _currentNavState.value = state
    }

    fun updateLastAlert(payload: BandAlertPayload?) {
        _lastAlertPayload.value = payload
    }

    fun addLog(message: String) {
        val stamp = timeFormat.format(Date())
        val entry = "[$stamp] $message"
        _recentLogs.value = (listOf(entry) + _recentLogs.value).take(MAX_LOGS)
    }

    fun clearLogs() {
        _recentLogs.value = emptyList()
    }
}
