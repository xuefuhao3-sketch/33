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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.TacticalSector
import com.example.data.model.ThreatLevel
import com.example.ui.TacticalUiState
import com.example.ui.components.TacticalRadarCanvas
import com.example.ui.theme.TacAmber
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
import com.example.ui.theme.TacTextPrimary
import com.example.ui.theme.TacTextSecondary

@Composable
fun TacticalMapScreen(
    uiState: TacticalUiState,
    onSetTeamSector: (TacticalSector) -> Unit,
    onSetEnemySector: (TacticalSector) -> Unit,
    onAnalyzeSector: (TacticalSector, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var markAsEnemy by remember { mutableStateOf(true) }
    var focusedSector by remember(uiState.currentMap.id) {
        mutableStateOf(uiState.currentMap.sectors.firstOrNull())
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
                        text = "${uiState.currentMap.name} · 战术点位雷达",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TacTextPrimary
                    )
                    Text(
                        text = uiState.currentMap.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TacTextSecondary
                    )
                }
            }

            // Marking mode toggle
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = { markAsEnemy = false },
                        shape = MaterialTheme.shapes.small,
                        color = if (!markAsEnemy) TacCyanContainer else TacArmorPanel,
                        border = BorderStroke(1.dp, if (!markAsEnemy) TacCyan else TacGridBorder),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("mark_team_mode_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.MyLocation, contentDescription = null, tint = TacCyan)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("标定我方位置", color = TacTextPrimary, style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    Surface(
                        onClick = { markAsEnemy = true },
                        shape = MaterialTheme.shapes.small,
                        color = if (markAsEnemy) TacCrimsonContainer else TacArmorPanel,
                        border = BorderStroke(1.dp, if (markAsEnemy) TacCrimson else TacGridBorder),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("mark_enemy_mode_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = TacCrimson)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("标定敌情方位", color = TacTextPrimary, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }

            // Interactive Radar Canvas
            item {
                TacticalRadarCanvas(
                    map = uiState.currentMap,
                    teamSector = uiState.context.teamSector,
                    enemySector = uiState.context.enemySector,
                    onSectorClick = { sector ->
                        focusedSector = sector
                        if (markAsEnemy) {
                            onSetEnemySector(sector)
                        } else {
                            onSetTeamSector(sector)
                        }
                    }
                )
            }

            // Selected sector detail & quick dispatch
            focusedSector?.let { sector ->
                item {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = TacArmorElevated),
                        border = BorderStroke(1.dp, TacEmerald.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "[${sector.code}] ${sector.name}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TacTextPrimary
                                )
                                Text(
                                    text = if (sector.isExtraction) "撤离区" else sector.riskLevel.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (sector.isExtraction) TacEmerald else TacAmber
                                )
                            }
                            Text(
                                text = sector.calloutNote,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TacTextSecondary
                            )
                            Button(
                                onClick = { onAnalyzeSector(sector, markAsEnemy) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = TacEmerald,
                                    contentColor = TacObsidian
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("analyze_sector_button")
                            ) {
                                Icon(Icons.Default.Flag, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (markAsEnemy) "报告此区域敌情并生成战术" else "分析此点位推进/撤离路线",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }
            }

            // Sector Directory
            item {
                Text(
                    text = "区域点位情报速查",
                    style = MaterialTheme.typography.labelMedium,
                    color = TacTextSecondary
                )
            }

            items(uiState.currentMap.sectors, key = { it.id }) { sector ->
                val isTeam = uiState.context.teamSector?.id == sector.id
                val isEnemy = uiState.context.enemySector?.id == sector.id
                Card(
                    onClick = {
                        focusedSector = sector
                        if (markAsEnemy) onSetEnemySector(sector) else onSetTeamSector(sector)
                    },
                    shape = MaterialTheme.shapes.small,
                    colors = CardDefaults.cardColors(containerColor = TacArmorPanel),
                    border = BorderStroke(
                        1.dp,
                        when {
                            isEnemy -> TacCrimson
                            isTeam -> TacCyan
                            else -> TacGridBorder
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sector_card_${sector.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${sector.code} · ${sector.name}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TacTextPrimary
                                )
                                if (sector.isExtraction) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "撤离点",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TacEmerald,
                                        modifier = Modifier
                                            .background(TacEmeraldContainer, MaterialTheme.shapes.extraSmall)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = sector.calloutNote,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TacTextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
