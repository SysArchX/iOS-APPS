# UI_BLUEPRINT — Ajustes (iOS 27) para Android

App: **Ajustes** · package/applicationId: `com.SysArchX.ajustes`
Referências: `/home/lazaro/iOS-PRINTS/01_Ajustes/01_tela.PNG` … `05_tela.PNG` (1170×2532 px, 3x → 390×844 pt) e `/home/lazaro/iOS-ASSETS/`.

Legenda: medidas em **dp/sp** derivadas de px/3 do print original (1 pt ≈ 1 dp). Cores medidas por pixel nos prints.

---

## 1. Telas capturadas

| Print | Conteúdo | Estado |
|---|---|---|
| 01_tela | Topo: Large Title "Ajustes", cartão de conta, cartão "Atualização Disponível", grupos 1 (Modo Avião → VPN) e início do grupo 2 | Topo, busca em pílula sobre o 1º grupo (blur real atrás) |
| 02_tela | Header compacto "Ajustes" centralizado sobre vidro; grupos 2 (Em Espera → Tela e Brilho), 3 (Notificações → Tempo de Uso), 4 (Face ID → Privacidade) | Rolado, header translúcido ativo |
| 03_tela | Fim: grupos 3 (Foco, Tempo de Uso), 4, 5 (Carteira, Game Center, iCloud), 6 (Apps), 7 (Desenvolvedor) | Rolado; cartões isolados de 1 linha |
| 04_tela | Busca: mesma lista filtrada a partir de "Imagem de Fundo" (grupos 2→5). Campo de busca ainda exibe placeholder "Buscar" | Busca aberta/focada |
| 05_tela | Meio da lista: Bluetooth → VPN e grupo 2 (Geral → Em Espera) | Rolado; header + busca ativos |

## 2. Cores

