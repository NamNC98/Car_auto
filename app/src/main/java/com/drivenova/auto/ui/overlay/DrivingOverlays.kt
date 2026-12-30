package com.drivenova.auto.ui.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drivenova.auto.model.IncomingCallInfo
import com.drivenova.auto.model.SpeedBubbleStyle
import com.drivenova.auto.util.VietnameseLunarCalendar
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.roundToInt

@Composable
fun FloatingSpeedBubble(
    speedKmh: Int,
    speedLimitKmh: Int,
    style: SpeedBubbleStyle,
    modifier: Modifier = Modifier
) {
    var offsetX by remember { mutableFloatStateOf(24f) }
    var offsetY by remember { mutableFloatStateOf(24f) }
    val overSpeed = speedKmh > speedLimitKmh

    val borderColor = if (overSpeed) Color(0xFFEF4444) else MaterialTheme.colorScheme.primary
    val bgColor = if (overSpeed) Color(0xDD450A0A) else Color(0xD90F172A)

    Box(
        modifier = modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    offsetX += dragAmount.x
                    offsetY += dragAmount.y
                }
            }
    ) {
        when (style) {
            SpeedBubbleStyle.CLASSIC_CIRCLE -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(40.dp))
                        .background(bgColor)
                        .border(2.dp, borderColor, RoundedCornerShape(40.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$speedKmh", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Color.White)
                        Text("km/h", fontSize = 10.sp, color = Color(0xFFCBD5E1))
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(4.dp, Color(0xFFDC2626), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("$speedLimitKmh", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
                    }
                }
            }
            SpeedBubbleStyle.SPORT_DIGITAL -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(bgColor)
                        .border(2.dp, borderColor, RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text("$speedKmh", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = borderColor)
                    Text("GIỚI HẠN $speedLimitKmh KM/H", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
            SpeedBubbleStyle.MINIMAL_PILL -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(bgColor)
                        .border(1.5.dp, borderColor, RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("$speedKmh km/h", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("| $speedLimitKmh", fontSize = 13.sp, color = Color(0xFFFCA5A5), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun FloatingCallCard(
    call: IncomingCallInfo,
    onAnswer: () -> Unit,
    onToggleMute: () -> Unit,
    onDecline: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .padding(16.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xEE111827))
            .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(24.dp))
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(modifier = Modifier.weight(1f, fill = false)) {
            Text(
                text = if (call.isActive) "Đang đàm thoại" else "Cuộc gọi đến",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
            Text(call.callerName, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(call.callerNumber, fontSize = 12.sp, color = Color(0xFF94A3B8))
        }

        if (!call.isActive) {
            IconButton(
                onClick = onAnswer,
                modifier = Modifier.size(46.dp).clip(CircleShape).background(Color(0xFF10B981))
            ) {
                Icon(Icons.Rounded.Call, contentDescription = "Nghe", tint = Color.White)
            }
        } else {
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier.size(46.dp).clip(CircleShape).background(if (call.isMuted) Color(0xFFF59E0B) else Color(0xFF334155))
            ) {
                Icon(if (call.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic, contentDescription = "Tắt mic", tint = Color.White)
            }
        }

        IconButton(
            onClick = onDecline,
            modifier = Modifier.size(46.dp).clip(CircleShape).background(Color(0xFFEF4444))
        ) {
            Icon(Icons.Rounded.CallEnd, contentDescription = "Từ chối", tint = Color.White)
        }
    }
}

@Composable
fun LunarCalendarDialog(onDismiss: () -> Unit) {
    val today = remember { LocalDate.now() }
    val yearMonth = remember { YearMonth.from(today) }
    val todayLunar = remember { VietnameseLunarCalendar.fromLocalDate(today) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Lịch Tháng ${today.monthValue}/${today.year}", fontWeight = FontWeight.Bold)
                Text(todayLunar.fullLabel(), fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val daysInMonth = yearMonth.lengthOfMonth()
                val rows = (1..daysInMonth).chunked(7)
                rows.forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        week.forEach { day ->
                            val d = LocalDate.of(today.year, today.monthValue, day)
                            val l = VietnameseLunarCalendar.fromLocalDate(d)
                            val isToday = day == today.dayOfMonth
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isToday) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else Color.Transparent)
                                    .padding(vertical = 3.dp)
                            ) {
                                Text("$day", fontSize = 13.sp, fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium)
                                Text("${l.day}/${l.month}", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Đóng") }
        }
    )
}
