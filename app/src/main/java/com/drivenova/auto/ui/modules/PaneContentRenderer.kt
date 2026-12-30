package com.drivenova.auto.ui.modules

import android.annotation.SuppressLint
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.drivenova.auto.model.PaneModuleType
import com.drivenova.auto.model.PaneState
import com.drivenova.auto.service.CarNotificationService

@Composable
fun PaneContentRenderer(
    pane: PaneState,
    onDemoCall: () -> Unit
) {
    when (pane.moduleType) {
        PaneModuleType.NOVA_MAP -> {
            val mapUrl = pane.customUrl ?: "https://www.openstreetmap.org/#map=13/21.0285/105.8542"
            EmbeddedCarWebView(url = mapUrl)
        }
        PaneModuleType.NOVA_TUBE -> {
            val ytUrl = pane.customUrl ?: "https://m.youtube.com"
            EmbeddedCarWebView(url = ytUrl)
        }
        PaneModuleType.NOVA_BROWSER -> {
            val webUrl = pane.customUrl ?: "https://www.google.com"
            EmbeddedCarWebView(url = webUrl)
        }
        PaneModuleType.NOVA_COMMS -> {
            CarCommsPane(onDemoCall = onDemoCall)
        }
        PaneModuleType.APP_LAUNCHER -> {
            Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                Text(
                    "Mở ngăn ứng dụng trên thanh Dock hoặc chạm 3 ngón tay để chọn ứng dụng.",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun EmbeddedCarWebView(url: String) {
    AndroidView(
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                webViewClient = WebViewClient()
                webChromeClient = WebChromeClient()
                loadUrl(url)
            }
        },
        update = { webView ->
            if (webView.url != url && url.isNotBlank()) {
                webView.loadUrl(url)
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun CarCommsPane(onDemoCall: () -> Unit) {
    val messages by CarNotificationService.messages.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Message, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Tin nhắn gần đây", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            FilledTonalButton(onClick = onDemoCall, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Thử thẻ cuộc gọi", fontSize = 12.sp)
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            items(messages, key = { it.id }) { msg ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
                        .padding(10.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${msg.sender} • ${msg.appName}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(msg.timestampText, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(msg.content, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f))
                }
            }
        }
    }
}
