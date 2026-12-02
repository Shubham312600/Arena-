package com.example

import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.PromptRepository
import com.example.data.UserPreferencesRepository
import com.example.data.local.ArenaDatabase
import com.example.network.NetworkMonitor
import com.example.ui.ArenaAppShell
import com.example.ui.ArenaViewModel
import com.example.ui.ArenaViewModelFactory
import com.example.ui.theme.ArenaAiTheme

class MainActivity : ComponentActivity() {

    private val arenaViewModel: ArenaViewModel by viewModels {
        val database = ArenaDatabase.getInstance(applicationContext)
        ArenaViewModelFactory(
            promptRepository = PromptRepository(database.promptSnippetDao()),
            preferencesRepository = UserPreferencesRepository(applicationContext),
            networkMonitor = NetworkMonitor(applicationContext)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            val preferences by arenaViewModel.preferences.collectAsStateWithLifecycle()

            LaunchedEffect(preferences.keepScreenAwake) {
                if (preferences.keepScreenAwake) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            ArenaAiTheme {
                ArenaAppShell(viewModel = arenaViewModel)
            }
        }
    }
}
