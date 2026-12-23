package com.SysArchX.ajustes.ui.screens

import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.text.format.Formatter
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.SysArchX.ajustes.R
import com.SysArchX.ajustes.data.system.DeviceSnapshot
import com.SysArchX.ajustes.data.system.LocalProfile
import com.SysArchX.ajustes.data.system.SystemActions
import com.SysArchX.ajustes.data.system.SystemState
import com.SysArchX.ajustes.ui.components.IosDivider
import com.SysArchX.ajustes.ui.components.IosFootnote
import com.SysArchX.ajustes.ui.components.IosGlassTopBar
import com.SysArchX.ajustes.ui.components.IosGroupedCard
import com.SysArchX.ajustes.ui.components.IosNavRow
import com.SysArchX.ajustes.ui.components.IosProgressBar
import com.SysArchX.ajustes.ui.components.IosRow
import com.SysArchX.ajustes.ui.components.IosSectionHeader
import com.SysArchX.ajustes.ui.components.IosSwitch
import com.SysArchX.ajustes.ui.components.IosText
import com.SysArchX.ajustes.ui.components.IosTextField
import com.SysArchX.ajustes.ui.components.IosValueRow
import com.SysArchX.ajustes.ui.components.RowIconId
import com.SysArchX.ajustes.ui.components.glassSource
import com.SysArchX.ajustes.ui.theme.IosBlue
import com.SysArchX.ajustes.ui.theme.IosGreen
import com.SysArchX.ajustes.ui.theme.IosOrange
import com.SysArchX.ajustes.ui.theme.LocalAjustesPalette
import com.SysArchX.ajustes.ui.theme.LocalIosTypography
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.rememberHazeState

/** Base das sub-telas nativas: lista rolável sob barra de vidro com "< Ajustes". */
@Composable
fun DetailScaffold(
    title: String,
    onBack: () -> Unit,
    content: LazyListScope.() -> Unit,
) {
    val hazeState = rememberHazeState()
    val layerBackdrop = rememberLayerBackdrop()
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val listState = rememberLazyListState()
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .glassSource(hazeState, layerBackdrop),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = topInset + 64.dp,
                bottom = bottomInset + 36.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(28.dp),
            content = content,
        )
        IosGlassTopBar(
            title = title,
            hazeState = hazeState,
            layerBackdrop = layerBackdrop,
            onBack = onBack,
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }
}

/** Cartão com cabeçalho de seção opcional. */
@Composable
fun DetailSection(
    header: String? = null,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Column {
        if (header != null) IosSectionHeader(header)
        IosGroupedCard(content = content)
    }
}

@Composable
fun formatBytes(context: Context, bytes: Long): String =
    Formatter.formatShortFileSize(context, bytes)

@Composable
fun rememberLocalFlag(key: String, default: Boolean): Pair<Boolean, (Boolean) -> Unit> {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("ajustes_prefs", Context.MODE_PRIVATE) }
    var value by remember(key) { mutableStateOf(prefs.getBoolean(key, default)) }
    val setter: (Boolean) -> Unit = { newValue ->
        value = newValue
        prefs.edit().putBoolean(key, newValue).apply()
    }
    return value to setter
}

/* =========================================================================
 *  GERAL
 * ========================================================================= */

