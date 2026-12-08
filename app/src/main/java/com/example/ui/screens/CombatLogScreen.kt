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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.TacticalBriefing
import com.example.data.model.ThreatLevel
import com.example.ui.theme.TacAmber
import com.example.ui.theme.TacArmorPanel
import com.example.ui.theme.TacCrimson
import com.example.ui.theme.TacCyan
import com.example.ui.theme.TacEmerald
import com.example.ui.theme.TacGridBorder
import com.example.ui.theme.TacObsidian
import com.example.ui.theme.TacTextMuted
import com.example.ui.theme.TacTextPrimary
import com.example.ui.theme.TacTextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CombatLogScreen(
    logs: List<TacticalBriefing>,
    isSpeaking: Boolean,
    onSpeakBriefing: (TacticalBriefing) -> Unit,
    onStopSpeaking: () -> Unit,
    onClearLogs: () -> Unit,
    modifier: Modifier = Modifier
) {
    val timeFormat = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    var expandedId by remember { mutableStateOf<String?>(null) }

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "战局指挥日志",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TacTextPrimary
                        )
                        Text(
                            text = "本地存储最近 ${logs.size} 条战场态势与指令",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TacTextSecondary
                        )
                    }
                    if (logs.isNotEmpty()) {
                        IconButton(
                            onClick = onClearLogs,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("clear_logs_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = stringResource(R.string.cd_clear_logs),
                                tint = TacCrimson
                            )
                        }
                    }
                }
            }

            if (logs.isEmpty()) {
                item {
                    OutlinedCard(
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, TacGridBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = TacTextMuted,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "暂无战局指挥记录",
                                style = MaterialTheme.typography.titleMedium,
                                color = TacTextPrimary
                            )
                            Text(
                                text = "在“战术指挥”页面通过语音或快捷报点生成战术建议后，记录会自动保存在本地。",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TacTextSecondary
                            )
                        }
                    }
                }
            } else {
                items(logs, key = { it.id }) { briefing ->
                    val isExpanded = expandedId == briefing.id
                    val threatColor = when (briefing.threatLevel) {
                        ThreatLevel.LOW -> TacEmerald
                        ThreatLevel.ELEVATED -> TacCyan
                        ThreatLevel.HIGH -> TacAmber
                        ThreatLevel.CRITICAL -> TacCrimson
                    }

                    if (isExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                onClick = { expandedId = null },
                                shape = MaterialTheme.shapes.small,
                                color = TacArmorPanel,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${timeFormat.format(Date(briefing.timestampMs))} · ${briefing.mapName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = threatColor
                                    )
                                    Text("点击收起", style = MaterialTheme.typography.labelSmall, color = TacTextMuted)
                                }
                            }
                            TacticalBriefingCard(
                                briefing = briefing,
                                isSpeaking = isSpeaking,
                                onSpeakClick = {
                                    if (isSpeaking) onStopSpeaking() else onSpeakBriefing(briefing)
                                }
                            )
                        }
                    } else {
                        Surface(
                            onClick = { expandedId = briefing.id },
                            shape = MaterialTheme.shapes.medium,
                            color = TacArmorPanel,
                            border = BorderStroke(1.dp, TacGridBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("log_item_${briefing.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${briefing.mapName} · ${briefing.operatorName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = threatColor
                                    )
                                    Text(
                                        text = timeFormat.format(Date(briefing.timestampMs)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TacTextMuted
                                    )
                                }
                                Text(
                                    text = briefing.primaryCommand,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TacTextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "情报：${briefing.rawIntel}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TacTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
