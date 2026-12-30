package com.drivenova.auto.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drivenova.auto.model.PaneModuleType
import com.drivenova.auto.model.PaneState
import com.drivenova.auto.model.SplitLayoutMode
import com.drivenova.auto.ui.modules.PaneContentRenderer

@Composable
fun SplitScreenWorkspace(
    layoutMode: SplitLayoutMode,
    panes: List<PaneState>,
    splitRatio: Float,
    onSplitRatioChange: (Float) -> Unit,
    onSwapPanes: (Int, Int) -> Unit,
    onChangePaneModule: (Int, PaneModuleType) -> Unit,
    onDemoCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize().padding(8.dp)) {
        val totalWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)

        when (layoutMode) {
            SplitLayoutMode.SINGLE -> {
                PaneCard(
                    pane = panes[0],
                    paneIndex = 0,
                    onSwapNext = {},
                    onSelectModule = { onChangePaneModule(0, it) },
                    onDemoCall = onDemoCall,
                    modifier = Modifier.fillMaxSize()
                )
            }

            SplitLayoutMode.SPLIT_2 -> {
                Row(modifier = Modifier.fillMaxSize()) {
                    PaneCard(
                        pane = panes[0],
                        paneIndex = 0,
                        onSwapNext = { onSwapPanes(0, 1) },
                        onSelectModule = { onChangePaneModule(0, it) },
                        onDemoCall = onDemoCall,
                        modifier = Modifier.weight(splitRatio).fillMaxHeight()
                    )
                    DraggableDivider(
                        onDragDelta = { dx -> onSplitRatioChange(splitRatio + dx / totalWidthPx) }
                    )
                    PaneCard(
                        pane = panes[1],
                        paneIndex = 1,
                        onSwapNext = { onSwapPanes(1, 0) },
                        onSelectModule = { onChangePaneModule(1, it) },
                        onDemoCall = onDemoCall,
                        modifier = Modifier.weight(1f - splitRatio).fillMaxHeight()
                    )
                }
            }

            SplitLayoutMode.SPLIT_3 -> {
                Row(modifier = Modifier.fillMaxSize()) {
                    PaneCard(
                        pane = panes[0],
                        paneIndex = 0,
                        onSwapNext = { onSwapPanes(0, 1) },
                        onSelectModule = { onChangePaneModule(0, it) },
                        onDemoCall = onDemoCall,
                        modifier = Modifier.weight(splitRatio).fillMaxHeight()
                    )
                    DraggableDivider(
                        onDragDelta = { dx -> onSplitRatioChange(splitRatio + dx / totalWidthPx) }
                    )
                    Column(
                        modifier = Modifier.weight(1f - splitRatio).fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PaneCard(
                            pane = panes[1],
                            paneIndex = 1,
                            onSwapNext = { onSwapPanes(1, 2) },
                            onSelectModule = { onChangePaneModule(1, it) },
                            onDemoCall = onDemoCall,
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        )
                        PaneCard(
                            pane = panes[2],
                            paneIndex = 2,
                            onSwapNext = { onSwapPanes(2, 0) },
                            onSelectModule = { onChangePaneModule(2, it) },
                            onDemoCall = onDemoCall,
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        )
                    }
                }
            }

            SplitLayoutMode.GRID_4 -> {
                Row(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier.weight(splitRatio).fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PaneCard(
                            pane = panes[0],
                            paneIndex = 0,
                            onSwapNext = { onSwapPanes(0, 1) },
                            onSelectModule = { onChangePaneModule(0, it) },
                            onDemoCall = onDemoCall,
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        )
                        PaneCard(
                            pane = panes[2],
                            paneIndex = 2,
                            onSwapNext = { onSwapPanes(2, 3) },
                            onSelectModule = { onChangePaneModule(2, it) },
                            onDemoCall = onDemoCall,
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        )
                    }
                    DraggableDivider(
                        onDragDelta = { dx -> onSplitRatioChange(splitRatio + dx / totalWidthPx) }
                    )
                    Column(
                        modifier = Modifier.weight(1f - splitRatio).fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PaneCard(
                            pane = panes[1],
                            paneIndex = 1,
                            onSwapNext = { onSwapPanes(1, 2) },
                            onSelectModule = { onChangePaneModule(1, it) },
                            onDemoCall = onDemoCall,
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        )
                        PaneCard(
                            pane = panes[3],
                            paneIndex = 3,
                            onSwapNext = { onSwapPanes(3, 0) },
                            onSelectModule = { onChangePaneModule(3, it) },
                            onDemoCall = onDemoCall,
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DraggableDivider(onDragDelta: (Float) -> Unit) {
    Box(
        modifier = Modifier
            .width(14.dp)
            .fillMaxHeight()
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, dragAmount ->
                    change.consume()
                    onDragDelta(dragAmount)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(54.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.65f))
        )
    }
}

@Composable
private fun PaneCard(
    pane: PaneState,
    paneIndex: Int,
    onSwapNext: () -> Unit,
    onSelectModule: (PaneModuleType) -> Unit,
    onDemoCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.88f))
            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), RoundedCornerShape(22.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Ô ${paneIndex + 1} • ${pane.moduleType.title}",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onSwapNext, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = "Hoán đổi ô", modifier = Modifier.size(18.dp))
                }
                Box {
                    IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "Đổi ứng dụng", modifier = Modifier.size(18.dp))
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        PaneModuleType.entries.forEach { module ->
                            DropdownMenuItem(
                                text = { Text(module.title) },
                                onClick = {
                                    menuExpanded = false
                                    onSelectModule(module)
                                }
                            )
                        }
                    }
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            PaneContentRenderer(pane = pane, onDemoCall = onDemoCall)
        }
    }
}
