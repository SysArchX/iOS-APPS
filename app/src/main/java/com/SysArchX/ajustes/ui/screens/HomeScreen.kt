package com.SysArchX.ajustes.ui.screens

import android.content.Intent
import android.speech.RecognizerIntent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.SysArchX.ajustes.R
import com.SysArchX.ajustes.data.system.DeviceSnapshot
import com.SysArchX.ajustes.data.system.LocalProfile
import com.SysArchX.ajustes.data.system.ProfileState
import com.SysArchX.ajustes.data.system.RootShell
import com.SysArchX.ajustes.data.system.SystemActions
import com.SysArchX.ajustes.data.system.SystemState
import com.SysArchX.ajustes.ui.components.GlassEngine
import com.SysArchX.ajustes.ui.components.IosBadge
import com.SysArchX.ajustes.ui.components.IosChevron
import com.SysArchX.ajustes.ui.components.IosDivider
import com.SysArchX.ajustes.ui.components.IosGlassTopBar
import com.SysArchX.ajustes.ui.components.IosGlyphClear
import com.SysArchX.ajustes.ui.components.IosGlyphMic
import com.SysArchX.ajustes.ui.components.IosGlyphSearch
import com.SysArchX.ajustes.ui.components.IosGroupedCard
import com.SysArchX.ajustes.ui.components.IosNavRow
import com.SysArchX.ajustes.ui.components.IosRow
import com.SysArchX.ajustes.ui.components.IosSwitch
import com.SysArchX.ajustes.ui.components.IosText
import com.SysArchX.ajustes.ui.components.LiquidGlassSurface
import com.SysArchX.ajustes.ui.components.glassSource
import com.SysArchX.ajustes.ui.components.iosPressable
import com.SysArchX.ajustes.ui.components.rememberGlassSource
import com.SysArchX.ajustes.ui.theme.LocalAjustesPalette
import com.SysArchX.ajustes.ui.theme.LocalIosTypography
import com.kyant.backdrop.backdrops.LayerBackdrop
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    systemState: SystemState,
    onOpenRoute: (Route) -> Unit,
) {
    val palette = LocalAjustesPalette.current
    val type = LocalIosTypography.current
    val profile = LocalProfile.current
    val repository = systemState.repository
    val snapshot = systemState.snapshot

    val listState = rememberLazyListState()
    val (hazeState, layerBackdrop) = rememberGlassSource()
    val scope = rememberCoroutineScope()

    var query by rememberSaveable { mutableStateOf("") }
    var focusTick by remember { mutableIntStateOf(0) }
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    LaunchedEffect(focusTick) {
        if (focusTick > 0) {
            try {
                focusRequester.requestFocus()
            } catch (_: Throwable) {
                // campo ainda não disponível
            }
            keyboard?.show()
        }
    }

    val searching = query.isNotBlank()
    val displayGroups = remember(query) { SettingsCatalog.search(query) }

    val toggleAirplane: () -> Unit = {
        if (RootShell.isRootAvailable()) {
            RootShell.setAirplaneMode(!snapshot.airplaneMode)
            scope.launch {
                delay(450)
                systemState.refresh()
            }
        } else {
            // Sem root: abre a tela nativa do modo avião (o switch reflete o estado real).
            repository.openSettings(SystemActions.AIRPLANE_SETTINGS)
        }
    }

    val openRow: (SettingsRow) -> Unit = { row ->
        when (val action = row.action) {
            RowAction.FocusSearch -> focusTick++
            RowAction.AirplaneToggle -> toggleAirplane()
            is RowAction.IntentAction -> repository.openSettings(action.action, action.fallback)
            is RowAction.OpenRoute -> onOpenRoute(action.route)
            RowAction.None -> Unit
        }
    }

    val micClick: () -> Unit = {
        try {
            repository.openIntent(
                Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Buscar em Ajustes")
                }
            )
        } catch (_: Throwable) {
            // reconhecimento de voz indisponível
        }
    }

    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val collapsed by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 28
        }
    }
    val headerProgress by animateFloatAsState(
        targetValue = if (collapsed) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow),
        label = "compactHeader",
    )

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .glassSource(hazeState, layerBackdrop),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = topInset + 22.dp,
                bottom = bottomInset + 78.dp,
            ),
        ) {
            // Large Title (34sp Bold, tracking -0.5sp)
            item(key = "large-title") {
                IosText(
                    text = "Ajustes",
                    style = type.largeTitle,
                    color = palette.label,
                    modifier = Modifier.padding(bottom = 14.dp),
                    maxLines = 1,
                )
            }

            if (!searching) {
                item(key = "account-card") {
                    AccountCard(
                        profile = profile,
                        onClick = { onOpenRoute(Route.Account) },
                        modifier = Modifier.padding(bottom = 28.dp),
                    )
                }
                item(key = "update-card") {
                    IosGroupedCard(modifier = Modifier.padding(bottom = 28.dp)) {
                        IosNavRow(
                            title = "Atualização Disponível",
                            badge = 1,
                            onClick = { onOpenRoute(Route.SoftwareUpdate) },
                        )
                    }
                }
            }

            itemsIndexed(
                items = displayGroups,
                key = { index, group -> "group-${group.id}-$index-${group.rows.firstOrNull()?.id}" },
            ) { _, group ->
                IosGroupedCard(modifier = Modifier.padding(bottom = 28.dp)) {
                    group.rows.forEachIndexed { index, row ->
                        if (index > 0) IosDivider()
                        HomeRow(
                            row = row,
                            snapshot = snapshot,
                            airplaneOnToggle = toggleAirplane,
                            onClick = { openRow(row) },
                        )
                    }
                }
            }

            if (searching && displayGroups.isEmpty()) {
                item(key = "empty-search") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 80.dp, start = 24.dp, end = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        IosText(
                            text = "Nenhum Resultado",
                            style = type.headline,
                            color = palette.label,
                            textAlign = TextAlign.Center,
                        )
                        IosText(
                            text = "Verifique a ortografia ou tente um novo termo.",
                            style = type.subheadline,
                            color = palette.secondaryLabel,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }

        // Header compacto translúcido (surge com mola quando o Large Title recolhe)
        if (headerProgress > 0.01f) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = headerProgress
                        translationY = (1f - headerProgress) * -10.dp.toPx()
                    }
            ) {
                IosGlassTopBar(
                    title = "Ajustes",
                    hazeState = hazeState,
                    layerBackdrop = layerBackdrop,
                )
            }
        }

        // Pílula de busca flutuante com blur + lente de refração (Backdrop)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 6.dp)
        ) {
            SearchPill(
                query = query,
                onQueryChange = { query = it },
                focusRequester = focusRequester,
                onMicClick = micClick,
                hazeState = hazeState,
                layerBackdrop = layerBackdrop,
            )
        }
    }
}

