# UI_BLUEPRINT — Calculadora (iOS 27) para Android

App: **Calculadora** · package/applicationId: `com.SysArchX.calculadora`
Referências: `/home/lazaro/iOS-PRINTS/09_Calculadora/01_tela.PNG` … `03_tela.PNG` (1170×2532 px, 3x → 390×844 pt) e `/home/lazaro/iOS-ASSETS/`.

Legenda: medidas em **dp** (1 pt ≈ 1 dp). Cores medidas por pixel nos prints e conforme a spec da suíte.

---

## 1. Telas capturadas

| Print | Conteúdo | Estado |
|---|---|---|
| 01_tela | Calculadora básica em modo escuro, visor em 0 | Teclado básico |
| 02_tela | Menu de modos: Básica, Científica, Notas de Cálculo, Conversão | Menu de modos |
| 03_tela | Histórico ("Últimos 30 Dias", resultados de novembro) por cima do teclado | Histórico |

---

## 2. Cores

### Modo escuro (padrão)
| Token | Valor | Uso |
|---|---|---|
| background | `#000000` | Fundo OLED puro |
| botões numéricos (círculos) | `#2C2C2E` | Teclas 0-9, `.` e científicas |
| botões superiores (AC/⌫, +/−, %) | `#505052` | Teclas de função |
| operadores (÷, ×, −, +, =) | `#FF9F0A` (orange oficial Apple) | Coluna/posição de operador; **destaque branco** quando o operador está selecionado (brilho branco translúcido no centro) |
| texto principal | `#FFFFFF` | Resultado do visor |
| texto secundário | `#8E8E93` | Expressão acima do resultado, placeholders |
| glass tint | branco @ 0.35 (alpha entre 0.35 e 0.45) | Superfícies Liquid Glass |
| borda especular | 0.6dp | Contorno especular simétrico (branco no topo/base) |

### Modo claro
| Token | Valor |
|---|---|
| background | `#F2F2F7` |
| botões numéricos | `#2C2C2E` |
| botões superiores | `#505052` |
| operadores | `#FF9F0A` |
| texto principal | `#000000` |
| texto secundário | `#8E8E93` |

---

## 3. Tipografia (SF Pro — `res/font/sf_pro.ttf`)

| Estilo | Uso |
|---|---|
| result (fundo do visor) | escala dinâmica: 44sp (≤4 dígitos) → 56sp (≤6) → 68sp (≤9) → 84sp (mais) |
| expressão (acima do resultado) | `subheadline`, cor secundária |
| rótulos de teclas | `button` (SemiBold 17sp) |
| legendas de agrupamento | `sectionHeader` / `caption` |

Toda a tipografia vem de `LocalIosTypography` (familia SF Pro única).

---

## 4. Estrutura da tela principal (modo básico)

Ordem vertical (dentro de um `Column` com padding 16dp horizontal / 8dp vertical):

1. **Display (visor)**:
   - linha de **expressão completa** (ex.: `2 + 3 × 4`), acima;
   - linha do **resultado** (ex.: `14`), com fonte escalada dinamicamente conforme o número de dígitos;
   - quando não há nada, mostra `0`.
2. **Teclado** (grid de chaves circulares, altura 64dp, sem ripple; cada chave usa `Modifier.iosPressable` — alpha 0.55, scale ~0.97, com som de clique):
   - **Linha 0** (3 chaves, fundo `#505052`): `AC`/`⌫` (o botão vira um backspace quando há dígitos; remove um dígito por toque), `+/-`, `%`.
   - **Linha 1** (4 chaves, fundo `#FF9F0A`): `÷`, `×`, `−`, `+`; quando o operador está "ativo" (último pressionado), a chave ganha destaque branco.
   - **Linha 2** (3 chaves, fundo `#2C2C2E`): `1`, `2`, `3`.
   - **Linha 3**: `4`, `5`, `6`.
   - **Linha 4**: `7`, `8`, `9`.
   - **Linha 5**: `.`, `0`, `=` (o `=` é laranja).
3. **Overlays superiores**:
   - **Top-left**: botão circular de vidro **40dp** (ícone de relógio/histórico, vetorial) → abre o histórico.
   - **Top-right**: botão circular de vidro **40dp** (ícone de alternância) → abre o menu de modos.

## 5. Modos

Menu de modos (bottom sheet, título "Modo") com as opções:

| Opção | id | Conteúdo |
|---|---|---|
| Básica | `BASIC` | Teclado básico (acima) |
| Científica | `SCIENTIFIC` | Adiciona linha de científicas: `x²`, `10ˣ`, `e`, `π` |
| Notas de Cálculo | `NOTAS` | Lista de notas (NotasStore) |
| Conversão | `CONVERSOES` | Conversor moedas/unidades |

## 6. Histórico (bottom sheet)

- Título: **"Últimos 30 Dias"**.
- Agrupado por mês (formato `MMMM` pt-BR); cada entrada mostra expressão e resultado.
- Toque numa entrada → carrega a expressão no visor (reutiliza o resultado).
- Ícone de lixeira por entrada → remove; há também o botão de fechar (scrim).

## 7. Conversor

- Seletores "De"/"Para" (moedas: BRL, USD, EUR, GBP, JPY; unidades: m, cm, km, mi, kg, g, lb, oz).
- Entrada numérica (só dígitos e um ponto).
- Resultado formatado pt-BR (ponto para milhar, vírgula para decimal).
- De/Para de categorias diferentes → "—" (incompatível).

## 8. Notas de Cálculo

- Lista de notas (título + texto), adicionável e removível.

## 9. Motor e formatação

- `CalculatorEngine` (BigDecimal): `+ - * / ^`, parênteses, constantes `e`/`pi`, funções `sin/cos/tan/log/sqrt`, `%` = dividir literal por 100.
- Formatação pt-BR via `formatNumber` (DecimalFormat com símbolos pt-BR).

## 10. Ícones (todos vetoriais ImageVector)

`CalculadoraIcons`: Plus, Minus, Divide, Multiply, Equal, Percent, Backspace, History, Square, Power, TenX, Converter, ModeToggle, Trash. Nenhum PNG é usado na interface.

## 11. Som e interações

- Som de clique oficial (`res/raw/click.ogg`, cópia de `UISounds/key_press_click.ogg`) via SoundPool em toda tecla.
- Toda tecla/botão: `Modifier.iosPressable` (alpha 0.55, scale 0.97) ou `LiquidGlassSurface` com onClick (alpha 0.55, scale 0.96).
- Superfícies flutuantes (botões de 40dp, bottom sheets) usam Haze Glass (`hazeGlass`/`hazeSource`) + borda especular de 0.6dp e tint alpha 0.35.

## 12. Toolchain

- compileSdk 37 · minSdk 29 · targetSdk 35; AGP 9.5.3; Kotlin 2.4.21 (compose plugin); Compose BOM 2026.09.00; haze 2.1.0, haze-glass 2.1.0, backdrop 2.0.1.