@Composable
fun GeneralScreen(
    state: SystemState,
    onBack: () -> Unit,
    onOpen: (Route) -> Unit,
) {
    val context = LocalContext.current
    val snapshot = state.snapshot
    val repository = state.repository
    val percent = (snapshot.storageUsedPercent * 100f).toInt()
    DetailScaffold(title = "Geral", onBack = onBack) {
        item {
            DetailSection(header = "Dispositivo") {
                IosRow(title = "Sobre", iconId = RowIconId.Info, onClick = { onOpen(Route.About) })
                IosDivider()
                IosRow(
                    title = "Atualização de Software",
                    iconId = RowIconId.SoftwareUpdate,
                    onClick = { onOpen(Route.SoftwareUpdate) },
                )
                IosDivider()
                IosRow(
                    title = "Armazenamento",
                    iconId = RowIconId.Storage,
                    status = "$percent%",
                    onClick = { onOpen(Route.Storage) },
                )
            }
        }
        item {
            DetailSection(header = "Sistema") {
                IosRow(
                    title = "Data e Hora",
                    iconId = RowIconId.Clock,
                    onClick = { repository.openSettings(SystemActions.DATE_SETTINGS) },
                )
                IosDivider()
                IosRow(
                    title = "Idioma e Região",
                    iconId = RowIconId.Globe,
                    onClick = { repository.openSettings(SystemActions.LOCALE_SETTINGS) },
                )
                IosDivider()
                IosRow(
                    title = "Teclado",
                    iconId = RowIconId.Keyboard,
                    onClick = { repository.openSettings(SystemActions.INPUT_METHOD_SETTINGS) },
                )
                IosDivider()
                IosRow(
                    title = "Backup",
                    iconId = RowIconId.Backup,
                    onClick = { onOpen(Route.Backup) },
                )
            }
        }
        item {
            IosFootnote(
                "Armazenamento usado e total calculados agora com StatFs: " +
                    "${formatBytes(context, snapshot.storageUsedBytes)} de " +
                    "${formatBytes(context, snapshot.storageTotalBytes)}."
            )
        }
    }
}

/* =========================================================================
 * SOBRE
 * ========================================================================= */

@Composable
fun AboutScreen(
    state: SystemState,
    onBack: () -> Unit,
    onOpen: (Route) -> Unit,
) {
    val context = LocalContext.current
    val snapshot = state.snapshot
    DetailScaffold(title = "Sobre", onBack = onBack) {
        item {
            DetailSection(header = "Dispositivo") {
                IosValueRow(label = "Nome", value = snapshot.deviceName)
                IosDivider(16.dp)
                IosValueRow(label = "Fabricante", value = snapshot.manufacturer)
                IosDivider(16.dp)
                IosValueRow(label = "Modelo", value = snapshot.model)
            }
        }
        item {
            DetailSection(header = "Software") {
                IosValueRow(label = "Versão do Android", value = snapshot.androidVersion)
                IosDivider(16.dp)
                IosValueRow(label = "Nível da API", value = snapshot.sdkInt.toString())
                IosDivider(16.dp)
                IosValueRow(label = "Versão One UI", value = snapshot.oneUiVersion ?: "Não disponível")
                IosDivider(16.dp)
                IosValueRow(label = "Número da compilação", value = snapshot.buildNumber)
                IosDivider(16.dp)
                IosValueRow(
                    label = "Patch de segurança",
                    value = if (Build.VERSION.SECURITY_PATCH.isNullOrBlank()) "—" else Build.VERSION.SECURITY_PATCH,
                )
            }
        }
        item {
            DetailSection(header = "Rede e armazenamento") {
                IosValueRow(
                    label = "Operadora",
                    value = snapshot.cellularOperator ?: "—",
                )
                IosDivider(16.dp)
                IosValueRow(label = "Wi-Fi", value = snapshot.wifiStatus)
                IosDivider(16.dp)
                IosValueRow(label = "Endereço IP", value = snapshot.ipv4Address ?: "—")
                IosDivider(16.dp)
                IosValueRow(
                    label = "Armazenamento",
                    value = "${formatBytes(context, snapshot.storageUsedBytes)} / ${formatBytes(context, snapshot.storageTotalBytes)}",
                    showChevron = true,
                    onClick = { onOpen(Route.Storage) },
                )
                IosDivider(16.dp)
                IosValueRow(label = "Memória", value = formatBytes(context, snapshot.ramTotalBytes))
            }
        }
        item {
            DetailSection(header = "Bateria") {
                IosValueRow(
                    label = "Nível da bateria",
                    value = "${snapshot.batteryPercent}%",
                    showChevron = true,
                    onClick = { onOpen(Route.Battery) },
                )
                IosDivider(16.dp)
                IosValueRow(label = "Estado", value = snapshot.batteryStatus)
            }
        }
    }
}

