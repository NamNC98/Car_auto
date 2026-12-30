package com.drivenova.auto

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drivenova.auto.model.DockPosition
import com.drivenova.auto.model.SplitLayoutMode
import com.drivenova.auto.ui.dashboard.SplitScreenWorkspace
import com.drivenova.auto.ui.dock.SmartDock
import com.drivenova.auto.ui.overlay.FloatingCallCard
import com.drivenova.auto.ui.overlay.FloatingSpeedBubble
import com.drivenova.auto.ui.overlay.LunarCalendarDialog
import com.drivenova.auto.ui.settings.SettingsDialog
import com.drivenova.auto.ui.theme.DriveNovaTheme
import com.drivenova.auto.viewmodel.DashboardViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private val viewModel: DashboardViewModel by viewModels()
    private var lastSteeringKeyTime = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContent {
            val settings by viewModel.settings.collectAsState()
            DriveNovaTheme(settings = settings) {
                DriveNovaRootScreen(viewModel = viewModel)
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_HEADSETHOOK || keyCode == KeyEvent.KEYCODE_MEDIA_NEXT) {
            val now = System.currentTimeMillis()
            if (now - lastSteeringKeyTime < 450L) {
                viewModel.voiceAssistant.startListening()
                lastSteeringKeyTime = 0L
                return true
            }
            lastSteeringKeyTime = now
        }
        return super.onKeyDown(keyCode, event)
    }
}

