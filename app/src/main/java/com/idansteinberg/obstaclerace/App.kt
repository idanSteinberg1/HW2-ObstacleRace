package com.idansteinberg.obstaclerace

import android.app.Application
import com.idansteinberg.obstaclerace.utilities.ScoreManager
import com.idansteinberg.obstaclerace.utilities.SharedPreferencesManager
import com.idansteinberg.obstaclerace.utilities.SignalManager

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        SharedPreferencesManager.init(this)
        SignalManager.init(this)
        ScoreManager.init()
    }
}
