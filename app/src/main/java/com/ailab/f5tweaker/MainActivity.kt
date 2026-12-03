package com.ailab.f5tweaker

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ailab.f5tweaker.shizuku.ShizukuCommandRunner
import com.ailab.f5tweaker.theme.F5TweakerTheme
import com.ailab.f5tweaker.theme.ThemeMode
import com.ailab.f5tweaker.ui.TweaksScreen
import com.ailab.f5tweaker.ui.TweaksViewModel
import rikka.shizuku.Shizuku

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val viewModelFactory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return TweaksViewModel(ShizukuCommandRunner()) as T
            }
        }

        setContent {
            var themeMode by rememberSaveable { mutableStateOf(ThemeMode.SYSTEM) }
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            LaunchedEffect(darkTheme) {
                val barStyle = if (darkTheme) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    )
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
            }

            F5TweakerTheme(darkTheme = darkTheme) {
                val viewModel: TweaksViewModel = viewModel(factory = viewModelFactory)
                val uiState by viewModel.uiState.collectAsState()

                DisposableEffect(Unit) {
                    val listener = Shizuku.OnBinderReceivedListener {
                        checkShizukuState(viewModel)
                    }
                    val deadListener = Shizuku.OnBinderDeadListener {
                        checkShizukuState(viewModel)
                    }
                    val requestListener = Shizuku.OnRequestPermissionResultListener { requestCode, _ ->
                        if (requestCode == 1) {
                            checkShizukuState(viewModel)
                        }
                    }

                    Shizuku.addBinderReceivedListenerSticky(listener)
                    Shizuku.addBinderDeadListener(deadListener)
                    Shizuku.addRequestPermissionResultListener(requestListener)

                    checkShizukuState(viewModel)

                    onDispose {
                        Shizuku.removeBinderReceivedListener(listener)
                        Shizuku.removeBinderDeadListener(deadListener)
                        Shizuku.removeRequestPermissionResultListener(requestListener)
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TweaksScreen(
                        uiState = uiState,
                        themeMode = themeMode,
                        onToggleTheme = {
                            themeMode = when (themeMode) {
                                ThemeMode.SYSTEM -> ThemeMode.DARK
                                ThemeMode.DARK -> ThemeMode.LIGHT
                                ThemeMode.LIGHT -> ThemeMode.SYSTEM
                            }
                        },
                        onRequestShizukuPermission = { Shizuku.requestPermission(1) },
                        viewModel = viewModel
                    )
                }
            }
        }
    }

    private fun checkShizukuState(viewModel: TweaksViewModel) {
        val isAvailable = Shizuku.pingBinder()
        var isAuthorized = false
        if (isAvailable) {
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                isAuthorized = true
            } else if (!Shizuku.shouldShowRequestPermissionRationale()) {
                Shizuku.requestPermission(1)
            }
        }
        viewModel.updateShizukuStatus(isAvailable, isAuthorized)
    }
}
