package com.SysArchX.ajustes.ui.screens

import com.SysArchX.ajustes.data.system.DeviceSnapshot
import com.SysArchX.ajustes.data.system.SystemActions
import com.SysArchX.ajustes.ui.components.RowIconId
import java.text.Normalizer
import java.util.Locale

/** Rotas nativas do app. */
sealed interface Route {
    data object Home : Route
    data object Account : Route
    data object General : Route
    data object About : Route
    data object Storage : Route
    data object SoftwareUpdate : Route
    data object Backup : Route
    data object Battery : Route
    data object Display : Route
    data object Appearance : Route
    data object Sound : Route
    data object ControlCenter : Route
    data object Siri : Route
    data object HomeScreenSettings : Route
    data object Focus : Route
    data object Wallet : Route
    data object GameCenter : Route
    data object ICloud : Route
}

/** Ação de uma linha do Ajustes. */
sealed interface RowAction {
    data class IntentAction(val action: String, val fallback: String? = null) : RowAction
    data class OpenRoute(val route: Route) : RowAction
    data object AirplaneToggle : RowAction
    data object FocusSearch : RowAction
    data object None : RowAction
}

data class SettingsRow(
    val id: String,
    val title: String,
    val icon: RowIconId,
    val action: RowAction,
    val status: (DeviceSnapshot) -> String? = { null },
    val enabled: Boolean = true,
    val terms: List<String> = emptyList(),
)

data class SettingsGroup(val id: Int, val rows: List<SettingsRow>)

data class ExtraEntry(
    val id: String,
    val title: String,
    val icon: RowIconId,
    val action: RowAction,
    val terms: List<String> = emptyList(),
)

/**
 * Catálogo completo do Ajustes, na ordem exata dos prints.
 * Os 7 grupos correspondem aos cartões da tela inicial.
 */
object SettingsCatalog {

    private val extrasGroupId = 1

