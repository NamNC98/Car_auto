package com.drivenova.auto.ui.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drivenova.auto.model.*

@Composable
fun SettingsDialog(
    settings: DashboardSettings,
    onUpdate: ((DashboardSettings) -> DashboardSettings) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cài đặt DriveNova Auto", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SectionLabel("Chế độ hoạt động")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.appMode == mode,
                            onClick = { onUpdate { it.copy(appMode = mode) } },
                            label = { Text(mode.label, fontSize = 12.sp) }
                        )
                    }
                }

                SectionLabel("Vị trí & Kiểu Thanh Dock")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DockPosition.entries.forEach { pos ->
                        FilterChip(
                            selected = settings.dockPosition == pos,
                            onClick = { onUpdate { it.copy(dockPosition = pos) } },
                            label = { Text(pos.label, fontSize = 12.sp) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DockStyle.entries.forEach { style ->
                        FilterChip(
                            selected = settings.dockStyle == style,
                            onClick = { onUpdate { it.copy(dockStyle = style) } },
                            label = { Text(style.label, fontSize = 12.sp) }
                        )
                    }
                }
                ToggleRow("Tự ẩn Dock thành nút nổi", settings.dockAutoHide) { v ->
                    onUpdate { it.copy(dockAutoHide = v) }
                }

                SectionLabel("Giao diện & 6 Màu nhấn")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ThemeSchedule.entries.forEach { sch ->
                        FilterChip(
                            selected = settings.themeSchedule == sch,
                            onClick = { onUpdate { it.copy(themeSchedule = sch) } },
                            label = { Text(sch.label, fontSize = 11.sp) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AccentPalette.entries.forEach { palette ->
                        val selected = settings.accentPalette == palette
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(palette.primary)
                                .border(if (selected) 3.dp else 1.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                .clickable { onUpdate { it.copy(accentPalette = palette) } }
                        )
                    }
                }

                SectionLabel("Bong bóng tốc độ & Giới hạn")
                ToggleRow("Hiển thị bong bóng tốc độ GPS", settings.speedBubbleEnabled) { v ->
                    onUpdate { it.copy(speedBubbleEnabled = v) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SpeedBubbleStyle.entries.forEach { st ->
                        FilterChip(
                            selected = settings.speedBubbleStyle == st,
                            onClick = { onUpdate { it.copy(speedBubbleStyle = st) } },
                            label = { Text(st.label, fontSize = 11.sp) }
                        )
                    }
                }

                SectionLabel("Âm thanh (EQ) & Tự động hóa")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EqPreset.entries.forEach { eq ->
                        FilterChip(
                            selected = settings.eqPreset == eq,
                            onClick = { onUpdate { it.copy(eqPreset = eq) } },
                            label = { Text(eq.label, fontSize = 11.sp) }
                        )
                    }
                }
                ToggleRow("Hạ nhỏ nhạc khi đọc chỉ đường", settings.autoDuckOnNav) { v ->
                    onUpdate { it.copy(autoDuckOnNav = v) }
                }
                ToggleRow("Tự dừng phát nhạc khi rời xe", settings.autoPauseOnDisconnect) { v ->
                    onUpdate { it.copy(autoPauseOnDisconnect = v) }
                }
                ToggleRow("Chế độ tiết kiệm pin màn hình (OLED Dim)", settings.dimPhoneScreenMode) { v ->
                    onUpdate { it.copy(dimPhoneScreenMode = v) }
                }

                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Mở nhanh Tùy chọn nhà phát triển")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Xong") }
        }
    )
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