/* =========================================================================
 * ARMAZENAMENTO
 * ========================================================================= */

@Composable
fun StorageScreen(
    state: SystemState,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val palette = LocalAjustesPalette.current
    val type = LocalIosTypography.current
    val snapshot = state.snapshot
    val usedPercent = (snapshot.storageUsedPercent * 100f).toInt()
    DetailScaffold(title = "Armazenamento", onBack = onBack) {
        item {
            IosGroupedCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                ) {
                    IosText(
                        text = "$usedPercent%",
                        style = type.largeTitle,
                        color = palette.label,
                    )
                    Spacer(Modifier.height(2.dp))
                    IosText(
                        text = "do armazenamento usado",
                        style = type.subheadline,
                        color = palette.secondaryLabel,
                    )
                    Spacer(Modifier.height(14.dp))
                    IosProgressBar(
                        fraction = snapshot.storageUsedPercent,
                        color = IosBlue,
                        height = 10.dp,
                        corner = 5.dp,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IosText(
                            text = "Usado ${formatBytes(context, snapshot.storageUsedBytes)} · " +
                                "Livre ${formatBytes(context, snapshot.storageFreeBytes)}",
                            style = type.footnote,
                            color = palette.secondaryLabel,
                        )
                    }
                }
                IosDivider(16.dp)
                IosValueRow(label = "Usado", value = formatBytes(context, snapshot.storageUsedBytes))
                IosDivider(16.dp)
                IosValueRow(label = "Disponível", value = formatBytes(context, snapshot.storageFreeBytes))
                IosDivider(16.dp)
                IosValueRow(label = "Total", value = formatBytes(context, snapshot.storageTotalBytes))
            }
        }
        item {
            IosFootnote(
                "Os valores vêm de StatFs no diretório de dados do aparelho e são atualizados a cada abertura."
            )
        }
    }
}

/* =========================================================================
 * ATUALIZAÇÃO DE SOFTWARE
 * ========================================================================= */

@Composable
fun SoftwareUpdateScreen(
    state: SystemState,
    onBack: () -> Unit,
) {
    val palette = LocalAjustesPalette.current
    val type = LocalIosTypography.current
    val snapshot = state.snapshot
    val repository = state.repository
    DetailScaffold(title = "Atualização de Software", onBack = onBack) {
        item {
            IosGroupedCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_software_update),
                        contentDescription = null,
                        colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(palette.label),
                        modifier = Modifier.size(46.dp),
                    )
                    Spacer(Modifier.height(12.dp))
                    IosText(
                        text = "Seu software está atualizado",
                        style = type.title3,
                        color = palette.label,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(4.dp))
                    IosText(
                        text = "Android ${snapshot.androidVersion}" +
                            (snapshot.oneUiVersion?.let { " · One UI $it" } ?: ""),
                        style = type.subheadline,
                        color = palette.secondaryLabel,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        item {
            DetailSection(header = "Detalhes") {
                IosValueRow(label = "Versão do Android", value = snapshot.androidVersion)
                IosDivider(16.dp)
                IosValueRow(label = "Versão One UI", value = snapshot.oneUiVersion ?: "Não disponível")
                IosDivider(16.dp)
                IosValueRow(label = "Número da compilação", value = snapshot.buildNumber)
                IosDivider(16.dp)
                IosValueRow(
                    label = "Patch de segurança",
                    value = if (Build.VERSION.SECURITY_PATCH.isNullOrBlank()) "—" else Build.VERSION.SECURITY_PATCH,
                )
            }
        }
        item {
            DetailSection(header = "Atualização") {
                IosNavRow(
                    title = "Verificar Atualização",
                    showChevron = true,
                    onClick = { repository.openSettings(SystemActions.DEVICE_INFO_SETTINGS) },
                )
            }
        }
        item {
            IosFootnote("A verificação do sistema abre as informações do dispositivo do Android.")
        }
    }
}

