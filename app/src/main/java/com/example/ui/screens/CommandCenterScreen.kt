package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.ai.TacticalAnalysisResult
import com.example.data.catalog.DeltaForceCatalog
import com.example.data.catalog.LineupGuideCatalog
import com.example.data.model.GameMode
import com.example.data.model.OperatorRole
import com.example.data.model.SupplyStatus
import com.example.data.model.TacticalBriefing
import com.example.data.model.ThreatLevel
import com.example.ui.TacticalUiState
import com.example.ui.theme.TacAmber
import com.example.ui.theme.TacAmberContainer
import com.example.ui.theme.TacArmorElevated
import com.example.ui.theme.TacArmorPanel
import com.example.ui.theme.TacCrimson
import com.example.ui.theme.TacCrimsonContainer
import com.example.ui.theme.TacCyan
import com.example.ui.theme.TacCyanContainer
import com.example.ui.theme.TacEmerald
import com.example.ui.theme.TacEmeraldContainer
import com.example.ui.theme.TacGridBorder
import com.example.ui.theme.TacObsidian
import com.example.ui.theme.TacTextMuted
import com.example.ui.theme.TacTextPrimary
import com.example.ui.theme.TacTextSecondary
import com.example.voice.VoiceListenState

@Composable
fun CommandCenterScreen(
    uiState: TacticalUiState,
    onSelectMode: (GameMode) -> Unit,
    onSelectMap: (com.example.data.model.TacticalMap) -> Unit,
    onSelectOperator: (OperatorRole) -> Unit,
    onCycleSquadAlive: () -> Unit,
    onCycleSupplyStatus: () -> Unit,
    onCycleLootTier: () -> Unit,
    onUpdateIntelInput: (String) -> Unit,
    onSubmitIntel: () -> Unit,
    onQuickIntelPreset: (String) -> Unit,
    onStartVoice: () -> Unit,
    onStopVoice: () -> Unit,
    onClearVoiceError: () -> Unit,
    onToggleAutoVoice: () -> Unit,
    onToggleOfflineMode: () -> Unit,
    onSwitchToOfflineAndRetry: () -> Unit,
    onSpeakBriefing: (TacticalBriefing) -> Unit,
    onStopSpeaking: () -> Unit,
    onNavigateToMap: () -> Unit,
    onOpenLineups: () -> Unit,
    onOpenRecommendedLineup: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showPermissionDeniedNote by remember { mutableStateOf(false) }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showPermissionDeniedNote = false
            onStartVoice()
        } else {
            showPermissionDeniedNote = true
        }
    }

    val onMicClicked: () -> Unit = {
        if (uiState.voiceListenState is VoiceListenState.Listening) {
            onStopVoice()
        } else {
            val hasPerm = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPerm) {
                showPermissionDeniedNote = false
                onStartVoice()
            } else {
                audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TacObsidian),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Hero Tactical Command Header
            item {
                TacticalHeroHeader(
                    uiState = uiState,
                    onSelectMode = onSelectMode,
                    onSelectMap = onSelectMap,
                    onSelectOperator = onSelectOperator,
                    onToggleAutoVoice = onToggleAutoVoice
                )
            }

            // 1.5 Primary Feature Entry: Dam / Space City Operator Gadget Lineups
            item {
                LineupQuickEntryBanner(
                    mapName = uiState.currentMap.name,
                    operatorName = uiState.context.operator.displayName,
                    onClick = onOpenLineups
                )
            }

            // 2. Squad & Battlefield Telemetry Strip
            item {
                SquadTelemetryStrip(
                    uiState = uiState,
                    onCycleSquadAlive = onCycleSquadAlive,
                    onCycleSupplyStatus = onCycleSupplyStatus,
                    onCycleLootTier = onCycleLootTier,
                    onNavigateToMap = onNavigateToMap
                )
            }

            // 3. Voice Command & Intel Input Dock
            item {
                VoiceCommandDock(
                    uiState = uiState,
                    showPermissionDeniedNote = showPermissionDeniedNote,
                    onMicClick = onMicClicked,
                    onUpdateIntelInput = onUpdateIntelInput,
                    onSubmitIntel = onSubmitIntel,
                    onClearVoiceError = onClearVoiceError
                )
            }

            // 4. Quick Battlefield Callout Presets
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "高频战况一键报点",
                        style = MaterialTheme.typography.labelMedium,
                        color = TacTextSecondary
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(DeltaForceCatalog.quickIntelPresets) { index, preset ->
                            AssistChip(
                                onClick = { onQuickIntelPreset(preset) },
                                label = {
                                    Text(
                                        text = preset,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = TacArmorPanel,
                                    labelColor = TacTextPrimary
                                ),
                                border = BorderStroke(1.dp, TacGridBorder),
                                modifier = Modifier
                                    .widthIn(max = 260.dp)
                                    .heightIn(min = 48.dp)
                                    .testTag("quick_intel_chip_$index")
                            )
                        }
                    }
                }
            }

            // 5. Engine Mode & Connectivity Banner
            item {
                EngineModeBanner(
                    isFirebaseAvailable = uiState.isFirebaseAvailable,
                    isDeviceOnline = uiState.isDeviceOnline,
                    preferOfflineMode = uiState.preferOfflineMode,
                    isUsingOfflineEngine = uiState.isUsingOfflineEngine,
                    onToggleOfflineMode = onToggleOfflineMode
                )
            }

            // 6. Live Analysis State & Tactical Briefing Output
            item {
                when (val state = uiState.analysisState) {
                    is TacticalAnalysisResult.Analyzing -> {
                        AnalyzingCard(statusText = state.partialStatus)
                    }
                    is TacticalAnalysisResult.Error -> {
                        ErrorAlertCard(
                            message = state.message,
                            onSwitchToOfflineAndRetry = onSwitchToOfflineAndRetry
                        )
                    }
                    else -> Unit
                }

                val briefing = uiState.latestBriefing
                if (briefing != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    TacticalBriefingCard(
                        briefing = briefing,
                        isSpeaking = uiState.isSpeaking,
                        onSpeakClick = {
                            if (uiState.isSpeaking) onStopSpeaking() else onSpeakBriefing(briefing)
                        },
                        onOpenRecommendedLineup = onOpenRecommendedLineup
                    )
                } else if (uiState.analysisState is TacticalAnalysisResult.Idle) {
                    EmptyCommandOnboardingCard()
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun TacticalHeroHeader(
    uiState: TacticalUiState,
    onSelectMode: (GameMode) -> Unit,
    onSelectMap: (com.example.data.model.TacticalMap) -> Unit,
    onSelectOperator: (OperatorRole) -> Unit,
    onToggleAutoVoice: () -> Unit
) {
    var mapMenuExpanded by remember { mutableStateOf(false) }
    var opMenuExpanded by remember { mutableStateOf(false) }

    Card(
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, TacGridBorder),
        colors = CardDefaults.cardColors(containerColor = TacArmorPanel),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_tactical_hud_banner_1796689884463),
                contentDescription = stringResource(R.string.cd_tactical_banner),
                contentScale = ContentScale.Crop,
                alpha = 0.28f,
                modifier = Modifier
                    .matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                TacObsidian.copy(alpha = 0.55f),
                                TacArmorPanel.copy(alpha = 0.92f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(TacEmerald)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "DELTA FORCE // 战术指挥终端",
                                style = MaterialTheme.typography.labelMedium,
                                color = TacEmerald
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "三角洲行动实时指挥",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TacTextPrimary
                        )
                    }

                    FilledIconButton(
                        onClick = onToggleAutoVoice,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = if (uiState.autoVoiceBroadcast) TacEmeraldContainer else TacArmorElevated,
                            contentColor = if (uiState.autoVoiceBroadcast) TacEmerald else TacTextMuted
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("toggle_auto_tts_button")
                    ) {
                        Icon(
                            imageVector = if (uiState.autoVoiceBroadcast) {
                                Icons.AutoMirrored.Filled.VolumeUp
                            } else {
                                Icons.AutoMirrored.Filled.VolumeOff
                            },
                            contentDescription = stringResource(R.string.cd_tts_toggle)
                        )
                    }
                }

                // Mode Switcher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GameMode.entries.forEach { mode ->
                        val selected = uiState.context.mode == mode
                        Surface(
                            onClick = { onSelectMode(mode) },
                            shape = MaterialTheme.shapes.small,
                            color = if (selected) TacEmeraldContainer else TacObsidian.copy(alpha = 0.7f),
                            border = BorderStroke(
                                1.dp,
                                if (selected) TacEmerald else TacGridBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("mode_chip_${mode.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = mode.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) TacEmerald else TacTextPrimary
                                )
                                Text(
                                    text = mode.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TacTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Map & Operator Selectors
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Map dropdown
                    Box(modifier = Modifier.weight(1f)) {
                        Surface(
                            onClick = { mapMenuExpanded = true },
                            shape = MaterialTheme.shapes.small,
                            color = TacArmorElevated.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, TacGridBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("map_selector_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Explore,
                                    contentDescription = null,
                                    tint = TacCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("战区地图", style = MaterialTheme.typography.labelSmall, color = TacTextMuted)
                                    Text(
                                        uiState.currentMap.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TacTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        DropdownMenu(
                            expanded = mapMenuExpanded,
                            onDismissRequest = { mapMenuExpanded = false },
                            modifier = Modifier.background(TacArmorElevated)
                        ) {
                            DeltaForceCatalog.mapsForMode(uiState.context.mode).forEach { map ->
                                DropdownMenuItem(
                                    text = {
                                        Text(map.name, color = TacTextPrimary)
                                    },
                                    onClick = {
                                        onSelectMap(map)
                                        mapMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Operator dropdown
                    Box(modifier = Modifier.weight(1f)) {
                        Surface(
                            onClick = { opMenuExpanded = true },
                            shape = MaterialTheme.shapes.small,
                            color = TacArmorElevated.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, TacGridBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("operator_selector_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = TacAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        "干员 (${uiState.context.operator.roleClass})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TacTextMuted
                                    )
                                    Text(
                                        uiState.context.operator.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TacTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        DropdownMenu(
                            expanded = opMenuExpanded,
                            onDismissRequest = { opMenuExpanded = false },
                            modifier = Modifier.background(TacArmorElevated)
                        ) {
                            OperatorRole.entries.forEach { op ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text("${op.displayName} · ${op.roleClass}", color = TacTextPrimary)
                                            Text(
                                                op.tacticalTrait,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TacTextSecondary
                                            )
                                        }
                                    },
                                    onClick = {
                                        onSelectOperator(op)
                                        opMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SquadTelemetryStrip(
    uiState: TacticalUiState,
    onCycleSquadAlive: () -> Unit,
    onCycleSupplyStatus: () -> Unit,
    onCycleLootTier: () -> Unit,
    onNavigateToMap: () -> Unit
) {
    val ctx = uiState.context
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TelemetryPill(
            label = "存活人数",
            value = "${ctx.squadAlive}/3",
            accentColor = if (ctx.squadAlive < 3) TacAmber else TacEmerald,
            onClick = onCycleSquadAlive,
            testTag = "squad_alive_pill"
        )
        TelemetryPill(
            label = "护甲/补给",
            value = ctx.supplyStatus.label,
            accentColor = when (ctx.supplyStatus) {
                SupplyStatus.OPTIMAL -> TacEmerald
                SupplyStatus.LOW_MEDS -> TacAmber
                SupplyStatus.CRITICAL -> TacCrimson
            },
            onClick = onCycleSupplyStatus,
            testTag = "supply_status_pill"
        )
        if (ctx.mode == GameMode.HAZARD_OPS) {
            TelemetryPill(
                label = "背包价值",
                value = ctx.lootTier,
                accentColor = if (ctx.lootTier.contains("大红") || ctx.lootTier.contains("满包")) TacAmber else TacCyan,
                onClick = onCycleLootTier,
                testTag = "loot_tier_pill"
            )
        }
        TelemetryPill(
            label = "点位标记",
            value = buildString {
                append(ctx.teamSector?.code ?: "未标")
                append(" → ")
                append(ctx.enemySector?.code ?: "无敌情")
            },
            accentColor = if (ctx.enemySector != null) TacCrimson else TacCyan,
            onClick = onNavigateToMap,
            testTag = "sector_link_pill"
        )
    }
}

@Composable
private fun TelemetryPill(
    label: String,
    value: String,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = TacArmorPanel,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TacTextMuted)
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = accentColor
            )
        }
    }
}

@Composable
private fun VoiceCommandDock(
    uiState: TacticalUiState,
    showPermissionDeniedNote: Boolean,
    onMicClick: () -> Unit,
    onUpdateIntelInput: (String) -> Unit,
    onSubmitIntel: () -> Unit,
    onClearVoiceError: () -> Unit
) {
    val isListening = uiState.voiceListenState is VoiceListenState.Listening
    val infiniteTransition = rememberInfiniteTransition(label = "mic_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isListening) 1.09f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = TacArmorPanel),
        border = BorderStroke(
            1.dp,
            if (isListening) TacCrimson else TacGridBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Big ergonomic Voice Input Button
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(68.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(
                            if (isListening) TacCrimson else TacEmerald
                        )
                        .clickable(onClick = onMicClick)
                        .testTag("voice_mic_button")
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = stringResource(R.string.cd_voice_mic),
                        tint = TacObsidian,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isListening) "正在监听战场语音..." else "点击麦克风 · 语音实时报点",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isListening) TacCrimson else TacEmerald
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    val subText = when (val vs = uiState.voiceListenState) {
                        is VoiceListenState.Listening -> vs.partialText.ifBlank { "请口述敌方位置、人数、干员或状态..." }
                        is VoiceListenState.Error -> vs.message
                        VoiceListenState.Idle -> {
                            if (uiState.isSpeechServiceAvailable) {
                                "说出场上情况（如：行政楼东侧2人脚步，对面红狼开大），松手自动分析"
                            } else {
                                "当前环境无系统语音识别，请使用下方文本框或上方快捷报点"
                            }
                        }
                    }
                    Text(
                        text = subText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (uiState.voiceListenState is VoiceListenState.Error) TacAmber else TacTextSecondary
                    )
                }
            }

            if (isListening) {
                val rms = (uiState.voiceListenState as VoiceListenState.Listening).rmsLevel
                LinearProgressIndicator(
                    progress = { rms },
                    color = TacCrimson,
                    trackColor = TacArmorElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
            }

            AnimatedVisibility(visible = showPermissionDeniedNote) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TacAmberContainer, MaterialTheme.shapes.small)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = TacAmber, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "麦克风权限被拒绝，暂无法语音输入。您仍可使用下方文字输入或快捷报点。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TacTextPrimary
                    )
                }
            }

            if (uiState.voiceListenState is VoiceListenState.Error) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    AssistChip(
                        onClick = onClearVoiceError,
                        label = { Text("收起提示") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            // Text Fallback / Edit Field
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = uiState.intelInput,
                    onValueChange = onUpdateIntelInput,
                    placeholder = {
                        Text(
                            "输入或修正战场情报（例：变电站被架狙，队友倒了）",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TacTextMuted
                        )
                    },
                    singleLine = false,
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSubmitIntel() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TacEmerald,
                        unfocusedBorderColor = TacGridBorder,
                        focusedTextColor = TacTextPrimary,
                        unfocusedTextColor = TacTextPrimary,
                        focusedContainerColor = TacObsidian.copy(alpha = 0.7f),
                        unfocusedContainerColor = TacObsidian.copy(alpha = 0.7f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("intel_input_field")
                )

                FilledIconButton(
                    onClick = onSubmitIntel,
                    enabled = uiState.intelInput.isNotBlank(),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = TacEmerald,
                        contentColor = TacObsidian,
                        disabledContainerColor = TacArmorElevated,
                        disabledContentColor = TacTextMuted
                    ),
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("send_intel_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.cd_send_intel)
                    )
                }
            }
        }
    }
}

@Composable
private fun EngineModeBanner(
    isFirebaseAvailable: Boolean,
    isDeviceOnline: Boolean,
    preferOfflineMode: Boolean,
    isUsingOfflineEngine: Boolean,
    onToggleOfflineMode: () -> Unit
) {
    val bgColor = if (isUsingOfflineEngine) TacAmberContainer.copy(alpha = 0.72f) else TacEmeraldContainer.copy(alpha = 0.65f)
    val borderColor = if (isUsingOfflineEngine) TacAmber.copy(alpha = 0.55f) else TacEmerald.copy(alpha = 0.55f)
    val accentColor = if (isUsingOfflineEngine) TacAmber else TacEmerald

    val statusText = when {
        !isFirebaseAvailable -> "本地离线引擎运行中（当前安装包未含 Firebase 配置，可无网直接使用）"
        !isDeviceOnline -> "离线模式（无网络）：已自动切换本地战术引擎 + 离线语音"
        preferOfflineMode -> "离线战术模式（手动锁定）：本地规则引擎运行中，零流量消耗"
        else -> stringResource(R.string.ai_firebase_notice)
    }

    val canToggle = isFirebaseAvailable && isDeviceOnline

    Surface(
        shape = MaterialTheme.shapes.small,
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("engine_mode_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TacTextPrimary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            AssistChip(
                onClick = onToggleOfflineMode,
                enabled = canToggle,
                label = {
                    Text(
                        text = when {
                            !isFirebaseAvailable -> "本地引擎"
                            !isDeviceOnline -> "无网络"
                            preferOfflineMode -> "切回在线"
                            else -> "离线模式"
                        },
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = TacObsidian.copy(alpha = 0.7f),
                    labelColor = accentColor,
                    disabledContainerColor = TacObsidian.copy(alpha = 0.45f),
                    disabledLabelColor = accentColor
                ),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("toggle_offline_mode_button")
            )
        }
    }
}

@Composable
private fun AnalyzingCard(statusText: String) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = TacArmorPanel),
        border = BorderStroke(1.dp, TacEmerald.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(
                color = TacEmerald,
                strokeWidth = 3.dp,
                modifier = Modifier.size(24.dp)
            )
            Column {
                Text("战术推演中...", style = MaterialTheme.typography.titleMedium, color = TacEmerald)
                Text(statusText, style = MaterialTheme.typography.bodyMedium, color = TacTextSecondary)
            }
        }
    }
}

@Composable
private fun ErrorAlertCard(
    message: String,
    onSwitchToOfflineAndRetry: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = TacCrimsonContainer),
        border = BorderStroke(1.dp, TacCrimson),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = TacCrimson)
                Spacer(modifier = Modifier.width(10.dp))
                Text(message, style = MaterialTheme.typography.bodyMedium, color = TacTextPrimary)
            }
            Button(
                onClick = onSwitchToOfflineAndRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = TacAmber,
                    contentColor = TacObsidian
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("fallback_local_engine_button")
            ) {
                Text("立即切换本地离线战术引擎重试", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun LineupQuickEntryBanner(
    mapName: String,
    operatorName: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = TacCyanContainer.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, TacCyan.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag("open_lineups_banner_button")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(TacCyan.copy(alpha = 0.18f))
            ) {
                Icon(
                    imageVector = Icons.Default.GpsFixed,
                    contentDescription = null,
                    tint = TacCyan,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "大坝 / 航天 · 全角色区域道具描点攻略大全",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TacTextPrimary
                )
                Text(
                    text = "已定位 $mapName · $operatorName 专属站位与仰角瞄点",
                    style = MaterialTheme.typography.labelSmall,
                    color = TacCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "进入道具描点攻略",
                tint = TacCyan,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun TacticalBriefingCard(
    briefing: TacticalBriefing,
    isSpeaking: Boolean,
    onSpeakClick: () -> Unit,
    onOpenRecommendedLineup: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var showDetails by remember(briefing.id) { mutableStateOf(false) }
    val matchedLineup = remember(briefing.recommendedLineupId) {
        LineupGuideCatalog.findById(briefing.recommendedLineupId)
    }

    val threatColor = when (briefing.threatLevel) {
        ThreatLevel.LOW -> TacEmerald
        ThreatLevel.ELEVATED -> TacCyan
        ThreatLevel.HIGH -> TacAmber
        ThreatLevel.CRITICAL -> TacCrimson
    }
    val threatBg = when (briefing.threatLevel) {
        ThreatLevel.LOW -> TacEmeraldContainer
        ThreatLevel.ELEVATED -> TacCyanContainer
        ThreatLevel.HIGH -> TacAmberContainer
        ThreatLevel.CRITICAL -> TacCrimsonContainer
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = TacArmorPanel),
        border = BorderStroke(1.dp, threatColor.copy(alpha = 0.8f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("tactical_briefing_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Threat Banner + Engine Badge + Replay TTS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(threatBg, RoundedCornerShape(6.dp))
                            .border(1.dp, threatColor, RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = threatColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${briefing.threatLevel.code} · ${briefing.threatLevel.label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = threatColor
                        )
                    }

                    Text(
                        text = if (briefing.isOfflineEngine) "本地引擎" else "Gemini推演",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (briefing.isOfflineEngine) TacAmber else TacEmerald
                    )
                }

                IconButton(
                    onClick = onSpeakClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("replay_briefing_voice_button")
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Default.Stop else Icons.Default.GraphicEq,
                        contentDescription = stringResource(R.string.cd_replay_voice),
                        tint = if (isSpeaking) TacCrimson else TacEmerald
                    )
                }
            }

            // Decisive Hero Order: Next Immediate Action
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = threatBg.copy(alpha = 0.65f),
                border = BorderStroke(1.5.dp, threatColor.copy(alpha = 0.75f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "下一步立刻执行",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = threatColor
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = briefing.primaryCommand,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = TacTextPrimary
                    )
                }
            }

            // Ultra-short 2 Action Steps
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                briefing.actionSteps.take(2).forEach { step ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = TacObsidian.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = step,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = TacTextPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            // Optional Direct Gadget Lineup Shortcut
            if (matchedLineup != null && onOpenRecommendedLineup != null) {
                Surface(
                    onClick = { onOpenRecommendedLineup(matchedLineup.id) },
                    shape = MaterialTheme.shapes.small,
                    color = TacCyanContainer.copy(alpha = 0.75f),
                    border = BorderStroke(1.dp, TacCyan.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("open_recommended_lineup_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.GpsFixed,
                            contentDescription = null,
                            tint = TacCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "推荐道具描点：${matchedLineup.sectorName} · ${matchedLineup.gadgetName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TacCyan
                            )
                            Text(
                                text = matchedLineup.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = TacTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "查看描点教学",
                            tint = TacCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Collapsible Detailed Rationale (Hidden by default to reduce reading load)
            Surface(
                onClick = { showDetails = !showDetails },
                shape = MaterialTheme.shapes.small,
                color = TacArmorElevated.copy(alpha = 0.6f),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("toggle_briefing_details_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (showDetails) "收起战况说明与干员协同" else "展开战况说明（转点 / 技能 / 原始情报）",
                        style = MaterialTheme.typography.labelMedium,
                        color = TacTextSecondary
                    )
                    Icon(
                        imageVector = if (showDetails) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = TacTextSecondary
                    )
                }
            }

            AnimatedVisibility(visible = showDetails) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = TacObsidian.copy(alpha = 0.75f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "情报输入 (${briefing.mapName} · ${briefing.operatorName})：${briefing.rawIntel}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TacTextSecondary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    BriefingSection(
                        title = "战场态势判断",
                        body = briefing.situationAssessment,
                        accent = TacCyan
                    )

                    BriefingSection(
                        title = "转点与撤离",
                        body = briefing.movementAdvice,
                        accent = TacAmber
                    )

                    BriefingSection(
                        title = "技能使用细节",
                        body = briefing.operatorSynergy,
                        accent = TacEmerald
                    )
                }
            }
        }
    }
}

@Composable
private fun BriefingSection(
    title: String,
    body: String,
    accent: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = accent)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = TacTextPrimary)
    }
}

@Composable
private fun EmptyCommandOnboardingCard() {
    OutlinedCard(
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, TacGridBorder),
        colors = CardDefaults.outlinedCardColors(containerColor = TacArmorPanel.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Radar,
                contentDescription = null,
                tint = TacEmerald,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = "战术指挥系统待命",
                style = MaterialTheme.typography.titleMedium,
                color = TacTextPrimary
            )
            Text(
                text = "进入对局后选择当前地图与干员，点击上方麦克风口述听到的脚步、枪声或队友状态，或直接点击“高频战况一键报点”获取实时战术建议。",
                style = MaterialTheme.typography.bodyMedium,
                color = TacTextSecondary
            )
        }
    }
}
