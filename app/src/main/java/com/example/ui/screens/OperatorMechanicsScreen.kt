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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.DeltaForceCatalog
import com.example.data.catalog.LineupGuideCatalog
import com.example.data.model.OperatorMechanicsGuide
import com.example.data.model.OperatorRole
import com.example.data.model.ThrowableRule
import com.example.ui.theme.TacAmber
import com.example.ui.theme.TacAmberContainer
import com.example.ui.theme.TacArmorElevated
import com.example.ui.theme.TacArmorPanel
import com.example.ui.theme.TacCyan
import com.example.ui.theme.TacCyanContainer
import com.example.ui.theme.TacEmerald
import com.example.ui.theme.TacEmeraldContainer
import com.example.ui.theme.TacGridBorder
import com.example.ui.theme.TacObsidian
import com.example.ui.theme.TacTextPrimary
import com.example.ui.theme.TacTextSecondary

@Composable
fun OperatorMechanicsScreen(
    onOpenOperatorLineups: (OperatorRole) -> Unit,
    modifier: Modifier = Modifier
) {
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
                        text = "干员道具机制与投掷铁律",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TacTextPrimary
                    )
                    Text(
                        text = "掌握折射、黄线追踪、F键手爆陷阱与1.5秒掐雷等核心机制，全图通用",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TacTextSecondary
                    )
                }
            }

            // Section 1: Universal Throwable Rules
            item {
                Text(
                    text = "一、全干员通用投掷高阶法则",
                    style = MaterialTheme.typography.titleMedium,
                    color = TacCyan
                )
            }

            items(DeltaForceCatalog.throwableRules, key = { it.id }) { rule ->
                ThrowableRuleCard(rule = rule)
            }

            // Section 2: All 7 Operators Mechanics Encyclopedia
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "二、全7大干员隐藏道具机制解析",
                    style = MaterialTheme.typography.titleMedium,
                    color = TacAmber
                )
            }

            items(DeltaForceCatalog.operatorGuides, key = { it.operator.name }) { guide ->
                val lineupCount = LineupGuideCatalog.lineups.count { it.operator == guide.operator }
                OperatorGuideCard(
                    guide = guide,
                    lineupCount = lineupCount,
                    onViewLineups = { onOpenOperatorLineups(guide.operator) }
                )
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun ThrowableRuleCard(rule: ThrowableRule) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = TacArmorPanel),
        border = BorderStroke(1.dp, TacCyan.copy(alpha = 0.45f)),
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
                    text = rule.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TacTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = rule.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = TacCyan,
                    modifier = Modifier
                        .background(TacCyanContainer, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Text(
                text = rule.ruleSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = TacEmerald
            )
            Text(
                text = rule.practicalDetail,
                style = MaterialTheme.typography.bodyMedium,
                color = TacTextSecondary
            )
        }
    }
}

@Composable
private fun OperatorGuideCard(
    guide: OperatorMechanicsGuide,
    lineupCount: Int,
    onViewLineups: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = TacArmorPanel),
        border = BorderStroke(1.dp, TacGridBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("operator_guide_${guide.operator.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = TacAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${guide.operator.displayName} · ${guide.operator.roleClass}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TacTextPrimary
                    )
                }
                Text(
                    text = "适配：${guide.bestMaps}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TacCyan
                )
            }

            // Core Gadgets
            Surface(
                shape = MaterialTheme.shapes.small,
                color = TacObsidian.copy(alpha = 0.78f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("核心道具清单", style = MaterialTheme.typography.labelMedium, color = TacAmber)
                    guide.coreGadgets.forEach { item ->
                        Text("• $item", style = MaterialTheme.typography.bodyMedium, color = TacTextPrimary)
                    }
                }
            }

            // Hidden / Advanced Mechanics
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("进阶隐藏机制（必背）", style = MaterialTheme.typography.labelMedium, color = TacEmerald)
                guide.hiddenMechanics.forEach { mech ->
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = TacEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(mech, style = MaterialTheme.typography.bodyMedium, color = TacTextPrimary)
                    }
                }
            }

            // Squad Synergy
            Surface(
                shape = MaterialTheme.shapes.small,
                color = TacArmorElevated.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.MilitaryTech,
                        contentDescription = null,
                        tint = TacCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "团队配合链：${guide.squadSynergy}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TacTextSecondary
                    )
                }
            }

            Button(
                onClick = onViewLineups,
                colors = ButtonDefaults.buttonColors(
                    containerColor = TacEmeraldContainer,
                    contentColor = TacEmerald
                ),
                border = BorderStroke(1.dp, TacEmerald.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("jump_operator_lineups_${guide.operator.name.lowercase()}")
            ) {
                Text("查看 ${guide.operator.displayName} 全图描点攻略 ($lineupCount 条)")
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
