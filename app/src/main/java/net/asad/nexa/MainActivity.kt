package net.asad.nexa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

enum class Screen { Splash, Gate, Setup, Chat, History, Voice, Settings, Permissions, Guide }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Engine.init(this)
        setContent {
            NexaTheme { NexaApp() }
        }
    }
}

@Composable
fun NexaApp() {
    val prefs = Engine.prefs
    var screen by remember { mutableStateOf(Screen.Splash) }
    var backTo by remember { mutableStateOf(Screen.Chat) }

    fun next(): Screen = when {
        !prefs.unlocked -> Screen.Gate
        prefs.userName.isBlank() -> Screen.Setup
        else -> Screen.Chat
    }

    when (screen) {
        Screen.Splash -> SplashScreen { screen = next() }
        Screen.Gate -> GateScreen {
            prefs.unlocked = true
            screen = next()
        }
        Screen.Setup -> SetupScreen(prefs.assistantName) { u, a ->
            prefs.userName = u
            prefs.assistantName = a
            screen = Screen.Chat
        }
        Screen.Chat -> ChatScreen(
            onHistory = { screen = Screen.History },
            onSettings = { screen = Screen.Settings },
            onVoice = { screen = Screen.Voice },
            onPermissions = {
                backTo = Screen.Chat
                screen = Screen.Permissions
            },
            onGuide = {
                backTo = Screen.Chat
                screen = Screen.Guide
            }
        )
        Screen.History -> HistoryScreen(
            onBack = { screen = Screen.Chat },
            onOpen = { screen = Screen.Chat }
        )
        Screen.Voice -> VoiceScreen { screen = Screen.Chat }
        Screen.Settings -> SettingsScreen(
            onBack = { screen = Screen.Chat },
            onLock = {
                prefs.unlocked = false
                screen = Screen.Gate
            },
            onPermissions = {
                backTo = Screen.Settings
                screen = Screen.Permissions
            },
            onGuide = {
                backTo = Screen.Settings
                screen = Screen.Guide
            }
        )
        Screen.Permissions -> PermissionsScreen { screen = backTo }
        Screen.Guide -> GuideScreen { screen = backTo }
    }
}