/* =========================================================================
 * BATERIA
 * ========================================================================= */

@Composable
fun BatteryScreen(
    state: SystemState,
    onBack: () -> Unit,
) {
    val palette = LocalAjustesPalette.current
    val type = LocalIosTypography.current
    val snapshot = state.snapshot
    val repository = state.repository
    DetailScaffold(title = "Bateria", onBack = onBack) {
        item {
            IosGroupedCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IosText(
                            text = "${snapshot.batteryPercent}%",
                            style = type.largeTitle,
                            color = palette.label,
                            modifier = Modifier.weight(1f),
                        )
                        IosText(
                            text = snapshot.batteryStatus,
                            style = type.subheadline,
                            color = if (snapshot.batteryCharging) IosGreen else palette.secondaryLabel,
                            maxLines = 1,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    IosProgressBar(
                        fraction = snapshot.batteryPercent / 100f,
                        color = if (snapshot.batteryCharging) IosGreen else IosOrange,
                        height = 10.dp,
                        corner = 5.dp,
                    )
                }
                IosDivider(16.dp)
                IosValueRow(label = "Estado", value = snapshot.batteryStatus)
                IosDivider(16.dp)
                IosValueRow(label = "Saúde da bateria", value = snapshot.batteryHealth)
                IosDivider(16.dp)
                IosValueRow(
                    label = "Temperatura",
                    value = snapshot.batteryTemperatureC?.let { "${"%.1f".format(it)} °C" } ?: "—",
                )
                IosDivider(16.dp)
                IosValueRow(
                    label = "Tensão",
                    value = snapshot.batteryVoltageMv?.let { "${"%.2f".format(it / 1000f)} V" } ?: "—",
                )
                IosDivider(16.dp)
                IosValueRow(label = "Tecnologia", value = snapshot.batteryTechnology ?: "—")
            }
        }
        item {
            DetailSection(header = "Economia") {
                IosNavRow(
                    title = "Economia de Bateria",
                    onClick = { repository.openSettings(SystemActions.BATTERY_SAVER_SETTINGS) },
                )
            }
        }
        item {
            IosFootnote(
                "Porcentagem, saúde, temperatura e tensão vêm do BatteryManager e do broadcast de bateria do Android."
            )
        }
    }
}

/* =========================================================================
 * CONTA (perfil editável pela pessoa)
 * ========================================================================= */

@Composable
fun AccountScreen(
    state: SystemState,
    onBack: () -> Unit,
    onOpen: (Route) -> Unit,
) {
    val context = LocalContext.current
    val palette = LocalAjustesPalette.current
    val type = LocalIosTypography.current
    val profile = LocalProfile.current
    val snapshot = state.snapshot
    DetailScaffold(title = "Conta Apple", onBack = onBack) {
        item {
            IosGroupedCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(
                        painter = painterResource(R.drawable.avatar_profile),
                        contentDescription = "Foto do perfil",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(78.dp)
                            .clip(CircleShape),
                    )
                    Spacer(Modifier.height(14.dp))
                    IosText("Nome", type.footnote, palette.secondaryLabel, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    IosTextField(
                        value = profile.name,
                        onValueChange = profile.setName,
                        placeholder = "Digite seu nome",
                    )
                    Spacer(Modifier.height(12.dp))
                    IosText("E-mail", type.footnote, palette.secondaryLabel, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    IosTextField(
                        value = profile.email,
                        onValueChange = profile.setEmail,
                        placeholder = "voce@exemplo.com",
                    )
                }
            }
        }
        item {
            DetailSection(header = "Conta") {
                IosRow(
                    title = "iCloud",
                    iconId = RowIconId.ICloud,
                    status = "Armazenamento",
                    onClick = { onOpen(Route.ICloud) },
                )
                IosDivider()
                IosRow(
                    title = "Backup",
                    iconId = RowIconId.Backup,
                    onClick = { onOpen(Route.Backup) },
                )
                IosDivider()
                IosRow(
                    title = "Privacidade e Segurança",
                    iconId = RowIconId.Privacy,
                    onClick = { state.repository.openSettings(SystemActions.PRIVACY_SETTINGS) },
                )
            }
        }
        item {
            IosFootnote(
                "O nome e o e-mail são definidos por você e ficam salvos só neste aparelho. " +
                    "O cartão no topo do Ajustes usa esse nome. Dispositivo: ${snapshot.deviceName}."
            )
        }
    }
}

