package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.DeltaForceCatalog
import com.example.data.catalog.LineupGuideCatalog
import com.example.data.model.GadgetLineup
import com.example.data.model.TacticalSector
import com.example.ui.LineupUiState
import com.example.ui.components.TacticalRadarCanvas
import com.example.ui.theme.TacAmber
import com.example.ui.theme.TacAmberContainer
import com.example.ui.theme.TacArmorElevated
import com.example.ui.theme.TacArmorPanel
import com.example.ui.theme.TacCyan
import com.example.ui.theme.TacEmerald
import com.example.ui.theme.TacEmeraldContainer
import com.example.ui.theme.TacGridBorder
import com.example.ui.theme.TacObsidian
import com.example.ui.theme.TacTextPrimary
import com.example.ui.theme.TacTextSecondary

@Composable
fun MapSectorExplorerScreen(
    uiState: LineupUiState,
    onSelectMap: (String) -> Unit,
    onFocusSector: (TacticalSector) -> Unit,
    onOpenLineupDetail: (GadgetLineup) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentMap = uiState.currentMap
    val focusedSector = remember(currentMap, uiState.focusedMapSectorId) {
        currentMap.sectors.firstOrNull { it.id == uiState.focusedMapSectorId }
            ?: currentMap.sectors.firstOrNull()
    }
    val countsBySector = remember(currentMap.id) {
        currentMap.sectors.associate { sector ->
            sector.id to LineupGuideCatalog.countForSector(currentMap.id, sector.id)
        }
    }
    val sectorLineups = remember(currentMap.id, focusedSector?.id) {
        if (focusedSector == null) emptyList()
        else LineupGuideCatalog.lineupsForSector(currentMap.id, focusedSector.id)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TacObsidian),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 700.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "${currentMap.name} · 区域描点雷达图",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TacTextPrimary
                    )
                    Text(
                        text = "点击雷达图上的地标节点（圆圈数字为该区收录点位数），即可直达对应描点攻略",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TacTextSecondary
                    )
                }
            }

            // Map Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DeltaForceCatalog.maps, key = { it.id }) { map ->
                        val selected = currentMap.id == map.id
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectMap(map.id) },
                            label = { Text(map.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TacEmeraldContainer,
                                selectedLabelColor = TacEmerald,
                                containerColor = TacArmorPanel,
                                labelColor = TacTextPrimary
                            ),
                            border = BorderStroke(1.dp, if (selected) TacEmerald else TacGridBorder),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("explorer_map_chip_${map.id}")
                        )
                    }
                }
            }

            // Interactive Lineup Radar Canvas
            item {
                TacticalRadarCanvas(
                    map = currentMap,
                    focusedSector = focusedSector,
                    lineupCountsBySector = countsBySector,
                    onSectorClick = onFocusSector
                )
            }

            // Focused Sector Notes
            focusedSector?.let { sector ->
                item {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = TacArmorElevated),
                        border = BorderStroke(1.dp, TacCyan.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "[${sector.code}] ${sector.name}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TacCyan
                                )
                                Text(
                                    text = if (sector.isExtraction) "撤离点 · ${sectorLineups.size}个描点" else "${sector.riskLevel.label} · ${sectorLineups.size}个描点",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (sector.isExtraction) TacEmerald else TacAmber
                                )
                            }
                            Text(
                                text = sector.calloutNote,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TacTextPrimary
                            )
                        }
                    }
                }
            }

            // Lineups available inside focused sector
            item {
                Text(
                    text = "${focusedSector?.name ?: "当前区域"} 收录干员描点 (${sectorLineups.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = TacEmerald
                )
            }

            if (sectorLineups.isEmpty()) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.small,
                        colors = CardDefaults.cardColors(containerColor = TacArmorPanel),
                        border = BorderStroke(1.dp, TacGridBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "该地标暂无单独收录点位，可点击雷达其他带数字圆点查看攻略。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TacTextSecondary,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            } else {
                items(sectorLineups, key = { it.id }) { lineup ->
                    Surface(
                        onClick = { onOpenLineupDetail(lineup) },
                        shape = MaterialTheme.shapes.medium,
                        color = TacArmorPanel,
                        border = BorderStroke(1.dp, TacGridBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("sector_lineup_jump_${lineup.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.GpsFixed,
                                contentDescription = null,
                                tint = TacEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "${lineup.operator.displayName}·${lineup.gadgetName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TacAmber,
                                        modifier = Modifier
                                            .background(TacAmberContainer, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                    Text(
                                        text = "${lineup.elevationDeg}° · ${lineup.powerLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TacCyan
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = lineup.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TacTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "描点：${lineup.aimCue}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TacTextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "打开详情步骤",
                                tint = TacEmerald
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}
