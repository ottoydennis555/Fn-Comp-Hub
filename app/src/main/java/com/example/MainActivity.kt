package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.ui.FnCompHubApp
import com.example.ui.components.ErrorRecoveryScreen
import com.example.ui.theme.FnCompHubTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FnCompHubTheme {
                var crashedDetail by remember { mutableStateOf<String?>(null) }

                // Captura errores no controlados de hilos de UI para ofrecer recuperación rápida
                remember {
                    val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
                    Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                        if (thread.name.equals("main", ignoreCase = true)) {
                            crashedDetail = throwable.localizedMessage ?: "Error inesperado en la interfaz"
                        } else {
                            previousHandler?.uncaughtException(thread, throwable)
                        }
                    }
                    true
                }

                if (crashedDetail != null) {
                    ErrorRecoveryScreen(
                        errorTitle = "FN Comp Hub se ha protegido ante un fallo",
                        errorDetail = crashedDetail ?: "Error de ejecución",
                        onRecover = { crashedDetail = null }
                    )
                } else {
                    FnCompHubApp()
                }
            }
        }
    }
}