/* =========================================================================
 * iCLOUD / BACKUP
 * ========================================================================= */

@Composable
fun ICloudScreen(
    state: SystemState,
    onBack: () -> Unit,
    onOpen: (Route) -> Unit,
) {
    val context = LocalContext.current
    val profile = LocalProfile.current
    val snapshot = state.snapshot
    val repository = state.repository
    DetailScaffold(title = "iCloud", onBack = onBack) {
        item {
            DetailSection(header = "Conta") {
                IosValueRow(label = "Nome", value = profile.name.ifBlank { "Minha Conta" })
                IosDivider(16.dp)
                IosValueRow(label = "E-mail", value = profile.email.ifBlank { "—" })
            }
        }
        item {
            DetailSection(header = "Armazenamento e backup") {
                IosValueRow(
                    label = "Armazenamento",
                    value = "${formatBytes(context, snapshot.storageUsedBytes)} / ${formatBytes(context, snapshot.storageTotalBytes)}",
                    showChevron = true,
                    onClick = { onOpen(Route.Storage) },
                )
                IosDivider(16.dp)
                IosValueRow(
                    label = "Backup",
                    value = "Configurar",
                    showChevron = true,
                    onClick = { onOpen(Route.Backup) },
                )
                IosDivider(16.dp)
                IosValueRow(
                    label = "Chaves e Senhas",
                    value = "Segurança",
                    showChevron = true,
                    onClick = { repository.openSettings(SystemActions.SECURITY_SETTINGS) },
                )
            }
        }
        item {
            IosFootnote("Os dados de conta ficam neste aparelho. O armazenamento exibido é o do dispositivo.")
        }
    }
}

@Composable
fun BackupScreen(
    state: SystemState,
    onBack: () -> Unit,
) {
    val repository = state.repository
    val (autoBackup, set_autoBackup) = rememberLocalFlag("backup_auto", true)
    DetailScaffold(title = "Backup", onBack = onBack) {
        item {
            DetailSection(header = "Backup do dispositivo") {
                IosNavRow(
                    title = "Backup automático",
                    showChevron = false,
                    trailing = {
                        IosSwitch(
                            checked = autoBackup,
                            onCheckedChange = { set_autoBackup(it) },
                        )
                    },
                )
                IosDivider(16.dp)
                IosValueRow(label = "Último backup", value = "Não disponível")
            }
        }
        item {
            DetailSection {
                IosNavRow(
                    title = "Abrir backup do Android",
                    onClick = { repository.openSettings(SystemActions.PRIVACY_SETTINGS) },
                )
            }
        }
        item {
            IosFootnote(
                "No Android, a cópia de segurança é feita pelo sistema e pela conta Google. " +
                    "Este app não altera o backup do sistema."
            )
        }
    }
}

/* =========================================================================
 * CENTRAL DE CONTROLE / SIRI / TELA DE INÍCIO / GAME CENTER
 * ========================================================================= */

@Composable
fun ControlCenterScreen(onBack: () -> Unit) {
    val (inApps, set_inApps) = rememberLocalFlag("control_center_in_apps", true)
    val (haptics, set_haptics) = rememberLocalFlag("control_center_haptics", true)
    DetailScaffold(title = "Central de Controle", onBack = onBack) {
        item {
            DetailSection(header = "Acesso") {
                IosNavRow(
                    title = "Acesso dentro de apps",
                    showChevron = false,
                    trailing = {
                        IosSwitch(checked = inApps, onCheckedChange = { set_inApps(it) })
                    },
                )
                IosDivider(16.dp)
                IosNavRow(
                    title = "Resposta tátil",
                    showChevron = false,
                    trailing = {
                        IosSwitch(checked = haptics, onCheckedChange = { set_haptics(it) })
                    },
                )
            }
        }
        item {
            IosFootnote(
                "Os controles do sistema ficam no painel de configurações rápidas do Android."
            )
        }
    }
}

