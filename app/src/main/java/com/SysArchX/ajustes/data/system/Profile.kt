package com.SysArchX.ajustes.data.system

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

/** Perfil exibido no cartão de conta. O nome e o e-mail são definidos pela pessoa. */
@Immutable
data class ProfileState(
    val name: String = "Minha Conta",
    val email: String = "",
    val setName: (String) -> Unit = {},
    val setEmail: (String) -> Unit = {},
)

val LocalProfile = staticCompositionLocalOf { ProfileState() }
