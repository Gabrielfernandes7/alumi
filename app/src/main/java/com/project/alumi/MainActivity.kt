package com.project.alumi

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.project.alumi.core.designsystem.AlumiTheme
import com.project.alumi.core.designsystem.AlumiThemeMode
import com.project.alumi.core.navigation.AlumiNavHost
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val appViewModel: AlumiAppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val preference by appViewModel.themePreference.collectAsStateWithLifecycle()
            // The window background (res/values*/themes.xml) covers the frame or two
            // before the saved theme is read, so nothing flashes in the wrong color.
            val chosen = preference ?: return@setContent
            val mode = chosen.resolve(isSystemInDarkTheme())

            LaunchedEffect(mode) {
                val bars = if (mode == AlumiThemeMode.Dark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
            }

            AlumiTheme(mode = mode) {
                AlumiNavHost()
            }
        }
    }
}