@Composable
fun SiriScreen(onBack: () -> Unit) {
    val (askSiri, set_askSiri) = rememberLocalFlag("siri_enabled", true)
    val (raiseToTalk, set_raiseToTalk) = rememberLocalFlag("siri_raise", false)
    DetailScaffold(title = "Siri", onBack = onBack) {
        item {
            DetailSection(header = "Pedidos") {
                IosNavRow(
                    title = "Perguntar à Siri",
                    showChevron = false,
                    trailing = {
                        IosSwitch(checked = askSiri, onCheckedChange = { set_askSiri(it) })
                    },
                )
                IosDivider(16.dp)
                IosNavRow(
                    title = "Ativar ao aproximar",
                    showChevron = false,
                    trailing = {
                        IosSwitch(checked = raiseToTalk, onCheckedChange = { set_raiseToTalk(it) })
                    },
                )
            }
        }
        item {
            DetailSection(header = "Voz") {
                IosValueRow(label = "Idioma", value = "Português (Brasil)")
                IosDivider(16.dp)
                IosValueRow(label = "Voz da Siri", value = "Voz 5")
            }
        }
        item {
            IosFootnote("O assistente de voz do Android é configurado no app Google Assistente.")
        }
    }
}

@Composable
fun HomeScreenSettingsScreen(onBack: () -> Unit) {
    val (showLibrary, set_showLibrary) = rememberLocalFlag("home_show_library", true)
    val (libraryNotifications, set_libraryNotifications) = rememberLocalFlag("home_library_notifications", false)
    DetailScaffold(title = "Tela de Início", onBack = onBack) {
        item {
            DetailSection(header = "Biblioteca de Apps") {
                IosNavRow(
                    title = "Mostrar apps na Biblioteca",
                    showChevron = false,
                    trailing = {
                        IosSwitch(checked = showLibrary, onCheckedChange = { set_showLibrary(it) })
                    },
                )
                IosDivider(16.dp)
                IosNavRow(
                    title = "Notificações da Biblioteca",
                    showChevron = false,
                    trailing = {
                        IosSwitch(
                            checked = libraryNotifications,
                            onCheckedChange = { set_libraryNotifications(it) },
                        )
                    },
                )
            }
        }
        item {
            DetailSection(header = "Novos apps") {
                IosValueRow(label = "Adicionar a", value = "Tela de Início")
            }
        }
        item {
            IosFootnote("No Android, a gaveta de apps e a tela inicial são controladas pelo launcher.")
        }
    }
}

@Composable
fun GameCenterScreen(
    state: SystemState,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val profile = LocalProfile.current
    val (gameCenterEnabled, set_gameCenterEnabled) = rememberLocalFlag("game_center_enabled", false)
    val snapshot = state.snapshot
    DetailScaffold(title = "Game Center", onBack = onBack) {
        item {
            DetailSection(header = "Perfil") {
                IosNavRow(
                    title = "Game Center",
                    showChevron = false,
                    trailing = {
                        IosSwitch(
                            checked = gameCenterEnabled,
                            onCheckedChange = { set_gameCenterEnabled(it) },
                        )
                    },
                )
                IosDivider(16.dp)
                IosValueRow(label = "Apelido", value = profile.name.ifBlank { "Minha Conta" })
                IosDivider(16.dp)
                IosValueRow(label = "Amigos", value = "Nenhum convite")
            }
        }
        item {
            IosFootnote(
                "Não há Game Center no Android. O aparelho é ${snapshot.deviceName} " +
                    "(Android ${snapshot.androidVersion})."
            )
        }
    }
}

/* =========================================================================
 * FOCO (Não Perturbe real)
 * ========================================================================= */

