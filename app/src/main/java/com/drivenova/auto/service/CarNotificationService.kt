package com.drivenova.auto.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.drivenova.auto.model.CarMessageNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class CarNotificationService : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val notification = sbn?.notification ?: return
        val extras = notification.extras
        val title = extras.getCharSequence("android.title")?.toString()?.trim().orEmpty()
        val text = extras.getCharSequence("android.text")?.toString()?.trim().orEmpty()
        if (title.isBlank() || text.isBlank()) return

        val appLabel = runCatching {
            val pm = applicationContext.packageManager
            val appInfo = pm.getApplicationInfo(sbn.packageName, 0)
            pm.getApplicationLabel(appInfo).toString()
        }.getOrDefault(sbn.packageName)

        val item = CarMessageNotification(
            id = sbn.postTime,
            appName = appLabel,
            sender = title,
            content = text,
            timestampText = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        )
        _messages.value = (listOf(item) + _messages.value).take(25)
    }

    companion object {
        private val _messages = MutableStateFlow(
            listOf(
                CarMessageNotification(
                    id = 1L,
                    appName = "DriveNova",
                    sender = "Hệ thống",
                    content = "Cấp quyền đọc thông báo để hiển thị tin nhắn Zalo, Messenger ngay trên màn hình xe.",
                    timestampText = "Sẵn sàng"
                )
            )
        )
        val messages: StateFlow<List<CarMessageNotification>> = _messages.asStateFlow()
    }
}
