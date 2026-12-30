package com.drivenova.auto.ui.dock

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drivenova.auto.model.DashboardSettings
import com.drivenova.auto.model.DockPosition
import com.drivenova.auto.model.DockStyle
import com.drivenova.auto.model.SplitLayoutMode
import com.drivenova.auto.util.VietnameseLunarCalendar
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun SmartDock(
    settings: DashboardSettings,
    isListeningVoice: Boolean,
    onCycleLayout: () -> Unit,
    onVoiceClick: () -> Unit,
    onOpenApps: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLunarCalendar: () -> Unit,
    onCollapseDock: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentTime by remember { mutableStateOf(LocalTime.now()) }
    val today = remember { LocalDate.now() }
    val lunar = remember(today) { VietnameseLunarCalendar.fromLocalDate(today) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = LocalTime.now()
            delay(15_000L)
        }
    }

    val isVertical = settings.dockPosition == DockPosition.LEFT || settings.dockPosition == DockPosition.RIGHT
    val bgColor = when (settings.dockStyle) {
        DockStyle.SOLID -> MaterialTheme.colorScheme.surface
        DockStyle.FROSTED -> MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
        DockStyle.TRANSPARENT -> MaterialTheme.colorScheme.surface.copy(alpha = 0.28f)
    }

    val containerModifier = modifier
        .padding(8.dp)
        .clip(RoundedCornerShape(24.dp))
        .background(bgColor)
        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
        .padding(10.dp)

    val clockBlock: @Composable () -> Unit = {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .clickable { onOpenLunarCalendar() }
                .padding(horizontal = 6.dp, vertical = 4.dp)
        ) {
            Text(
                text = currentTime.format(DateTimeFormatter.ofPattern("HH:mm")),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = lunar.shortLabel(),
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    if (isVertical) {
        Column(
            modifier = containerModifier.width(74.dp).fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            clockBlock()
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                DockIconButton(Icons.Rounded.Apps, "Ứng dụng", onClick = onOpenApps)
                DockIconButton(
                    icon = Icons.Rounded.GridView,
                    label = settings.splitLayout.label,
                    onClick = onCycleLayout
                )
                DockIconButton(
                    icon = Icons.Rounded.Mic,
                    label = "Giọng nói",
                    highlighted = isListeningVoice,
                    onClick = onVoiceClick
                )
                DockIconButton(Icons.Rounded.Tune, "Cài đặt", onClick = onOpenSettings)
            }
            if (settings.dockAutoHide) {
                IconButton(onClick = onCollapseDock) {
                    Icon(Icons.Rounded.KeyboardDoubleArrowLeft, contentDescription = "Thu gọn", tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                }
            } else {
                Spacer(Modifier.height(4.dp))
            }
        }
    } else {
        Row(
            modifier = containerModifier.height(70.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            clockBlock()
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                DockIconButton(Icons.Rounded.Apps, "Ứng dụng", onClick = onOpenApps)
                DockIconButton(Icons.Rounded.GridView, settings.splitLayout.label, onClick = onCycleLayout)
                DockIconButton(Icons.Rounded.Mic, "Giọng nói", highlighted = isListeningVoice, onClick = onVoiceClick)
                DockIconButton(Icons.Rounded.Tune, "Cài đặt", onClick = onOpenSettings)
            }
            if (settings.dockAutoHide) {
                IconButton(onClick = onCollapseDock) {
                    Icon(Icons.Rounded.KeyboardDoubleArrowDown, contentDescription = "Thu gọn")
                }
            } else {
                Spacer(Modifier.width(8.dp))
            }
        }
    }
}

@Composable
private fun DockIconButton(
    icon: ImageVector,
    label: String,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    val bg = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val tint = if (highlighted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(24.dp))
    }
}
