package com.SysArchX.ajustes

import android.app.Activity
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import com.SysArchX.ajustes.data.system.LocalProfile
import com.SysArchX.ajustes.data.system.ProfileState
import com.SysArchX.ajustes.data.system.rememberSystemState
import com.SysArchX.ajustes.ui.components.LocalClickSound
import com.SysArchX.ajustes.ui.components.rememberClickSound
import com.SysArchX.ajustes.ui.screens.AboutScreen
import com.SysArchX.ajustes.ui.screens.AccountScreen
import com.SysArchX.ajustes.ui.screens.AppearanceScreen
import com.SysArchX.ajustes.ui.screens.BackupScreen
import com.SysArchX.ajustes.ui.screens.BatteryScreen
import com.SysArchX.ajustes.ui.screens.ControlCenterScreen
import com.SysArchX.ajustes.ui.screens.DisplayScreen
import com.SysArchX.ajustes.ui.screens.FocusScreen
import com.SysArchX.ajustes.ui.screens.GameCenterScreen
import com.SysArchX.ajustes.ui.screens.GeneralScreen
import com.SysArchX.ajustes.ui.screens.HomeScreen
import com.SysArchX.ajustes.ui.screens.HomeScreenSettingsScreen
import com.SysArchX.ajustes.ui.screens.ICloudScreen
import com.SysArchX.ajustes.ui.screens.Route
import com.SysArchX.ajustes.ui.screens.SiriScreen
import com.SysArchX.ajustes.ui.screens.SoftwareUpdateScreen
import com.SysArchX.ajustes.ui.screens.SoundScreen
import com.SysArchX.ajustes.ui.screens.StorageScreen
import com.SysArchX.ajustes.ui.screens.WalletScreen
import com.SysArchX.ajustes.ui.theme.AjustesTheme
import com.SysArchX.ajustes.ui.theme.AppearanceController
import com.SysArchX.ajustes.ui.theme.AppearanceMode

private const val PREFS = "ajustes_prefs"
private const val KEY_APPEARANCE = "appearance"
private const val KEY_PROFILE_NAME = "profile_name"
private const val KEY_PROFILE_EMAIL = "profile_email"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AjustesRoot()
        }
    }
}

@Composable
private fun AjustesRoot() {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }

    var appearanceMode by remember {
        mutableStateOf(
            AppearanceMode.entries.getOrElse(prefs.getInt(KEY_APPEARANCE, AppearanceMode.System.ordinal)) {
                AppearanceMode.System
            }
        )
    }
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (appearanceMode) {
        AppearanceMode.System -> systemDark
        AppearanceMode.Light -> false
        AppearanceMode.Dark -> true
    }
    val appearance = remember(appearanceMode, darkTheme, prefs) {
        AppearanceController(appearanceMode, darkTheme) { mode ->
            appearanceMode = mode
            prefs.edit().putInt(KEY_APPEARANCE, mode.ordinal).apply()
        }
    }

    // Perfil definido pela pessoa (nome e e-mail editáveis na tela Conta Apple).
    var profileName by remember { mutableStateOf(prefs.getString(KEY_PROFILE_NAME, "") ?: "") }
    var profileEmail by remember { mutableStateOf(prefs.getString(KEY_PROFILE_EMAIL, "") ?: "") }
    val profile = remember(profileName, profileEmail, prefs) {
        ProfileState(
            name = profileName,
            email = profileEmail,
            setName = { value ->
                profileName = value
                prefs.edit().putString(KEY_PROFILE_NAME, value).apply()
            },
            setEmail = { value ->
                profileEmail = value
                prefs.edit().putString(KEY_PROFILE_EMAIL, value).apply()
            },
        )
    }

    val window = (context as? Activity)?.window
    SideEffect {
        if (window != null) {
            WindowCompat.getInsetsController(window, window.decorView).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    AjustesTheme(darkTheme = darkTheme, appearance = appearance) {
        CompositionLocalProvider(LocalProfile provides profile) {
            AjustesApp()
        }
    }
}

@Composable
private fun AjustesApp() {
    val systemState = rememberSystemState()
    val clickSound = rememberClickSound()
    var stack by remember { mutableStateOf<List<Route>>(listOf(Route.Home)) }
    val push: (Route) -> Unit = { route -> stack = stack + route }
    val back: () -> Unit = { if (stack.size > 1) stack = stack.dropLast(1) }

    BackHandler(enabled = stack.size > 1) { back() }
    LaunchedEffect(stack) { systemState.refresh() }

    CompositionLocalProvider(LocalClickSound provides clickSound) {
        AnimatedContent(
            targetState = stack,
            transitionSpec = {
                val forward = targetState.size >= initialState.size
                if (forward) {
                    (
                        slideInHorizontally(animationSpec = tween(340, easing = FastOutSlowInEasing)) { width -> width } +
                            fadeIn(tween(220))
                        ) togetherWith (
                        slideOutHorizontally(animationSpec = tween(340, easing = FastOutSlowInEasing)) { width -> -width / 4 } +
                            fadeOut(tween(200))
                        )
                } else {
                    (
                        slideInHorizontally(animationSpec = tween(340, easing = FastOutSlowInEasing)) { width -> -width / 4 } +
                            fadeIn(tween(220))
                        ) togetherWith (
                        slideOutHorizontally(animationSpec = tween(340, easing = FastOutSlowInEasing)) { width -> width } +
                            fadeOut(tween(200))
                        )
                }
            },
            label = "ajustes-nav",
            modifier = Modifier.fillMaxSize(),
        ) { currentStack ->
            when (val route = currentStack.last()) {
                Route.Home -> HomeScreen(systemState = systemState, onOpenRoute = push)
                Route.Account -> AccountScreen(state = systemState, onBack = back, onOpen = push)
                Route.General -> GeneralScreen(state = systemState, onBack = back, onOpen = push)
                Route.About -> AboutScreen(state = systemState, onBack = back, onOpen = push)
                Route.Storage -> StorageScreen(state = systemState, onBack = back)
                Route.SoftwareUpdate -> SoftwareUpdateScreen(state = systemState, onBack = back)
                Route.Backup -> BackupScreen(state = systemState, onBack = back)
                Route.Battery -> BatteryScreen(state = systemState, onBack = back)
                Route.Display -> DisplayScreen(state = systemState, onBack = back)
                Route.Appearance -> AppearanceScreen(onBack = back)
                Route.Sound -> SoundScreen(state = systemState, onBack = back)
                Route.ControlCenter -> ControlCenterScreen(onBack = back)
                Route.Siri -> SiriScreen(onBack = back)
                Route.HomeScreenSettings -> HomeScreenSettingsScreen(onBack = back)
                Route.Focus -> FocusScreen(state = systemState, onBack = back)
                Route.Wallet -> WalletScreen(state = systemState, onBack = back)
                Route.GameCenter -> GameCenterScreen(state = systemState, onBack = back)
                Route.ICloud -> ICloudScreen(state = systemState, onBack = back, onOpen = push)
            }
        }
    }
}