@Composable
fun FocusScreen(
    state: SystemState,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val repository = state.repository
    val notificationManager = remember {
        context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
    }
    var filter by remember {
        mutableStateOf(notificationManager?.currentInterruptionFilter ?: NotificationManager.INTERRUPTION_FILTER_ALL)
    }
    LaunchedEffect(Unit) {
        filter = notificationManager?.currentInterruptionFilter ?: NotificationManager.INTERRUPTION_FILTER_ALL
    }
    val active = filter == NotificationManager.INTERRUPTION_FILTER_NONE ||
        filter == NotificationManager.INTERRUPTION_FILTER_PRIORITY
    val toggle: (Boolean) -> Unit = { turnOn ->
        val target = if (turnOn) {
            NotificationManager.INTERRUPTION_FILTER_PRIORITY
        } else {
            NotificationManager.INTERRUPTION_FILTER_ALL
        }
        try {
            if (notificationManager?.isNotificationPolicyAccessGranted == true) {
                notificationManager.setInterruptionFilter(target)
                filter = target
            } else {
                repository.openSettings(SystemActions.ZEN_ACCESS_SETTINGS, SystemActions.ZEN_PRIORITY_SETTINGS)
            }
        } catch (_: Throwable) {
            repository.openSettings(SystemActions.ZEN_ACCESS_SETTINGS, SystemActions.ZEN_PRIORITY_SETTINGS)
        }
    }
    DetailScaffold(title = "Foco", onBack = onBack) {
        item {
            DetailSection(header = "Não Perturbe") {
                IosNavRow(
                    title = "Não Perturbe",
                    showChevron = false,
                    trailing = {
                        IosSwitch(checked = active, onCheckedChange = { toggle(it) })
                    },
                )
                IosDivider(16.dp)
                IosNavRow(
                    title = "Abrir configurações de Não Perturbe",
                    onClick = {
                        repository.openSettings(SystemActions.ZEN_PRIORITY_SETTINGS, SystemActions.ZEN_ACCESS_SETTINGS)
                    },
                )
            }
        }
        item {
            IosFootnote(
                "O switch lê o filtro de interrupções real do Android. Para alterar sem abrir o sistema, " +
                    "conceda Acesso ao Não Perturbe."
            )
        }
    }
}

/* =========================================================================
 * CARTEIRA (NFC real)
 * ========================================================================= */

@Composable
fun WalletScreen(
    state: SystemState,
    onBack: () -> Unit,
) {
    val snapshot = state.snapshot
    val repository = state.repository
    val nfcAvailable = snapshot.nfcEnabled != null
    DetailScaffold(title = "Carteira e Apple Pay", onBack = onBack) {
        item {
            DetailSection(header = "NFC") {
                IosNavRow(
                    title = "NFC",
                    status = when (snapshot.nfcEnabled) {
                        true -> "Ativado"
                        false -> "Desativado"
                        null -> "Indisponível"
                    },
                    showChevron = nfcAvailable,
                    onClick = if (nfcAvailable) {
                        { repository.openSettings(SystemActions.NFC_SETTINGS) }
                    } else null,
                )
                IosDivider(16.dp)
                IosValueRow(
                    label = "Pagamentos por aproximação",
                    value = if (snapshot.nfcEnabled == true) "Disponível no sistema" else "Desativado",
                )
            }
        }
        item {
            DetailSection(header = "Cartões") {
                IosValueRow(label = "Cartões", value = "Nenhum")
                IosDivider(16.dp)
                IosValueRow(label = "Passagens", value = "Nenhuma")
                IosDivider(16.dp)
                IosNavRow(
                    title = "Abrir configurações de NFC",
                    enabled = nfcAvailable,
                    onClick = if (nfcAvailable) {
                        { repository.openSettings(SystemActions.NFC_SETTINGS) }
                    } else null,
                )
            }
        }
        item {
            IosFootnote("Apple Pay não existe no Android. Este app mostra o estado real do NFC do aparelho.")
        }
    }
}