### Modo escuro (padrão do app — prints)
| Token | Valor | Uso |
|---|---|---|
| background | `#000000` (medido 0,0,0) | Fundo OLED |
| card | `#1C1C1E` (medido 28,28,30) | Cartões agrupados, cartão de conta, cartão de atualização |
| iconBox | `#2C2C2E` | Caixa do ícone 30×30dp |
| separator | `#38383A` 0.5dp | Divisores internos dos cartões |
| label | `#FFFFFF` | Texto principal 17sp |
| secondaryLabel | `#8E8E93` (medido 142,142,143) | Status ("João", "Ativado", "Desativado", "Conectado"), subtítulo, placeholder, chevron |
| badge | `#FF3B30` (medido #FF4245) | Badges circulares "2" e "1" |
| switchOn | `#30D158` | Trilha do switch ligado |
| switchOff | `#787880` @ 36% (trilha) | Switch desligado |
| disabledText | `#8E8E93` @ 55% | Linha "Acesso Pessoal" (texto e ícone esmaecidos) |
| tintBlue | `#0A84FF` | Wi-Fi, VPN, Acessibilidade, Privacidade, iCloud |
| tintGreen | `#30D158` | Celular, Acesso Pessoal, Bateria, Face ID |
| tintOrange | `#FF9F0A` | Modo Avião |
| tintRed | `#FF453A` | Notificações, Resposta Tátil e Som, SOS |
| tintPurple | `#BF5AF2` | Tempo de Uso |
| tintIndigo | `#5E5CE6` | Foco |
| tintTeal | `#64D2FF` | Imagem de Fundo |
| tintGray | `#8E8E93` | Geral, Câmera, Central de Controle, Desenvolvedor |
| glass fill | branco 6–10% + blur | Pílula de busca, header compacto, botões de voltar |

### Modo claro (alternável em Tela e Brilho / Aparência)
| Token | Valor |
|---|---|
| background | `#F2F2F7` |
| card | `#FFFFFF` |
| iconBox | `#F2F2F7` (mantém o glifo colorido) |
| separator | `#C6C6C8` 0.5dp |
| label | `#000000` |
| secondaryLabel | `#8E8E93` |
| glass fill | branco 70% + blur + rim branco |

### Cores dos glifos (caixa 30dp, canto 8dp)
- **Modo Avião** `#FF9F0A` (desenhado em Canvas, Path próprio, avião inclinado 45°).
- **Wi-Fi / VPN / Acessibilidade / Privacidade / iCloud** `#0A84FF` (iCloud `#5AC8FA`).
- **Bluetooth** `#0A84FF` (desenhado em Canvas — rune oficial não existe no pacote).
- **Celular / Acesso Pessoal / Bateria / Face ID** `#30D158`.
- **Geral / Câmera / Desenvolvedor** `#8E8E93` / branco.
- **Central de Controle** `#C7C7CC` (dois trilhos com botões, Canvas).
- **Aparência** círculo meio preenchido à esquerda (Canvas, cor `label`).
- **Buscar** `#8E8E93` (lupa em Canvas).
- **Notificações / Resposta Tátil e Som** `#FF453A` (alto-falante com ondas em Canvas).
- **Foco** `#5E5CE6`; **Tempo de Uso** `#BF5AF2`.
- **SOS** `#FF453A` (asset `sos.circle.fill`); **Imagem de Fundo** `#64D2FF`; **Siri** orbe em gradiente sweep (rosa/roxo/azul/verde/amarelo); **Tela de Início** `#0A84FF`; **Tela e Brilho** `#0A84FF`; **Apps** grade 3×3 colorida em Canvas; **Game Center** orbes em gradiente; **Carteira** `#FFD60A`.

## 3. Tipografia (SF Pro — `res/font/sf_pro.ttf`, cópia de `Core/SFUI.ttf`)

| Estilo | Tamanho | Peso | Tracking | Uso |
|---|---|---|---|---|
| Large Title | 34sp | Bold (700) | -0.5sp | "Ajustes" no topo |
| Title 3 | 20sp | Bold/SemiBold | -0.2sp | Nome no cartão de conta |
| Headline | 17sp | SemiBold (600) | -0.2sp | Título compacto do header, botão voltar, título de destaque |
| Body | 17sp | Regular | -0.2sp | Linhas da lista, status, busca |
| Subheadline | 15sp | Regular | -0.1sp | Subtítulo do cartão de conta |
| Footnote | 13sp | Regular | 0 | Explicações em sub-telas, cabeçalho de seção |
| Caption | 11sp | Regular | 0.1sp | Rótulos de seção em maiúsculas, rodapés |
| Badge | 17sp | Bold | 0 | Número nos badges vermelhos |

Todo o app usa exclusivamente a família SF Pro (fonte única + negrito sintético). Nenhum ícone do Material Icons é usado: glifos oficiais Apple (PNG tintado) ou desenho próprio em Canvas.

## 4. Estrutura da tela inicial (Home)

Ordem vertical (LazyColumn, rolagem sob os overlays):

1. **Large Title** "Ajustes" — 34sp Bold, tracking -0.5sp, padding start 16dp, topo ~28dp abaixo da status bar; rola junto com o conteúdo e recolhe (spring) para o título central compacto.
2. **Cartão de conta** (card `#1C1C1E`, raio 20dp, margem horizontal 16dp):
   - Linha 1 (altura ~82dp, padding 12dp): avatar circular **58dp** (recorte do print `01_tela.PNG`), nome definido pela pessoa (Title 3; padrão "Minha Conta", editável em Conta Apple e salvo no aparelho), subtítulo "Conta Apple, iCloud e mais" (Subheadline `#8E8E93`), chevron à direita.
   - Divisor `#38383A` 0.5dp, recuado 12dp à esquerda.
   - Linha 2 (altura 48dp): "Sugestões da Conta Apple", badge circular vermelho `#FF3B30` **30dp** com "2" branco Bold, chevron.
3. **Cartão "Atualização Disponível"** — 1 linha (48dp), margem horizontal 16dp, badge "1", chevron.
4. **Grupo 1** (um cartão): Modo Avião (switch iOS), Wi-Fi (status nome da rede), Bluetooth (status "Ativado"/"Desativado"), Celular, Acesso Pessoal (linha desabilitada/esmaecida, status "Desativado"), Bateria, VPN (status "Conectado"/"Desativado").
5. **Grupo 2**: Geral, Acessibilidade, Aparência, Buscar, Câmera, Central de Controle, Em Espera, Imagem de Fundo, Siri, Tela de Início e Biblioteca de Apps, Tela e Brilho.
6. **Grupo 3**: Notificações, Resposta Tátil e Som, Foco, Tempo de Uso.
7. **Grupo 4**: Face ID e Código, SOS de Emergência, Privacidade e Segurança.
8. **Grupo 5**: Carteira e Apple Pay, Game Center, iCloud.
9. **Grupo 6**: Apps (cartão de 1 linha).
10. **Grupo 7**: Desenvolvedor (cartão de 1 linha).

Espaçamento: margem lateral **16dp**; entre cartões **28dp**; entre grupos (novo cartão) **28dp**; primeira linha após o Large Title **~16dp**.

### Linha padrão (52dp)
- Padding start 12dp, end 16dp.
- Caixa do ícone **30×30dp**, raio 8dp, fundo `#2C2C2E`; glifo ~18dp centralizado.
- Gap ícone→texto **12dp**; texto 17sp Regular `label`.
- Status à direita: 17sp `#8E8E93`, padding end 6dp.
- Chevron: glifo 8×13dp `#8E8E93` @ 65%.
- Divisor interno 0.5dp `#38383A`, início recuado = 16 + 12 + 30 + 12 = **70dp** (alinhado ao texto), até a borda direita.

### Switch iOS
- Trilha **51×31dp**, raio 15.5dp; ligado `#30D158`, desligado `#787880` @ 36%.
- Botão branco 27dp com sombra suave, desloca 20dp; animação spring.
- Toque: `alpha 0.55` suave (sem ripple).

### Overlays Liquid Glass
- **Pílula de busca** fixa no rodapé: margem lateral 16dp, altura **46dp**, raio 23dp (pílula); blur real do conteúdo que passa atrás (Haze `hazeSource` na lista + backdrop com lente de refração em `LiquidGlassSurface`), preenchimento escuro translúcido elevado (sem véu cinza opaco), contorno especular simétrico 0.6dp (branco ~35% no topo/base). Conteúdo: lupa 20dp branca (Canvas), "Buscar" 17sp `#8E8E93`, microfone 20dp branco (Canvas). Bottom = navigationBars + 6dp.
- **Header compacto** (ao rolar): faixa de vidro de largura total, altura statusBar + 44dp; título "Ajustes" 17sp SemiBold centralizado; aparece com alpha/offset por spring quando o Large Title sai de cena.
- **Botões de voltar das sub-telas**: cápsula/círculo de vidro com **40dp** de altura no canto superior esquerdo, contendo chevron.left 18dp + "Ajustes" 17sp SemiBold; título da sub-tela 17sp SemiBold centralizado.

### Busca
- Digitação filtra instantaneamente todas as opções (títulos de linhas e sub-menus) por texto, sem diferenciar maiúsculas/minúsculas nem acentos.
- Enquanto há consulta, o cartão de conta e o de atualização são ocultados; resultados aparecem nos mesmos cartões agrupados, na ordem original, com divisores recuados.
- Sem resultados: estado vazio "Nenhum Resultado" + "Verifique a ortografia ou tente um novo termo." (centralizado, `#8E8E93`).
- Limpar (X) dentro da pílula quando há texto; voltar do teclado mantém o filtro enquanto houver texto.
- Linha da lista "Buscar" foca o campo da pílula.

## 5. Sub-telas nativas (estilo iOS, navegáveis)

Padrão: fundo do tema, header compacto com botão de vidro "< Ajustes" (40dp) à esquerda e título centralizado; conteúdo em cartões agrupados com cabeçalhos de seção 13sp `#8E8E93` em maiúsculas; rolagem sob o header; gesto/botão do sistema de voltar.

| Rota | Origem | Conteúdo |
|---|---|---|
| Geral | Linha "Geral" | Sobre, Atualização de Software, Armazenamento, Data e Hora (Intent), Idioma e Região (Intent), Teclado (Intent) |
| Sobre | Geral > Sobre | Nome do aparelho (Build.MANUFACTURER + MODEL), Versão do Android (Build.VERSION.RELEASE), versão One UI (ro.build.version.oneui quando existir), Número da compilação, Armazenamento (usado/total via StatFs), Bateria (%), Endereço Wi-Fi/IP, status Wi-Fi/rede |
| Armazenamento | Geral > Armazenamento / cartão de iCloud | Barra segmentada por categoria (proporção real usada/livre), Usado, Disponível, Total (StatFs) |
| Atualização de Software | Cartão "Atualização Disponível" | Versão atual + botão "Verificar Atualização" → Intent de atualização do sistema |
| Bateria | Linha "Bateria" | % real (BatteryManager), estado de carga, saúde, temperatura, tensão, nível de economia de bateria (Intent) |
| Tela e Brilho | Linha homônima | Aparência (Automático/Claro/Escuro — muda o app na hora), Brilho (slider real no `WindowManager.LayoutParams.screenBrightness` + escrita em `Settings.System` quando permitido), True Tone (informativo), Bloqueio Automático (Intent) |
| Aparência | Linha homônima | Seletor Claro/Escuro/Automático + prévia |
| Som | Linha "Resposta Tátil e Som" | Sliders reais de volume (mídia, toque, alarme, voz) via AudioManager, Modo Silencioso (ringer mode), Vibração (Vibrator), Sons do Sistema (Settings.System) |
| Central de Controle | Linha homônima | Switches de opções compatíveis (ex.: "Acesso dentro de apps") |
| Siri | Linha "Siri" | Switches (Perguntar à Siri, Ativar ao aproximar), Idioma, Voz |
| Tela de Início | Linha "Tela de Início e Biblioteca de Apps" | Switches (Biblioteca de Apps, Notificações) |
| Foco | Linha "Foco" | Switch Não Perturbe + botão para configurações de Não Perturbe |
| Carteira | Linha "Carteira e Apple Pay" | Status de NFC real + botão para configurações de NFC |
| Game Center | Linha "Game Center" | Switches de perfil/amigos (preferências locais) |
| iCloud | Linha "iCloud" | Conta (nome/e-mail do perfil), Armazenamento (rota), Backup (rota), Chaves e Senhas (Intent) |
| Conta Apple | Cartão de conta / sugestões | Avatar, campos editáveis de **nome** e **e-mail** (definidos pela pessoa, salvos em SharedPreferences), linhas iCloud/Backup/Privacidade |
| Itens simples | Demais linhas | Abrem Intent real do Android Settings |
| Plano B | Qualquer Intent sem app resolvedor | Abre `Settings.ACTION_SETTINGS` |

Intents reais usados: `ACTION_WIFI_SETTINGS`, `ACTION_BLUETOOTH_SETTINGS`, `ACTION_DATA_USAGE_SETTINGS`, `ACTION_VPN_SETTINGS`, `ACTION_AIRPLANE_MODE_SETTINGS`, `ACTION_ACCESSIBILITY_SETTINGS`, `ACTION_PRIVACY_SETTINGS`, `ACTION_SCREEN_SAVER_SETTINGS`, `Intent.ACTION_SET_WALLPAPER`, `ACTION_NOTIFICATION_SETTINGS`, `ACTION_SOUND_SETTINGS`, `ACTION_ZEN_MODE_PRIORITY_SETTINGS` (fallback `ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS`), `ACTION_USAGE_ACCESS_SETTINGS`, `ACTION_SECURITY_SETTINGS`, `ACTION_APPLICATION_SETTINGS`, `ACTION_APPLICATION_DEVELOPMENT_SETTINGS`, `ACTION_LOCALE_SETTINGS`, `ACTION_INPUT_METHOD_SETTINGS`, `ACTION_DATE_SETTINGS`, `ACTION_DISPLAY_SETTINGS`, `ACTION_BATTERY_SAVER_SETTINGS`, `ACTION_NFC_SETTINGS`, `ACTION_DEVICE_INFO_SETTINGS`.

## 6. Dados reais (SystemSettingsRepository)

- Nome do aparelho: `Build.MANUFACTURER` + `Build.MODEL` (formatado).
- Android: `Build.VERSION.RELEASE` + `Build.VERSION.SDK_INT`; One UI: `ro.build.version.oneui` (via `getprop`/reflexão, best-effort).
- Bateria: `BatteryManager.getIntProperty(BATTERY_PROPERTY_CAPACITY)` + sticky `ACTION_BATTERY_CHANGED` (status, saúde, temperatura, tensão); atualização por BroadcastReceiver.
- Wi-Fi: `ConnectivityManager` (transporte Wi-Fi/transporte celular/VPN + `NetworkCapabilities`) e SSID via `WifiManager.connectionInfo` (quando permitido).
- Bluetooth: `BluetoothAdapter.isEnabled` (trata `SecurityException`).
- Modo Avião: `Settings.Global.AIRPLANE_MODE_ON`; alternância real somente com `su` (`settings put global airplane_mode_on` + broadcast), senão abre a tela do sistema.
- Armazenamento: `StatFs(Environment.getDataDirectory())` → usado/total/livre.
- Root/Shizuku: `RootShell` executa `su -c` quando disponível; sem root a ação cai no Intent do sistema. Sem dependência obrigatória de Shizuku.
- Som de toque: `SoundPool` com `res/raw/click.ogg` (cópia de `UISounds/key_press_click.ogg`).

## 7. Arquitetura de pacotes

```
com.SysArchX.ajustes
├── MainActivity.kt              (edge-to-edge, tema, navegação em pilha)
├── data/system/
│   ├── SystemSettingsRepository.kt  (leituras reais + Intents + brilho/volume)
│   └── RootShell.kt                 (su/shizuku opcional: settings put)
└── ui/
    ├── theme/     Color.kt, Type.kt (IosTypography), Theme.kt (AjustesTheme, tokens)
    ├── components/ LiquidGlassSurface.kt, IosGroupedCard.kt, IosControls.kt, IosGlyphs.kt
    └── screens/   SettingsCatalog.kt, HomeScreen.kt, DetailScreens.kt, DisplayScreen.kt, SoundScreen.kt
```

Componentes padronizados da suíte `com.SysArchX`: `LiquidGlassSurface`, `IosGroupedCard`, `IosRow`, `IosIconBox`, `IosSwitch`, `IosSlider`, `IosBadge`, `IosChevron`, `IosTypography`, `Modifier.iosPressable`, glifos `IosGlyph*`.

## 8. Toolchain e dependências

- Gradle **9.9.4** (wrapper), AGP **9.5.3** (Kotlin embutido), plugin Compose **2.4.21**, Java 21 (toolchain de compilação JVM 17).
- `compileSdk 37` · `minSdk 29` · `targetSdk 35` — **nota:** `dev.chrisbanes.haze:haze:2.1.0`, `haze-glass:2.1.0`, `io.github.kyant0:backdrop:2.0.1` e Compose 1.12.1 exigem `minCompileSdk=37`/AGP 9.1+ nos metadados AAR; compileSdk 35 não compila com essas versões.
- Compose BOM `2026.09.00` (UI 1.12.1), `activity-compose 1.12.2`, `core-ktx 1.16.0`.
- `dev.chrisbanes.haze:haze:2.1.0` + `dev.chrisbanes.haze:haze-glass:2.1.0`: motor de vidro (blur em tempo real via `hazeSource` + `hazeGlass`/`hazeEffect`, óptica com refração, aberração cromática, rim especular, resposta a toque).
- `io.github.kyant0:backdrop:2.0.1`: camada de refração (`layerBackdrop` + `drawBackdrop` com `lens(...)` e `blur(...)`) usada na pílula de busca.
- Sem Material3 em componentes de UI (nenhum `TopAppBar`, `Switch` ou ripple padrão).
