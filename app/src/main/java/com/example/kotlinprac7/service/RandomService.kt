package com.example.kotlinprac7.service

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import kotlinx.coroutines.*

class RandomService : Service() {

    private val binder = LocalBinder()
    private var randomNumber = 0
    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    inner class LocalBinder : Binder() {
        fun getService(): RandomService = this@RandomService
    }

    override fun onCreate() {
        super.onCreate()
        startRandomNumberGeneration()
    }

    private fun startRandomNumberGeneration() {
        serviceScope.launch {
            while (isActive) {
                randomNumber = kotlin.random.Random.nextInt(0, 101)
                delay(1000)
            }
        }
    }

    fun getRandomNumber(): Int = randomNumber

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}