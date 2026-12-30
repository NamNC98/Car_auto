package com.drivenova.auto.viewmodel

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.drivenova.auto.model.*
import com.drivenova.auto.service.CarAudioController
import com.drivenova.auto.service.CarConnectionMonitor
import com.drivenova.auto.service.GpsSpeedTracker
import com.drivenova.auto.service.VoiceAssistantManager
import com.drivenova.auto.service.VoiceCommandAction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val _settings = MutableStateFlow(DashboardSettings())
    val settings: StateFlow<DashboardSettings> = _settings.asStateFlow()

    private val _panes = MutableStateFlow(
        listOf(
            PaneState(0, PaneModuleType.NOVA_MAP),
            PaneState(1, PaneModuleType.NOVA_TUBE),
            PaneState(2, PaneModuleType.NOVA_COMMS),
            PaneState(3, PaneModuleType.NOVA_BROWSER)
        )
    )
    val panes: StateFlow<List<PaneState>> = _panes.asStateFlow()

    private val _primarySplitRatio = MutableStateFlow(0.55f)
    val primarySplitRatio: StateFlow<Float> = _primarySplitRatio.asStateFlow()

    private val _dockCollapsed = MutableStateFlow(false)
    val dockCollapsed: StateFlow<Boolean> = _dockCollapsed.asStateFlow()

    private val _showSettings = MutableStateFlow(false)
    val showSettings: StateFlow<Boolean> = _showSettings.asStateFlow()

    private val _showLunarDialog = MutableStateFlow(false)
    val showLunarDialog: StateFlow<Boolean> = _showLunarDialog.asStateFlow()

    private val _showAppDrawer = MutableStateFlow(false)
    val showAppDrawer: StateFlow<Boolean> = _showAppDrawer.asStateFlow()

    private val _activeCall = MutableStateFlow<IncomingCallInfo?>(null)
    val activeCall: StateFlow<IncomingCallInfo?> = _activeCall.asStateFlow()

    private val _volumeHudPercent = MutableStateFlow<Int?>(null)
    val volumeHudPercent: StateFlow<Int?> = _volumeHudPercent.asStateFlow()

    private val _connectionBanner = MutableStateFlow<String?>(null)
    val connectionBanner: StateFlow<String?> = _connectionBanner.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledAppItem>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppItem>> = _installedApps.asStateFlow()

    val speedTracker = GpsSpeedTracker(application)
    val audioController = CarAudioController(application)
    val voiceAssistant = VoiceAssistantManager(application, ::handleVoiceAction)

    private val connectionMonitor = CarConnectionMonitor(
        context = application,
        onCarConnected = {
            _connectionBanner.value = "Đã kết nối xe • Sẵn sàng lái xe"
        },
        onCarDisconnected = {
            if (_settings.value.autoPauseOnDisconnect) {
                audioController.pauseActiveMedia()
            }
            _connectionBanner.value = "Đã ngắt kết nối xe • Tự động tạm dừng nhạc"
        }
    )

    init {
        speedTracker.start()
        connectionMonitor.start()
        loadInstalledApps()
    }

    private fun loadInstalledApps() {
        viewModelScope.launch(Dispatchers.IO) {
            val pm = getApplication<Application>().packageManager
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val resolved = pm.queryIntentActivities(intent, 0)
            val items = resolved.map { info ->
                InstalledAppItem(
                    label = info.loadLabel(pm).toString(),
                    packageName = info.activityInfo.packageName
                )
            }.sortedBy { it.label.lowercase() }
            _installedApps.value = items
        }
    }

    fun updateSettings(transform: (DashboardSettings) -> DashboardSettings) {
        val updated = transform(_settings.value)
        _settings.value = updated
        audioController.applyEqPreset(updated.eqPreset)
        if (!updated.dockAutoHide) {
            _dockCollapsed.value = false
        }
    }

    fun setSplitRatio(ratio: Float) {
        _primarySplitRatio.value = ratio.coerceIn(0.25f, 0.75f)
    }

    fun swapPanes(firstIndex: Int, secondIndex: Int) {
        _panes.update { current ->
            if (firstIndex !in current.indices || secondIndex !in current.indices) return@update current
            val mutable = current.toMutableList()
            val temp = mutable[firstIndex]
            mutable[firstIndex] = mutable[secondIndex]
            mutable[secondIndex] = temp
            mutable
        }
    }

    fun assignModuleToPane(paneIndex: Int, module: PaneModuleType, customUrl: String? = null) {
        _panes.update { current ->
            current.mapIndexed { idx, pane ->
                if (idx == paneIndex) pane.copy(moduleType = module, customUrl = customUrl) else pane
            }
        }
    }

    fun toggleDockCollapsed() {
        _dockCollapsed.value = !_dockCollapsed.value
    }

    fun setShowSettings(visible: Boolean) {
        _showSettings.value = visible
    }

    fun setShowLunarDialog(visible: Boolean) {
        _showLunarDialog.value = visible
    }

    fun setShowAppDrawer(visible: Boolean) {
        _showAppDrawer.value = visible
    }

    fun triggerDemoIncomingCall() {
        _activeCall.value = IncomingCallInfo("Nguyễn Minh Anh", "0912 345 678", isMuted = false, isActive = false)
    }

    fun answerCall() {
        _activeCall.update { it?.copy(isActive = true) }
    }

    fun toggleCallMute() {
        _activeCall.update { it?.copy(isMuted = !it.isMuted) }
    }

    fun dismissCall() {
        _activeCall.value = null
    }

    fun adjustVolumeByGesture(delta: Int) {
        val percent = audioController.adjustMediaVolume(delta)
        _volumeHudPercent.value = percent
    }

    fun clearVolumeHud() {
        _volumeHudPercent.value = null
    }

    fun dismissBanner() {
        _connectionBanner.value = null
    }

    private fun handleVoiceAction(action: VoiceCommandAction) {
        when (action) {
            is VoiceCommandAction.OpenModuleInPane -> {
                val url = when (action.module) {
                    PaneModuleType.NOVA_TUBE -> action.query?.let {
                        "https://m.youtube.com/results?search_query=${it.replace(" ", "+")}"
                    }
                    PaneModuleType.NOVA_MAP -> action.query?.let {
                        "https://www.openstreetmap.org/search?query=${it.replace(" ", "+")}"
                    }
                    else -> null
                }
                assignModuleToPane(action.paneIndex, action.module, url)
                voiceAssistant.speak("Đã mở ${action.module.title} tại ô ${action.paneIndex + 1}")
            }
            is VoiceCommandAction.ChangeLayout -> {
                updateSettings { it.copy(splitLayout = action.layoutMode) }
                voiceAssistant.speak("Đã chuyển sang chế độ ${action.layoutMode.label}")
            }
            is VoiceCommandAction.AdjustVolume -> {
                adjustVolumeByGesture(action.delta)
                voiceAssistant.speak(if (action.delta > 0) "Đã tăng âm lượng" else "Đã giảm âm lượng")
            }
            is VoiceCommandAction.SwitchTheme -> {
                updateSettings {
                    it.copy(themeSchedule = if (action.dark) ThemeSchedule.DARK else ThemeSchedule.LIGHT)
                }
                voiceAssistant.speak(if (action.dark) "Đã bật giao diện tối" else "Đã bật giao diện sáng")
            }
            is VoiceCommandAction.Unknown -> {
                voiceAssistant.speak("Tôi nghe được: ${action.transcript}")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        speedTracker.stop()
        connectionMonitor.stop()
        audioController.release()
        voiceAssistant.release()
    }
}
