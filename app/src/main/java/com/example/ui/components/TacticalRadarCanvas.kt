package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TacticalMap
import com.example.data.model.TacticalSector
import com.example.data.model.ThreatLevel
import com.example.ui.theme.TacAmber
import com.example.ui.theme.TacArmorElevated
import com.example.ui.theme.TacArmorPanel
import com.example.ui.theme.TacCrimson
import com.example.ui.theme.TacCyan
import com.example.ui.theme.TacEmerald
import com.example.ui.theme.TacGridBorder
import com.example.ui.theme.TacObsidian
import com.example.ui.theme.TacTextPrimary
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun TacticalRadarCanvas(
    map: TacticalMap,
    focusedSector: TacticalSector?,
    lineupCountsBySector: Map<String, Int>,
    onSectorClick: (TacticalSector) -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "radar_sweep")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep_angle"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF0E1B24), TacObsidian)
                )
            )
            .border(1.dp, TacGridBorder, RoundedCornerShape(14.dp))
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h / 2f)
            val maxRadius = minOf(w, h) * 0.44f

            val cols = 6
            val rows = 4
            for (i in 1 until cols) {
                val x = w * (i / cols.toFloat())
                drawLine(
                    color = TacGridBorder.copy(alpha = 0.45f),
                    start = Offset(x, 0f),
                    end = Offset(x, h),
                    strokeWidth = 1f
                )
            }
            for (j in 1 until rows) {
                val y = h * (j / rows.toFloat())
                drawLine(
                    color = TacGridBorder.copy(alpha = 0.45f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1f
                )
            }

            val ringStroke = Stroke(
                width = 1.2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
            )
            listOf(0.45f, 0.75f, 1.0f).forEach { factor ->
                drawCircle(
                    color = TacCyan.copy(alpha = 0.22f),
                    radius = maxRadius * factor,
                    center = center,
                    style = ringStroke
                )
            }

            val rad = Math.toRadians(sweepAngle.toDouble())
            val endX = center.x + (maxRadius * cos(rad)).toFloat()
            val endY = center.y + (maxRadius * sin(rad)).toFloat()
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(TacCyan.copy(alpha = 0.45f), TacCyan.copy(alpha = 0.04f)),
                    start = center,
                    end = Offset(endX, endY)
                ),
                start = center,
                end = Offset(endX, endY),
                strokeWidth = 3f
            )

            // Crosshair reticle around focused sector
            if (focusedSector != null) {
                val fx = w * focusedSector.xFraction
                val fy = h * focusedSector.yFraction
                drawCircle(
                    color = TacCyan.copy(alpha = 0.45f),
                    radius = 28f,
                    center = Offset(fx, fy),
                    style = Stroke(width = 2f)
                )
            }
        }

        // POI Lineup Nodes
        map.sectors.forEach { sector ->
            val isFocused = focusedSector?.id == sector.id
            val lineupCount = lineupCountsBySector[sector.id] ?: 0
            val nodeColor = when {
                isFocused -> TacCyan
                sector.isExtraction -> TacEmerald
                sector.riskLevel == ThreatLevel.CRITICAL -> TacCrimson
                sector.riskLevel == ThreatLevel.HIGH -> TacAmber
                else -> TacTextPrimary.copy(alpha = 0.85f)
            }

            val markerX = (widthPx * sector.xFraction).roundToInt()
            val markerY = (heightPx * sector.yFraction).roundToInt()

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .offset { IntOffset(markerX - 54, markerY - 26) }
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSectorClick(sector) }
                    .padding(horizontal = 4.dp, vertical = 2.dp)
                    .testTag("radar_sector_${sector.id}")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(if (isFocused) 26.dp else 22.dp)
                        .clip(CircleShape)
                        .background(if (isFocused) TacCyan else TacArmorElevated)
                        .border(
                            width = if (isFocused) 2.dp else 1.5.dp,
                            color = nodeColor,
                            shape = CircleShape
                        )
                ) {
                    Text(
                        text = if (lineupCount > 0) "$lineupCount" else sector.code,
                        color = if (isFocused) TacObsidian else nodeColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = sector.name,
                    color = if (isFocused) TacCyan else TacTextPrimary,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .background(TacObsidian.copy(alpha = 0.86f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                )
            }
        }

        // Legend overlay
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .background(TacArmorPanel.copy(alpha = 0.88f), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(TacCyan))
            Spacer(modifier = Modifier.width(4.dp))
            Text("当前点位", style = MaterialTheme.typography.labelSmall, color = TacTextPrimary)
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(TacCrimson))
            Spacer(modifier = Modifier.width(4.dp))
            Text("热点", style = MaterialTheme.typography.labelSmall, color = TacTextPrimary)
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(TacEmerald))
            Spacer(modifier = Modifier.width(4.dp))
            Text("撤离", style = MaterialTheme.typography.labelSmall, color = TacTextPrimary)
        }
    }
}
