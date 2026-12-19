package com.example.sunmap

import android.app.Application
import ru.dgis.sdk.DGis

class SunMapApplication : Application() {

    lateinit var sdkContext: ru.dgis.sdk.Context
        private set

    override fun onCreate() {
        super.onCreate()

        // Инициализация SDK 2ГИС
        sdkContext = DGis.initialize(this)
    }
}