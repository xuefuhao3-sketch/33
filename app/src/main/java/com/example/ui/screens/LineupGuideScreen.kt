package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.DeltaForceCatalog
import com.example.data.catalog.LineupGuideCatalog
import com.example.data.model.GadgetLineup
import com.example.data.model.LineupPurpose
import com.example.data.model.OperatorRole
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
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LineupGuideScreen(
    activeMapId: String,
    activeOperator: OperatorRole,
    highlightedLineupId: String?,
    onSpeakCue: (String) -> Unit,
    onApplyLineupToCommand: (GadgetLineup) -> Unit,
    modifier: Modifier = Modifier
) {
    val supportedMapIds = remember { listOf("zero_dam", "space_city", "layali_grove", "brakkesh") }
    val lineupMaps = remember { supportedMapIds.mapNotNull { id -> DeltaForceCatalog.maps.firstOrNull { it.id == id } } }

    var selectedMapId by remember {
        mutableStateOf(
            if (activeMapId in supportedMapIds) activeMapId else "zero_dam"
        )
    }
    var selectedSectorName by remember { mutableStateOf<String?>(null) }
    var selectedOperator by remember { mutableStateOf<OperatorRole?>(null) }
    var selectedPurpose by remember { mutableStateOf<LineupPurpose?>(null) }
    var expandedId by remember { mutableStateOf<String?>(highlightedLineupId) }

    LaunchedEffect(highlightedLineupId) {
        val target = LineupGuideCatalog.findById(highlightedLineupId)
        if (target != null) {
            selectedMapId = target.mapId
            selectedSectorName = null
            selectedOperator = null
            selectedPurpose = null
            expandedId = target.id
        }
    }

    val mapLineups = remember(selectedMapId) {
        LineupGuideCatalog.lineupsForMap(selectedMapId)
    }
    val sectorNames = remember(mapLineups) {
        mapLineups.map { it.sectorName }.distinct()
    }
    val filteredLineups = remember(mapLineups, selectedSectorName, selectedOperator, selectedPurpose) {
        mapLineups.filter { item ->
            (selectedSectorName == null || item.sectorName == selectedSectorName) &&
                (selectedOperator == null || item.operator == selectedOperator) &&
                (selectedPurpose == null || item.purpose == selectedPurpose)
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
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "区域道具描点攻略大全",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TacTextPrimary
                    )
                    Text(
                        text = "覆盖零号大坝、航天基地等关键战区各干员精准站位与准星参照物",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TacTextSecondary
                    )
                }
            }

            // 1. Map Selector
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(lineupMaps, key = { it.id }) { map ->
                        val selected = selectedMapId == map.id
                        val count = LineupGuideCatalog.lineupsForMap(map.id).size
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedMapId = map.id
                                selectedSectorName = null
                            },
                            label = { Text("${map.name} ($count)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TacEmeraldContainer,
                                selectedLabelColor = TacEmerald,
                                containerColor = TacArmorPanel,
                                labelColor = TacTextPrimary
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (selected) TacEmerald else TacGridBorder
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("lineup_map_chip_${map.id}")
                        )
                    }
                }
            }

            // 2. Sector Filter
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedSectorName == null,
                            onClick = { selectedSectorName = null },
                            label = { Text("全部作战区域") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TacCyanContainer,
                                selectedLabelColor = TacCyan,
                                containerColor = TacArmorPanel,
                                labelColor = TacTextSecondary
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                    items(sectorNames) { sector ->
                        val selected = selectedSectorName == sector
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedSectorName = if (selected) null else sector
                            },
                            label = { Text(sector) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TacCyanContainer,
                                selectedLabelColor = TacCyan,
                                containerColor = TacArmorPanel,
                                labelColor = TacTextPrimary
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("lineup_sector_chip_$sector")
                        )
                    }
                }
            }

            // 3. Operator Filter
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedOperator == null,
                            onClick = { selectedOperator = null },
                            label = { Text("全部干员") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TacAmberContainer,
                                selectedLabelColor = TacAmber,
                                containerColor = TacArmorPanel,
                                labelColor = TacTextSecondary
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                    items(OperatorRole.entries) { op ->
                        val selected = selectedOperator == op
                        val isCurrent = op == activeOperator
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedOperator = if (selected) null else op
                            },
                            label = {
                                Text(if (isCurrent) "${op.displayName}(当前)" else op.displayName)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TacAmberContainer,
                                selectedLabelColor = TacAmber,
                                containerColor = TacArmorPanel,
                                labelColor = TacTextPrimary
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("lineup_op_chip_${op.name.lowercase()}")
                        )
                    }
                }
            }

            // 4. Purpose Filter
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedPurpose == null,
                            onClick = { selectedPurpose = null },
                            label = { Text("全部战术用途") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                    items(LineupPurpose.entries) { purpose ->
                        val selected = selectedPurpose == purpose
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedPurpose = if (selected) null else purpose
                            },
                            label = { Text(purpose.label) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            // 5. Lineup Cards
            if (filteredLineups.isEmpty()) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = TacArmorPanel),
                        border = BorderStroke(1.dp, TacGridBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "当前筛选组合暂无描点",
                                style = MaterialTheme.typography.titleMedium,
                                color = TacTextPrimary
                            )
                            OutlinedButton(
                                onClick = {
                                    selectedSectorName = null
                                    selectedOperator = null
                                    selectedPurpose = null
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("重置筛选查看全部点位", color = TacEmerald)
                            }
                        }
                    }
                }
            } else {
                items(filteredLineups, key = { it.id }) { lineup ->
                    val isExpanded = expandedId == lineup.id || filteredLineups.size <= 2
                    LineupCard(
                        lineup = lineup,
                        isExpanded = isExpanded,
                        onToggleExpand = {
                            expandedId = if (expandedId == lineup.id) null else lineup.id
                        },
                        onSpeakCue = {
                            onSpeakCue("${lineup.sectorName}${lineup.operator.displayName}描点：站在${lineup.standPoint}，${lineup.aimCue}")
                        },
                        onApplyToCommand = { onApplyLineupToCommand(lineup) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun LineupCard(
    lineup: GadgetLineup,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onSpeakCue: () -> Unit,
    onApplyToCommand: () -> Unit
) {
    val purposeColor = when (lineup.purpose) {
        LineupPurpose.BREACH -> TacCrimson
        LineupPurpose.RECON -> TacCyan
        LineupPurpose.DENIAL -> TacAmber
        LineupPurpose.SMOKE_EXTRACT -> TacEmerald
    }
    val purposeBg = when (lineup.purpose) {
        LineupPurpose.BREACH -> TacCrimsonContainer
        LineupPurpose.RECON -> TacCyanContainer
        LineupPurpose.DENIAL -> TacAmberContainer
        LineupPurpose.SMOKE_EXTRACT -> TacEmeraldContainer
    }

    Card(
        onClick = onToggleExpand,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = TacArmorPanel),
        border = BorderStroke(
            1.dp,
            if (isExpanded) purposeColor.copy(alpha = 0.75f) else TacGridBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lineup_card_${lineup.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top badges + expand chevron
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    TagBadge(text = lineup.sectorName, color = TacTextPrimary, bg = TacArmorElevated)
                    TagBadge(
                        text = "${lineup.operator.displayName}·${lineup.gadgetName}",
                        color = TacAmber,
                        bg = TacAmberContainer
                    )
                    TagBadge(text = lineup.purpose.label, color = purposeColor, bg = purposeBg)
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = TacTextSecondary
                )
            }

            Text(
                text = lineup.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TacTextPrimary
            )

            // Quick Stand + Aim preview always visible
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = TacCyan,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "站位：${lineup.standPoint}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TacTextPrimary
                )
            }

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Default.GpsFixed,
                    contentDescription = null,
                    tint = TacEmerald,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "描点：${lineup.aimCue}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TacEmerald
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AimingReticleDiagram(
                        elevationDeg = lineup.elevationDeg,
                        powerLabel = lineup.powerLabel,
                        accentColor = purposeColor
                    )

                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = TacObsidian.copy(alpha = 0.72f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "落点效果：${lineup.landingEffect}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TacTextPrimary
                            )
                            Text(
                                text = "出手时机：${lineup.timingTip}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TacAmber
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onSpeakCue,
                            border = BorderStroke(1.dp, TacCyan),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("speak_lineup_${lineup.id}")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                tint = TacCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("语音读描点", color = TacCyan)
                        }

                        Button(
                            onClick = onApplyToCommand,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TacEmerald,
                                contentColor = TacObsidian
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("apply_lineup_${lineup.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("去指挥台实战")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AimingReticleDiagram(
    elevationDeg: Int,
    powerLabel: String,
    accentColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(TacObsidian)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val start = Offset(w * 0.10f, h * 0.78f)
            val target = Offset(w * 0.88f, h * 0.62f)

            // Ground horizon line
            drawLine(
                color = TacGridBorder,
                start = Offset(0f, h * 0.82f),
                end = Offset(w, h * 0.82f),
                strokeWidth = 1.5f
            )

            // Launch angle guide vector
            val angleRad = Math.toRadians(elevationDeg.coerceIn(-25, 65).toDouble())
            val guideLen = w * 0.24f
            val guideEnd = Offset(
                start.x + (guideLen * cos(angleRad)).toFloat(),
                start.y - (guideLen * sin(angleRad)).toFloat()
            )
            drawLine(
                color = TacCyan.copy(alpha = 0.7f),
                start = start,
                end = guideEnd,
                strokeWidth = 2f
            )

            // Trajectory curve
            val peakY = if (elevationDeg > 15) h * 0.10f else if (elevationDeg < 0) h * 0.80f else h * 0.44f
            val path = Path().apply {
                moveTo(start.x, start.y)
                quadraticTo(w * 0.48f, peakY, target.x, target.y)
            }
            drawPath(
                path = path,
                color = accentColor,
                style = Stroke(
                    width = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
                )
            )

            // Stand dot & Target crosshair
            drawCircle(color = TacCyan, radius = 6f, center = start)
            drawCircle(color = accentColor, radius = 9f, center = target, style = Stroke(width = 2.5f))
            drawCircle(color = accentColor, radius = 3.5f, center = target)
        }

        Row(
            modifier = Modifier.align(Alignment.TopEnd),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.CenterFocusStrong,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "仰角 ${elevationDeg}° · $powerLabel",
                style = MaterialTheme.typography.labelSmall,
                color = accentColor
            )
        }
    }
}

@Composable
private fun TagBadge(
    text: String,
    color: Color,
    bg: Color
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = color,
        modifier = Modifier
            .background(bg, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 3.dp)
    )
}
