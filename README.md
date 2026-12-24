# iOS APPS — Ajustes

Aplicativo **Ajustes** para Android, feito em Kotlin + Jetpack Compose, com visual fiel ao iOS 27
(auditoria dos prints em `UI_BLUEPRINT.md`) e Liquid Glass real (Haze 2.1.0 + Haze Glass + Kyant Backdrop).

- **Pacote / applicationId:** `com.SysArchX.ajustes`
- **App:** Ajustes (PT-BR)
- **minSdk 29 · targetSdk 35 · compileSdk 37** (Haze 2.1.0 / Backdrop 2.0.1 exigem SDK 37 e AGP 9.1+)
- **Stack:** AGP 9.5.3, Kotlin 2.4.21, Gradle 9.9.4, Compose BOM 2026.09.00, Java 21

## Recursos

- Tela inicial fiel aos prints: Large Title, cartão de conta, "Atualização Disponível", 7 grupos de cartões
  (raio 20dp, fundo `#1C1C1E`, caixa de ícone 30dp, divisores 0.5dp, badges vermelhos).
- Liquid Glass: barra compacta translúcida com blur em tempo real, pílula de busca flutuante com blur +
  lente de refração, botão "< Ajustes" de 40dp nas sub-telas. Sem Material3, sem ripple, sem TopAppBar.
- Switch iOS (51x31dp, verde `#30D158`), sliders, controle segmentado e toque com alpha 0.55, feitos à mão.
- Fonte SF Pro em todo o app; ícones oficiais da Apple (PNG tintados) e glifos próprios em Canvas.
- Tema claro/escuro/automático real, persistido no aparelho.
- Dados reais: nome do aparelho, Android/One UI, bateria (BatteryManager), Wi-Fi/rede/VPN,
  Bluetooth, NFC, armazenamento (StatFs), RAM, IP.
- Sub-telas nativas: Geral, Sobre, Armazenamento, Atualização de Software, Bateria, Tela e Brilho,
  Aparência, Som (volumes reais), Foco (Não Perturbe), Carteira (NFC), iCloud, Backup, Conta Apple,
  Central de Controle, Siri, Tela de Início, Game Center.
- Intents reais do Android Settings para Wi-Fi, Bluetooth, Celular, VPN, Notificações, Apps,
  Acessibilidade, Privacidade, Segurança, Tempo de Uso, Desenvolvedor, etc.
- Busca inferior filtra linhas e sub-menus em tempo real (sem diferenciar acentos/maiúsculas).
- Perfil definido pela pessoa: nome e e-mail editáveis em "Conta Apple" (o cartão do topo usa esse nome).
- Som de clique oficial do iOS (`UISounds/key_press_click.ogg`).
- Root opcional (`su`) para alternar Modo Avião e gravar `Settings.System`; sem root, o app abre a tela do sistema.

## Estrutura

```
app/src/main/java/com/SysArchX/ajustes/
├── MainActivity.kt
├── data/system/   SystemSettingsRepository, SystemState, RootShell, ClickSoundPlayer, Profile
└── ui/
    ├── theme/      Color, Type (IosTypography), Theme (AjustesTheme)
    ├── components/ LiquidGlassSurface, IosGroupedCard, IosControls, IosGlyphs
    └── screens/    SettingsCatalog, HomeScreen, DetailScreens, DisplayScreen, SoundScreen
```

Componentes reutilizáveis para a suíte `com.SysArchX`: `LiquidGlassSurface`, `IosGroupedCard`, `IosRow`,
`IosIconBox`, `IosSwitch`, `IosSlider`, `IosSegmentedControl`, `IosBadge`, `IosChevron`, `IosTypography`.

## Compilar

Requisitos: JDK 21, Android SDK com `platforms;android-37.0` e `build-tools;37.0.0`.

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-arm64
export ANDROID_HOME=/home/lazaro/android-sdk
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

## Releases

- **v1.0.0** — Ajustes completo, APK debug pronto para instalação (asset `Ajustes-v1.0.0.apk`).

## Aviso

Projeto não oficial, sem vínculo com a Apple. Apple, iOS e os nomes de recursos são marcas da Apple Inc.
Os assets (fonte, ícones e sons) foram fornecidos no pacote local `iOS-ASSETS` para uso neste projeto.

---

## Outros apps neste repositório

| Pasta | App | Pacote | Release |
|---|---|---|---|
| `Calculadora/` | **Calculadora** (iOS 27) | `com.SysArchX.calculadora` | `Calculadora v1.0.0` (`Calculadora-v1.0.0.apk`) |

A Calculadora mantém o projeto Ajustes na raiz intacto e possui seu próprio
`UI_BLUEPRINT.md`, `README.md` e build Gradle em `Calculadora/`.