    val groups: List<SettingsGroup> = listOf(
        // Grupo 1
        SettingsGroup(
            id = 0,
            rows = listOf(
                SettingsRow(
                    id = "airplane",
                    title = "Modo Avião",
                    icon = RowIconId.Airplane,
                    action = RowAction.AirplaneToggle,
                    terms = listOf("avião", "voo", "offline"),
                ),
                SettingsRow(
                    id = "wifi",
                    title = "Wi-Fi",
                    icon = RowIconId.Wifi,
                    action = RowAction.IntentAction(SystemActions.WIFI_SETTINGS),
                    status = { it.wifiStatus },
                    terms = listOf("internet", "rede", "wlan", "ssid"),
                ),
                SettingsRow(
                    id = "bluetooth",
                    title = "Bluetooth",
                    icon = RowIconId.Bluetooth,
                    action = RowAction.IntentAction(SystemActions.BLUETOOTH_SETTINGS),
                    status = { it.bluetoothStatus },
                    terms = listOf("bt", "pareado"),
                ),
                SettingsRow(
                    id = "cellular",
                    title = "Celular",
                    icon = RowIconId.Cellular,
                    action = RowAction.IntentAction(SystemActions.DATA_USAGE_SETTINGS),
                    terms = listOf("dados móveis", "rede móvel", "chip", "operadora"),
                ),
                SettingsRow(
                    id = "hotspot",
                    title = "Acesso Pessoal",
                    icon = RowIconId.Hotspot,
                    action = RowAction.None,
                    status = { it.hotspotStatus },
                    enabled = false,
                    terms = listOf("hotspot", "roteador", "tethering"),
                ),
                SettingsRow(
                    id = "battery",
                    title = "Bateria",
                    icon = RowIconId.Battery,
                    action = RowAction.OpenRoute(Route.Battery),
                    terms = listOf("carga", "energia", "economia", "porcentagem"),
                ),
                SettingsRow(
                    id = "vpn",
                    title = "VPN",
                    icon = RowIconId.Vpn,
                    action = RowAction.IntentAction(SystemActions.VPN_SETTINGS),
                    status = { it.vpnStatus },
                    terms = listOf("rede privada", "proxy"),
                ),
            ),
        ),
        // Grupo 2
        SettingsGroup(
            id = 1,
            rows = listOf(
                SettingsRow(
                    id = "general",
                    title = "Geral",
                    icon = RowIconId.Gear,
                    action = RowAction.OpenRoute(Route.General),
                    terms = listOf("sobre", "armazenamento", "atualização", "data", "hora", "idioma", "teclado", "backup"),
                ),
                SettingsRow(
                    id = "accessibility",
                    title = "Acessibilidade",
                    icon = RowIconId.Accessibility,
                    action = RowAction.IntentAction(SystemActions.ACCESSIBILITY_SETTINGS),
                ),
                SettingsRow(
                    id = "appearance",
                    title = "Aparência",
                    icon = RowIconId.Appearance,
                    action = RowAction.OpenRoute(Route.Appearance),
                    terms = listOf("tema", "claro", "escuro", "modo escuro"),
                ),
                SettingsRow(
                    id = "search",
                    title = "Buscar",
                    icon = RowIconId.Search,
                    action = RowAction.FocusSearch,
                ),
                SettingsRow(
                    id = "camera",
                    title = "Câmera",
                    icon = RowIconId.Camera,
                    action = RowAction.IntentAction(SystemActions.PRIVACY_SETTINGS),
                    terms = listOf("permissão", "fotos"),
                ),
                SettingsRow(
                    id = "control-center",
                    title = "Central de Controle",
                    icon = RowIconId.ControlCenter,
                    action = RowAction.OpenRoute(Route.ControlCenter),
                ),
                SettingsRow(
                    id = "standby",
                    title = "Em Espera",
                    icon = RowIconId.Standby,
                    action = RowAction.IntentAction(SystemActions.SCREENSAVER_SETTINGS),
                ),
                SettingsRow(
                    id = "wallpaper",
                    title = "Imagem de Fundo",
                    icon = RowIconId.Wallpaper,
                    action = RowAction.IntentAction(SystemActions.WALLPAPER),
                    terms = listOf("papel de parede", "fundo"),
                ),
                SettingsRow(
                    id = "siri",
                    title = "Siri",
                    icon = RowIconId.Siri,
                    action = RowAction.OpenRoute(Route.Siri),
                    terms = listOf("assistente", "voz"),
                ),
                SettingsRow(
                    id = "home-screen",
                    title = "Tela de Início e Biblioteca de Apps",
                    icon = RowIconId.HomeScreen,
                    action = RowAction.OpenRoute(Route.HomeScreenSettings),
                    terms = listOf("tela inicial", "biblioteca", "gaveta de apps"),
                ),
                SettingsRow(
                    id = "display",
                    title = "Tela e Brilho",
                    icon = RowIconId.Display,
                    action = RowAction.OpenRoute(Route.Display),
                    terms = listOf("brilho", "tela", "modo escuro", "aparência", "bloqueio"),
                ),
            ),
        ),
        // Grupo 3
        SettingsGroup(
            id = 2,
            rows = listOf(
                SettingsRow(
                    id = "notifications",
                    title = "Notificações",
                    icon = RowIconId.Notifications,
                    action = RowAction.IntentAction(SystemActions.NOTIFICATION_SETTINGS),
                ),
                SettingsRow(
                    id = "sound",
                    title = "Resposta Tátil e Som",
                    icon = RowIconId.Sound,
                    action = RowAction.OpenRoute(Route.Sound),
                    terms = listOf("som", "volume", "toque", "silencioso", "vibração", "tátil"),
                ),
                SettingsRow(
                    id = "focus",
                    title = "Foco",
                    icon = RowIconId.Focus,
                    action = RowAction.OpenRoute(Route.Focus),
                    terms = listOf("não perturbe", "dnd", "silenciar"),
                ),
                SettingsRow(
                    id = "screen-time",
                    title = "Tempo de Uso",
                    icon = RowIconId.ScreenTime,
                    action = RowAction.IntentAction(SystemActions.USAGE_ACCESS_SETTINGS),
                    terms = listOf("uso de apps", "bem-estar digital"),
                ),
            ),
        ),
        // Grupo 4
        SettingsGroup(
            id = 3,
            rows = listOf(
                SettingsRow(
                    id = "face-id",
                    title = "Face ID e Código",
                    icon = RowIconId.FaceId,
                    action = RowAction.IntentAction(SystemActions.SECURITY_SETTINGS),
                    terms = listOf("segurança", "bloqueio", "senha", "biometria"),
                ),
                SettingsRow(
                    id = "sos",
                    title = "SOS de Emergência",
                    icon = RowIconId.Sos,
                    action = RowAction.IntentAction(SystemActions.EMERGENCY_SETTINGS, SystemActions.SECURITY_SETTINGS),
                    terms = listOf("emergência", "socorro"),
                ),
                SettingsRow(
                    id = "privacy",
                    title = "Privacidade e Segurança",
                    icon = RowIconId.Privacy,
                    action = RowAction.IntentAction(SystemActions.PRIVACY_SETTINGS),
                    terms = listOf("permissão", "localização", "rastreamento"),
                ),
            ),
        ),
        // Grupo 5
        SettingsGroup(
            id = 4,
            rows = listOf(
                SettingsRow(
                    id = "wallet",
                    title = "Carteira e Apple Pay",
                    icon = RowIconId.Wallet,
                    action = RowAction.OpenRoute(Route.Wallet),
                    terms = listOf("nfc", "pagamento", "cartões", "carteira"),
                ),
                SettingsRow(
                    id = "game-center",
                    title = "Game Center",
                    icon = RowIconId.GameCenter,
                    action = RowAction.OpenRoute(Route.GameCenter),
                    terms = listOf("jogos", "games"),
                ),
                SettingsRow(
                    id = "icloud",
                    title = "iCloud",
                    icon = RowIconId.ICloud,
                    action = RowAction.OpenRoute(Route.ICloud),
                    terms = listOf("nuvem", "conta", "backup"),
                ),
            ),
        ),
        // Grupo 6
        SettingsGroup(
            id = 5,
            rows = listOf(
                SettingsRow(
                    id = "apps",
                    title = "Apps",
                    icon = RowIconId.Apps,
                    action = RowAction.IntentAction(SystemActions.APPLICATION_SETTINGS),
                    terms = listOf("aplicativos", "gerenciar apps"),
                ),
            ),
        ),
        // Grupo 7
        SettingsGroup(
            id = 6,
            rows = listOf(
                SettingsRow(
                    id = "developer",
                    title = "Desenvolvedor",
                    icon = RowIconId.Developer,
                    action = RowAction.IntentAction(SystemActions.DEVELOPMENT_SETTINGS),
                    terms = listOf("opções do desenvolvedor", "depuração", "usb"),
                ),
            ),
        ),
    )

