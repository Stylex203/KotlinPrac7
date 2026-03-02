package com.example.kotlinprac7

import android.content.*
import android.os.Bundle
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.kotlinprac7.service.RandomService
import com.example.kotlinprac7.ui.random.BindServiceScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


class MainActivity : ComponentActivity() {

    private var randomService: RandomService? = null
    private var isBound by mutableStateOf(false)
    private var currentNumber by mutableStateOf(0)
    private var job: Job? = null

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as RandomService.LocalBinder
            randomService = binder.getService()
            isBound = true
            startUpdatingUI()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isBound = false
            randomService = null
            job?.cancel()
        }
    }

    private fun startUpdatingUI() {
        job?.cancel()
        job = CoroutineScope(Dispatchers.Main).launch {
            while (isBound) {
                currentNumber = randomService?.getRandomNumber() ?: 0
                delay(1000)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { paddingValues ->
                    BindServiceScreen(
                        number = currentNumber,
                        isConnected = isBound,
                        onConnect = {
                            val intent = Intent(this, RandomService::class.java)
                            bindService(intent, connection, Context.BIND_AUTO_CREATE)
                        },
                        onDisconnect = {
                            if (isBound) {
                                unbindService(connection)
                                isBound = false
                                job?.cancel()
                            }
                        },
                        modifier = Modifier.padding(paddingValues)
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isBound) {
            unbindService(connection)
        }
        job?.cancel()
    }
}