package com.SysArchX.calculadora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Composable
import com.SysArchX.calculadora.ui.components.LocalClickSound
import com.SysArchX.calculadora.ui.components.rememberClickSound
import com.SysArchX.calculadora.ui.screens.CalculadoraScreen
import com.SysArchX.calculadora.ui.theme.CalculadoraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalculadoraRoot()
        }
    }
}

@Composable
private fun CalculadoraRoot() {
    val dark = isSystemInDarkTheme()
    val clickSound = rememberClickSound()
    CalculadoraTheme(darkTheme = dark) {
        CompositionLocalProvider(LocalClickSound provides clickSound) {
            CalculadoraApp()
        }
    }
}

@Composable
private fun CalculadoraApp() {
    CalculadoraScreen()
}
