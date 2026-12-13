package com.example.batterycoach.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.batterycoach.BatteryCoachApp
import com.example.batterycoach.Prefs
import com.example.batterycoach.data.BatterySampleEntity
import com.example.batterycoach.data.BatterySamplerWorker
import com.example.batterycoach.data.ChecklistItem
import com.example.batterycoach.data.ChecklistItems
import com.example.batterycoach.domain.AppUsage
import com.example.batterycoach.domain.BatterySample
import com.example.batterycoach.domain.DrainCalculator
import com.example.batterycoach.domain.DrainStats
import com.example.batterycoach.domain.FlagEngine
import com.example.batterycoach.domain.Range
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Everything the screens need, in one state holder. */
data class CoachUiState(
    val hasUsageAccess: Boolean = false,
    val range: Range = Range.TODAY,
    val apps: List<AppUsage> = emptyList(),
    val latest: BatterySample? = null,
    val logRange: Range = Range.TODAY,
    val logSamples: List<BatterySample> = emptyList(),
    val drain: DrainStats = DrainStats(null, 0),
    val checklist: List<ChecklistItem> = emptyList(),
    val samplingEnabled: Boolean = true,
)

class CoachViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as BatteryCoachApp
    private val dao = app.database.batterySampleDao()

    private val _state = MutableStateFlow(CoachUiState())
    val state: StateFlow<CoachUiState> = _state

    init {
        _state.value = _state.value.copy(samplingEnabled = Prefs.samplingEnabled(application))
        refreshAll()
    }

    /** Call on screen resume so permission and usage data stay current. */
    fun refreshAll() {
        viewModelScope.launch {
            val access = withContext(Dispatchers.IO) { app.usage.hasUsageAccess() }
            _state.value = _state.value.copy(
                hasUsageAccess = access,
                checklist = ChecklistItems.build(app),
            )
            refreshApps()
            refreshLog()
        }
    }

    fun selectRange(range: Range) {
        _state.value = _state.value.copy(range = range)
        viewModelScope.launch { refreshApps() }
    }

    fun selectLogRange(range: Range) {
        _state.value = _state.value.copy(logRange = range)
        viewModelScope.launch { refreshLog() }
    }

    private suspend fun refreshApps() {
        val range = _state.value.range
        val apps = withContext(Dispatchers.IO) {
            app.usage.topApps(range).map { it }
        }
        _state.value = _state.value.copy(apps = apps)
    }

    private suspend fun refreshLog() {
        val range = _state.value.logRange
        val since = System.currentTimeMillis() - range.millis
        val rows: List<BatterySampleEntity> = withContext(Dispatchers.IO) {
            dao.samplesSinceOnce(since)
        }
        val samples = rows.map { it.toDomain() }
        _state.value = _state.value.copy(
            latest = samples.lastOrNull(),
            logSamples = samples,
            drain = DrainCalculator.compute(samples),
        )
    }

    fun setSampling(enabled: Boolean) {
        Prefs.setSamplingEnabled(getApplication(), enabled)
        if (enabled) BatterySamplerWorker.schedule(getApplication())
        else BatterySamplerWorker.cancel(getApplication())
        _state.value = _state.value.copy(samplingEnabled = enabled)
    }

    fun clearLog() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { dao.clear() }
            refreshLog()
        }
    }

    /** Flags for each app in the current list (used by Today). */
    fun flagsFor(app: AppUsage) = FlagEngine.flagsFor(app)
}
