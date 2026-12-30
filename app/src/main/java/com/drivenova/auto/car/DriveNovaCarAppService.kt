package com.drivenova.auto.car

import android.content.Intent
import androidx.car.app.CarAppService
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.Session
import androidx.car.app.model.Action
import androidx.car.app.model.ItemList
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import androidx.car.app.validation.HostValidator

class DriveNovaCarAppService : CarAppService() {
    override fun createHostValidator(): HostValidator {
        return HostValidator.ALLOW_ALL_HOSTS_VALIDATOR
    }

    override fun onCreateSession(): Session {
        return DriveNovaCarSession()
    }
}

class DriveNovaCarSession : Session() {
    override fun onCreateScreen(intent: Intent): Screen {
        return DriveNovaMainCarScreen(carContext)
    }
}

class DriveNovaMainCarScreen(carContext: CarContext) : Screen(carContext) {
    override fun onGetTemplate(): Template {
        val listBuilder = ItemList.Builder()
            .addItem(
                Row.Builder()
                    .setTitle("NovaMap Chỉ đường")
                    .addText("Dẫn đường giọng nói tiếng Việt & cảnh báo tốc độ")
                    .setOnClickListener { invalidate() }
                    .build()
            )
            .addItem(
                Row.Builder()
                    .setTitle("Trợ lý giọng nói tiếng Việt")
                    .addText("Ra lệnh tìm đường, phát nhạc, chuyển chế độ")
                    .setOnClickListener { invalidate() }
                    .build()
            )
            .addItem(
                Row.Builder()
                    .setTitle("Cân bằng âm thanh (EQ)")
                    .addText("Tự động hạ nhỏ nhạc khi đọc chỉ đường")
                    .setOnClickListener { invalidate() }
                    .build()
            )

        return ListTemplate.Builder()
            .setSingleList(listBuilder.build())
            .setTitle("DriveNova Auto")
            .setHeaderAction(Action.APP_ICON)
            .build()
    }
}
