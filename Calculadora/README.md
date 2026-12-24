# Calculadora (iOS 27) — Android

Aplicativo **Calculadora** para Android em Kotlin + Jetpack Compose, com visual fiel ao iOS 27
(entre em `UI_BLUEPRINT.md` para a auditoria completa) e Liquid Glass real (Haze 2.1.0 +
Haze Glass + Kyant Backdrop).

- **Pacote / applicationId:** `com.SysArchX.calculadora`
- **App:** Calculadora (PT-BR)
- **minSdk 29 · targetSdk 35 · compileSdk 37**
- **Stack:** AGP 9.5.3, Kotlin 2.4.21, Gradle 9.9.4, Compose BOM 2026.09.00, Java 21

## Recursos

- Visor com expressão completa acima do resultado, tipografia SF Pro e escala dinâmica conforme
  a quantidade de dígitos; formatação brasileira (ponto de milhar, vírgula decimal).
- Teclado circular OLED: números `#2C2C2E`, funções superiores `#505052`, operadores `#FF9F0A`
  com destaque branco quando selecionados. Sem Material, sem TopAppBar, sem ripple.
- Física de toque com mola (alpha 0.55 + scale 0.96) e som de clique oficial do iOS
  (`UISounds/key_press_click.ogg` → `res/raw/click.ogg`) via SoundPool.
- Botões flutuantes superiores de 40dp e bottom sheets em Liquid Glass (tint 0.35–0.42,
  borda especular 0.6dp, blur e refração).
- Motor de cálculo em `BigDecimal` (`+ - * / ^`, parênteses, constantes `e`/`π`,
  `sin`, `cos`, `tan`, `log`, `sqrt`, `%`), backspace dígito a dígito e `AC`.
- Modos: Básica, Científica (`x²`, `10ˣ`, `e`, `π`), Notas de Cálculo e Conversão
  (moedas e unidades), com histórico persistente em SharedPreferences (toque reutiliza o
  resultado, lixeira remove entradas).
- Todos os ícones da interface são vetores `ImageVector` nítidos; ícone de launcher adaptativo.

## Estrutura

```
app/src/main/java/com/SysArchX/calculadora/
├── MainActivity.kt
├── data/       HistoryStore, NotesStore, ClickSoundPlayer
├── engine/     CalculatorEngine (BigDecimal), NumberFormat (pt-BR)
└── ui/
    ├── theme/      Color, Type (SF Pro), Theme (CalculadoraTheme)
    ├── components/ LiquidGlassSurface, IosControls, IosVectors, CalculadoraIcons, VectorCompat
    └── screens/    CalculadoraScreen, HistorySheet, ModeMenuScreen, NotasScreen, ConversorScreen
```

## Compilar

Requisitos: JDK 21 e Android SDK com `platforms;android-37.0` e `build-tools;37.0.0`.

```bash
cd Calculadora
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-arm64
export ANDROID_HOME=/home/lazaro/android-sdk
echo "sdk.dir=$ANDROID_HOME" > local.properties
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

## Releases

- **Calculadora v1.0.0** — APK debug pronto para instalação (`Calculadora-v1.0.0.apk`),
  também publicado no repositório F-Droid da SysArchX.

## Aviso

Projeto não oficial, sem vínculo com a Apple. Apple, iOS e os nomes de recursos são marcas da Apple Inc.
Os assets (fonte e som) foram fornecidos no pacote local `iOS-ASSETS` para uso neste projeto.