@Composable
private fun DriveNovaRootScreen(viewModel: DashboardViewModel) {
    val settings by viewModel.settings.collectAsState()
    val panes by viewModel.panes.collectAsState()
    val splitRatio by viewModel.primarySplitRatio.collectAsState()
    val dockCollapsed by viewModel.dockCollapsed.collectAsState()
    val showSettings by viewModel.showSettings.collectAsState()
    val showLunar by viewModel.showLunarDialog.collectAsState()
    val showAppDrawer by viewModel.showAppDrawer.collectAsState()
    val activeCall by viewModel.activeCall.collectAsState()
    val speedKmh by viewModel.speedTracker.speedKmh.collectAsState()
    val isListeningVoice by viewModel.voiceAssistant.isListening.collectAsState()
    val volumeHud by viewModel.volumeHudPercent.collectAsState()
    val banner by viewModel.connectionBanner.collectAsState()
    val installedApps by viewModel.installedApps.collectAsState()

    val context = LocalContext.current

    LaunchedEffect(volumeHud) {
        if (volumeHud != null) {
            delay(1500L)
            viewModel.clearVolumeHud()
        }
    }

    LaunchedEffect(banner) {
        if (banner != null) {
            delay(4000L)
            viewModel.dismissBanner()
        }
    }

    val backgroundBrush = Brush.linearGradient(
        listOf(settings.backgroundPreset.startColor, settings.backgroundPreset.endColor)
    )

    val cycleLayout: () -> Unit = {
        val next = when (settings.splitLayout) {
            SplitLayoutMode.SINGLE -> SplitLayoutMode.SPLIT_2
            SplitLayoutMode.SPLIT_2 -> SplitLayoutMode.SPLIT_3
            SplitLayoutMode.SPLIT_3 -> SplitLayoutMode.GRID_4
            SplitLayoutMode.GRID_4 -> SplitLayoutMode.SINGLE
        }
        viewModel.updateSettings { it.copy(splitLayout = next) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    var lastY: Float? = null
                    do {
                        val event = awaitPointerEvent()
                        val pressedCount = event.changes.count { it.pressed }
                        if (pressedCount == 3) {
                            viewModel.setShowAppDrawer(true)
                        } else if (pressedCount == 2) {
                            val avgY = event.changes.filter { it.pressed }.map { it.position.y }.average().toFloat()
                            lastY?.let { prev ->
                                val dy = prev - avgY
                                if (dy > 42f) {
                                    viewModel.adjustVolumeByGesture(+1)
                                    lastY = avgY
                                } else if (dy < -42f) {
                                    viewModel.adjustVolumeByGesture(-1)
                                    lastY = avgY
                                }
                            } ?: run { lastY = avgY }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
    ) {
        val dockComposable: @Composable () -> Unit = {
            if (!dockCollapsed) {
                SmartDock(
                    settings = settings,
                    isListeningVoice = isListeningVoice,
                    onCycleLayout = cycleLayout,
                    onVoiceClick = { viewModel.voiceAssistant.startListening() },
                    onOpenApps = { viewModel.setShowAppDrawer(true) },
                    onOpenSettings = { viewModel.setShowSettings(true) },
                    onOpenLunarCalendar = { viewModel.setShowLunarDialog(true) },
                    onCollapseDock = { viewModel.toggleDockCollapsed() }
                )
            }
        }

        val workspaceComposable: @Composable (Modifier) -> Unit = { mod ->
            SplitScreenWorkspace(
                layoutMode = settings.splitLayout,
                panes = panes,
                splitRatio = splitRatio,
                onSplitRatioChange = viewModel::setSplitRatio,
                onSwapPanes = viewModel::swapPanes,
                onChangePaneModule = { idx, module -> viewModel.assignModuleToPane(idx, module) },
                onDemoCall = viewModel::triggerDemoIncomingCall,
                modifier = mod
            )
        }

        when (settings.dockPosition) {
            DockPosition.LEFT -> Row(Modifier.fillMaxSize()) {
                dockComposable()
                workspaceComposable(Modifier.weight(1f))
            }
            DockPosition.RIGHT -> Row(Modifier.fillMaxSize()) {
                workspaceComposable(Modifier.weight(1f))
                dockComposable()
            }
            DockPosition.TOP -> Column(Modifier.fillMaxSize()) {
                dockComposable()
                workspaceComposable(Modifier.weight(1f))
            }
            DockPosition.BOTTOM -> Column(Modifier.fillMaxSize()) {
                workspaceComposable(Modifier.weight(1f))
                dockComposable()
            }
        }

        if (dockCollapsed) {
            FloatingActionButton(
                onClick = { viewModel.toggleDockCollapsed() },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
            ) {
                Icon(Icons.Rounded.Menu, contentDescription = "Mở Dock")
            }
        }

        if (settings.speedBubbleEnabled) {
            FloatingSpeedBubble(
                speedKmh = speedKmh,
                speedLimitKmh = settings.speedLimitKmh,
                style = settings.speedBubbleStyle,
                modifier = Modifier.align(Alignment.TopEnd)
            )
        }

        activeCall?.let { call ->
            FloatingCallCard(
                call = call,
                onAnswer = viewModel::answerCall,
                onToggleMute = viewModel::toggleCallMute,
                onDecline = viewModel::dismissCall,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }

        volumeHud?.let { vol ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xDD0F172A))
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Âm lượng: $vol%", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        banner?.let { msg ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
            ) {
                Text(
                    msg,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        if (settings.dimPhoneScreenMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.92f))
                    .clickable { viewModel.updateSettings { it.copy(dimPhoneScreenMode = false) } },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Chế độ tiết kiệm pin màn hình đang bật • Chạm để đánh thức",
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 14.sp
                )
            }
        }
    }

    if (showSettings) {
        SettingsDialog(
            settings = settings,
            onUpdate = viewModel::updateSettings,
            onDismiss = { viewModel.setShowSettings(false) }
        )
    }

    if (showLunar) {
        LunarCalendarDialog(onDismiss = { viewModel.setShowLunarDialog(false) })
    }

    if (showAppDrawer) {
        AlertDialog(
            onDismissRequest = { viewModel.setShowAppDrawer(false) },
            title = { Text("Ứng dụng trên thiết bị (${installedApps.size})", fontWeight = FontWeight.Bold) },
            text = {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 110.dp),
                    modifier = Modifier.height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(installedApps, key = { it.packageName }) { app ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                            modifier = Modifier.clickable {
                                viewModel.setShowAppDrawer(false)
                                val launch = context.packageManager.getLaunchIntentForPackage(app.packageName)
                                if (launch != null) {
                                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    context.startActivity(launch)
                                }
                            }
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(10.dp)
                            ) {
                                Icon(Icons.Rounded.Apps, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(4.dp))
                                Text(app.label, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.setShowAppDrawer(false) }) { Text("Đóng") }
            }
        )
    }
}