    /** Sub-menus que também aparecem na busca. */
    val extraEntries: List<ExtraEntry> = listOf(
        ExtraEntry("about", "Sobre", RowIconId.Info, RowAction.OpenRoute(Route.About), listOf("sobre", "dispositivo", "versão do android", "nome do aparelho", "modelo", "compilação", "patch de segurança", "ram", "memória")),
        ExtraEntry("software-update", "Atualização de Software", RowIconId.SoftwareUpdate, RowAction.OpenRoute(Route.SoftwareUpdate), listOf("atualizar", "versão", "sistema")),
        ExtraEntry("storage", "Armazenamento", RowIconId.Storage, RowAction.OpenRoute(Route.Storage), listOf("espaço", "memória", "disco", "usado", "total")),
        ExtraEntry("backup", "Backup", RowIconId.Backup, RowAction.OpenRoute(Route.Backup), listOf("cópia de segurança", "nuvem")),
        ExtraEntry("date", "Data e Hora", RowIconId.Clock, RowAction.IntentAction(SystemActions.DATE_SETTINGS)),
        ExtraEntry("language", "Idioma e Região", RowIconId.Globe, RowAction.IntentAction(SystemActions.LOCALE_SETTINGS), listOf("idioma", "região", "português")),
        ExtraEntry("keyboard", "Teclado", RowIconId.Keyboard, RowAction.IntentAction(SystemActions.INPUT_METHOD_SETTINGS), listOf("teclado", "digitação")),
    )

    private fun normalize(input: String): String {
        val decomposed = Normalizer.normalize(input, Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{Mn}+"), "").lowercase(Locale.getDefault()).trim()
    }

    private fun matches(title: String, terms: List<String>, query: String): Boolean {
        val haystack = normalize(buildString {
            append(title)
            if (terms.isNotEmpty()) {
                append(' ')
                append(terms.joinToString(" "))
            }
        })
        return haystack.contains(query)
    }

    /** Filtra linhas e sub-menus em tempo real. Consulta vazia devolve o catálogo completo. */
    fun search(rawQuery: String): List<SettingsGroup> {
        val query = normalize(rawQuery)
        if (query.isEmpty()) return groups
        val result = mutableListOf<SettingsGroup>()
        for (group in groups) {
            val matched = mutableListOf<SettingsRow>()
            matched += group.rows.filter { matches(it.title, it.terms, query) }
            if (group.id == extrasGroupId) {
                matched += extraEntries
                    .filter { matches(it.title, it.terms, query) }
                    .map { SettingsRow(it.id, it.title, it.icon, it.action) }
            }
            if (matched.isNotEmpty()) result += SettingsGroup(group.id, matched)
        }
        return result
    }
}