@Composable
private fun HomeRow(
    row: SettingsRow,
    snapshot: DeviceSnapshot,
    airplaneOnToggle: () -> Unit,
    onClick: () -> Unit,
) {
    val isAirplane = row.action == RowAction.AirplaneToggle
    val clickable = row.enabled && row.action != RowAction.None
    val trailing: (@Composable () -> Unit)? = if (isAirplane) {
        {
            IosSwitch(
                checked = snapshot.airplaneMode,
                onCheckedChange = { airplaneOnToggle() },
            )
        }
    } else {
        null
    }
    IosRow(
        title = row.title,
        iconId = row.icon,
        status = row.status(snapshot),
        enabled = row.enabled,
        showChevron = !isAirplane && row.enabled,
        trailing = trailing,
        onClick = if (clickable) onClick else null,
    )
}

@Composable
private fun AccountCard(
    profile: ProfileState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAjustesPalette.current
    val type = LocalIosTypography.current
    IosGroupedCard(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .iosPressable(onClick = onClick)
                .padding(start = 12.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.avatar_profile),
                contentDescription = "Foto do perfil",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                IosText(
                    text = profile.name.ifBlank { "Minha Conta" },
                    style = type.title3,
                    color = palette.label,
                    maxLines = 1,
                )
                Spacer(Modifier.height(2.dp))
                IosText(
                    text = "Conta Apple, iCloud e mais",
                    style = type.subheadline,
                    color = palette.secondaryLabel,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.width(8.dp))
            IosChevron()
        }
        IosDivider(startIndent = 12.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .iosPressable(onClick = onClick)
                .padding(start = 12.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IosText(
                text = "Sugestões da Conta Apple",
                style = type.body,
                color = palette.label,
                modifier = Modifier.weight(1f),
                maxLines = 1,
            )
            IosBadge(2)
            Spacer(Modifier.width(12.dp))
            IosChevron()
        }
    }
}

@Composable
private fun SearchPill(
    query: String,
    onQueryChange: (String) -> Unit,
    focusRequester: FocusRequester,
    onMicClick: () -> Unit,
    hazeState: HazeState?,
    layerBackdrop: LayerBackdrop?,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAjustesPalette.current
    val type = LocalIosTypography.current
    LiquidGlassSurface(
        hazeState = hazeState,
        layerBackdrop = layerBackdrop,
        engine = GlassEngine.Backdrop,
        shape = RoundedCornerShape(23.dp),
        tint = if (palette.dark) Color.White.copy(alpha = 0.065f) else Color.White.copy(alpha = 0.60f),
        blurRadius = 24.dp,
        refractionHeight = 16.dp,
        refractionAmount = 14.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 18.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IosGlyphSearch(palette.label, Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = type.body.copy(color = palette.label),
                cursorBrush = SolidColor(palette.label),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            IosText("Buscar", type.body, palette.secondaryLabel, maxLines = 1)
                        }
                        inner()
                    }
                },
            )
            if (query.isNotEmpty()) {
                Spacer(Modifier.width(8.dp))
                val clearInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(palette.secondaryLabel.copy(alpha = 0.32f))
                        .clickable(
                            interactionSource = clearInteraction,
                            indication = null,
                        ) { onQueryChange("") },
                    contentAlignment = Alignment.Center,
                ) {
                    IosGlyphClear(palette.label, Modifier.size(12.dp))
                }
            }
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .iosPressable(onClick = onMicClick),
                contentAlignment = Alignment.Center,
            ) {
                IosGlyphMic(palette.label, Modifier.size(20.dp))
            }
        }
    }
}
