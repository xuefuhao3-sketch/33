package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.DeltaForceCatalog
import com.example.data.catalog.LineupGuideCatalog
import com.example.data.model.GadgetLineup
import com.example.data.model.LineupDifficulty
import com.example.data.model.LineupPurpose
import com.example.data.model.OperatorRole
import com.example.data.model.TrajectoryStyle
import com.example.ui.LineupUiState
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
    uiState: LineupUiState,
    onSelectMap: (String) -> Unit,
    onApplyPreset: (String, OperatorRole?) -> Unit,
    onSelectSectorFilter: (String?) -> Unit,
    onSelectOperatorFilter: (OperatorRole?) -> Unit,
    onSelectPurposeFilter: (LineupPurpose?) -> Unit,
    onSelectDifficultyFilter: (LineupDifficulty?) -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    onUpdateSearchQuery: (String) -> Unit,
    onResetFilters: () -> Unit,
    onToggleExpandLineup: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSpeakLineup: (GadgetLineup) -> Unit,
    onStopSpeaking: () -> Unit,
    onOpenMapSector: (GadgetLineup) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val mapLineups = remember(uiState.selectedMapId) {
        LineupGuideCatalog.lineupsForMap(uiState.selectedMapId)
    }
    val sectorNames = remember(mapLineups) {
        mapLineups.map { it.sectorName }.distinct()
    }
    val spaceLunaCount = remember {
        LineupGuideCatalog.lineupsForMap("space_city").count { it.operator == OperatorRole.LUNA }
    }
    val spaceVyronCount = remember {
        LineupGuideCatalog.lineupsForMap("space_city").count { it.operator == OperatorRole.VYRON }
    }
    val zeroDamCount = remember {
        LineupGuideCatalog.lineupsForMap("zero_dam").size
    }
    val baseLineupsForOperatorCounts = remember(uiState.searchQuery, mapLineups) {
        if (uiState.searchQuery.isNotBlank()) LineupGuideCatalog.lineups else mapLineups
    }
    val hasActiveFilters = uiState.selectedSectorName != null ||
        uiState.selectedOperator != null ||
        uiState.selectedPurpose != null ||
        uiState.selectedDifficulty != null ||
        uiState.favoritesOnly ||
        uiState.searchQuery.isNotBlank()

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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Tactical Lineup Encyclopedia Header
            item {
                LineupHeroBanner(
                    totalCount = LineupGuideCatalog.lineups.size,
                    filteredCount = uiState.filteredLineups.size,
                    currentMapName = uiState.currentMap.name,
                    isGlobalSearch = uiState.searchQuery.isNotBlank(),
                    isSpeaking = uiState.isSpeaking,
                    onStopSpeaking = onStopSpeaking
                )
            }

            // 2. Search Bar (searches across all 5 maps & 48+ lineups)
            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onUpdateSearchQuery,
                    placeholder = {
                        Text(
                            text = "全图搜索：行政楼、总裁、吊顶火、虎蹲炮、雷达、巴别塔…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TacTextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = TacEmerald
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onUpdateSearchQuery("") },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "清除搜索关键词",
                                    tint = TacTextSecondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TacEmerald,
                        unfocusedBorderColor = TacGridBorder,
                        focusedTextColor = TacTextPrimary,
                        unfocusedTextColor = TacTextPrimary,
                        focusedContainerColor = TacArmorPanel,
                        unfocusedContainerColor = TacArmorPanel
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lineup_search_field")
                )
            }

            // 2.5 Quick-Jump Tactical Topic Presets
            item {
                val isSpaceLunaPreset = uiState.selectedMapId == "space_city" &&
                    uiState.selectedOperator == OperatorRole.LUNA &&
                    uiState.selectedSectorName == null &&
                    uiState.searchQuery.isBlank() &&
                    !uiState.favoritesOnly
                val isSpaceVyronPreset = uiState.selectedMapId == "space_city" &&
                    uiState.selectedOperator == OperatorRole.VYRON &&
                    uiState.selectedSectorName == null &&
                    uiState.searchQuery.isBlank() &&
                    !uiState.favoritesOnly
                val isZeroDamPreset = uiState.selectedMapId == "zero_dam" &&
                    uiState.selectedOperator == null &&
                    uiState.selectedSectorName == null &&
                    uiState.searchQuery.isBlank() &&
                    !uiState.favoritesOnly

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        Text(
                            text = "热门专题",
                            style = MaterialTheme.typography.labelMedium,
                            color = TacAmber
                        )
                    }
                    item {
                        FilterChip(
                            selected = isSpaceLunaPreset,
                            onClick = { onApplyPreset("space_city", OperatorRole.LUNA) },
                            label = { Text("航天·露娜全${spaceLunaCount}点位") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TacCyanContainer,
                                selectedLabelColor = TacCyan,
                                containerColor = TacArmorElevated,
                                labelColor = TacTextPrimary
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isSpaceLunaPreset) TacCyan else TacGridBorder
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("preset_space_luna")
                        )
                    }
                    item {
                        FilterChip(
                            selected = isSpaceVyronPreset,
                            onClick = { onApplyPreset("space_city", OperatorRole.VYRON) },
                            label = { Text("航天·威龙虎蹲${spaceVyronCount}式") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TacCrimsonContainer,
                                selectedLabelColor = TacCrimson,
                                containerColor = TacArmorElevated,
                                labelColor = TacTextPrimary
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isSpaceVyronPreset) TacCrimson else TacGridBorder
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("preset_space_vyron")
                        )
                    }
                    item {
                        FilterChip(
                            selected = isZeroDamPreset,
                            onClick = { onApplyPreset("zero_dam", null) },
                            label = { Text("零号大坝·全${zeroDamCount}点位") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TacEmeraldContainer,
                                selectedLabelColor = TacEmerald,
                                containerColor = TacArmorElevated,
                                labelColor = TacTextPrimary
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isZeroDamPreset) TacEmerald else TacGridBorder
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("preset_zero_dam")
                        )
                    }
                }
            }

            // 3. Map Selector + Favorites Toggle
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DeltaForceCatalog.maps, key = { it.id }) { map ->
                        val selected = uiState.selectedMapId == map.id && uiState.searchQuery.isBlank()
                        val count = LineupGuideCatalog.lineupsForMap(map.id).size
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectMap(map.id) },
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
                    item {
                        FilterChip(
                            selected = uiState.favoritesOnly,
                            onClick = onToggleFavoritesOnly,
                            leadingIcon = {
                                Icon(
                                    imageVector = if (uiState.favoritesOnly) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("已收藏 (${uiState.favoriteIds.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TacAmberContainer,
                                selectedLabelColor = TacAmber,
                                selectedLeadingIconColor = TacAmber,
                                containerColor = TacArmorPanel,
                                labelColor = TacTextSecondary
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (uiState.favoritesOnly) TacAmber else TacGridBorder
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("lineup_favorites_filter_chip")
                        )
                    }
                }
            }

            // 4. Sector Filter Row (when browsing a specific map)
            if (uiState.searchQuery.isBlank()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = uiState.selectedSectorName == null,
                                onClick = { onSelectSectorFilter(null) },
                                label = { Text("全部区域") },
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
                            val selected = uiState.selectedSectorName == sector
                            val sectorCount = remember(mapLineups, sector) {
                                mapLineups.count { it.sectorName == sector }
                            }
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectSectorFilter(sector) },
                                label = { Text("$sector ($sectorCount)") },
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
            }

            // 5. Operator Filter Row
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = uiState.selectedOperator == null,
                            onClick = { onSelectOperatorFilter(null) },
                            label = { Text("全干员 (${baseLineupsForOperatorCounts.size})") },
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
                        val selected = uiState.selectedOperator == op
                        val opCount = remember(baseLineupsForOperatorCounts, op) {
                            baseLineupsForOperatorCounts.count { it.operator == op }
                        }
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectOperatorFilter(op) },
                            label = { Text("${op.displayName}·$opCount") },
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

            // 6. Purpose & Difficulty Row
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(LineupPurpose.entries) { purpose ->
                        val selected = uiState.selectedPurpose == purpose
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectPurposeFilter(purpose) },
                            label = { Text(purpose.label) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("lineup_purpose_${purpose.name.lowercase()}")
                        )
                    }
                    items(LineupDifficulty.entries) { diff ->
                        val selected = uiState.selectedDifficulty == diff
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectDifficultyFilter(diff) },
                            label = { Text(diff.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TacCyanContainer,
                                selectedLabelColor = TacCyan,
                                containerColor = TacArmorPanel,
                                labelColor = TacTextSecondary
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            // Active Filter Status Summary
            if (hasActiveFilters) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "命中 ${uiState.filteredLineups.size} 条精准描点攻略",
                            style = MaterialTheme.typography.labelMedium,
                            color = TacEmerald
                        )
                        TextButton(
                            onClick = onResetFilters,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("reset_lineup_filters_button")
                        ) {
                            Text("清空全部筛选", color = TacAmber)
                        }
                    }
                }
            }

            // 7. Lineup Cards List
            if (uiState.filteredLineups.isEmpty()) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = TacArmorPanel),
                        border = BorderStroke(1.dp, TacGridBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Explore,
                                contentDescription = null,
                                tint = TacTextMuted,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "当前筛选组合暂无对应描点",
                                style = MaterialTheme.typography.titleMedium,
                                color = TacTextPrimary
                            )
                            OutlinedButton(
                                onClick = onResetFilters,
                                border = BorderStroke(1.dp, TacEmerald),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("重置筛选查看全部点位", color = TacEmerald)
                            }
                        }
                    }
                }
            } else {
                items(uiState.filteredLineups, key = { it.id }) { lineup ->
                    val isExpanded = uiState.expandedLineupId == lineup.id || uiState.filteredLineups.size == 1
                    val isFavorite = lineup.id in uiState.favoriteIds
                    DetailedLineupCard(
                        lineup = lineup,
                        showMapName = uiState.searchQuery.isNotBlank() || uiState.favoritesOnly,
                        isExpanded = isExpanded,
                        isFavorite = isFavorite,
                        onToggleExpand = { onToggleExpandLineup(lineup.id) },
                        onToggleFavorite = { onToggleFavorite(lineup.id) },
                        onSpeakLineup = { onSpeakLineup(lineup) },
                        onOpenMapSector = { onOpenMapSector(lineup) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun LineupHeroBanner(
    totalCount: Int,
    filteredCount: Int,
    currentMapName: String,
    isGlobalSearch: Boolean,
    isSpeaking: Boolean,
    onStopSpeaking: () -> Unit
) {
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
                alpha = 0.25f,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                TacObsidian.copy(alpha = 0.55f),
                                TacArmorPanel.copy(alpha = 0.94f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "DELTA FORCE // 道具描点全书",
                            style = MaterialTheme.typography.labelMedium,
                            color = TacEmerald
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "三角洲全图道具攻略",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TacTextPrimary
                        )
                    }

                    if (isSpeaking) {
                        Surface(
                            onClick = onStopSpeaking,
                            shape = MaterialTheme.shapes.small,
                            color = TacCrimsonContainer,
                            border = BorderStroke(1.dp, TacCrimson),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("stop_tts_banner_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Stop,
                                    contentDescription = "停止播报",
                                    tint = TacCrimson,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("停止播报", style = MaterialTheme.typography.labelMedium, color = TacCrimson)
                            }
                        }
                    } else {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = TacEmeraldContainer.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, TacEmerald.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "全库 $totalCount 点位 · 纯离线",
                                style = MaterialTheme.typography.labelSmall,
                                color = TacEmerald,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Text(
                    text = if (isGlobalSearch) {
                        "全局检索模式 · 当前共命中 $filteredCount 条点位攻略"
                    } else {
                        "当前战区：$currentMapName（显示 $filteredCount 条 · 点击卡片展开4步操作与仰角图解）"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TacTextSecondary
                )
            }
        }
    }
}

@Composable
private fun DetailedLineupCard(
    lineup: GadgetLineup,
    showMapName: Boolean,
    isExpanded: Boolean,
    isFavorite: Boolean,
    onToggleExpand: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSpeakLineup: () -> Unit,
    onOpenMapSector: () -> Unit
) {
    val purposeColor = when (lineup.purpose) {
        LineupPurpose.BREACH -> TacCrimson
        LineupPurpose.RECON -> TacCyan
        LineupPurpose.DENIAL -> TacAmber
        LineupPurpose.SMOKE_EXTRACT -> TacEmerald
        LineupPurpose.HIGH_GROUND -> Color(0xFFB388FF)
    }
    val purposeBg = when (lineup.purpose) {
        LineupPurpose.BREACH -> TacCrimsonContainer
        LineupPurpose.RECON -> TacCyanContainer
        LineupPurpose.DENIAL -> TacAmberContainer
        LineupPurpose.SMOKE_EXTRACT -> TacEmeraldContainer
        LineupPurpose.HIGH_GROUND -> Color(0xFF2B1D42)
    }

    Card(
        onClick = onToggleExpand,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = TacArmorPanel),
        border = BorderStroke(
            1.dp,
            if (isExpanded) purposeColor.copy(alpha = 0.8f) else TacGridBorder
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
            // Top badges + favorite button + expand chevron
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TagBadge(
                        text = if (showMapName) "${lineup.mapName}·${lineup.sectorName}" else lineup.sectorName,
                        color = TacTextPrimary,
                        bg = TacArmorElevated
                    )
                    TagBadge(
                        text = "${lineup.operator.displayName}·${lineup.gadgetName}",
                        color = TacAmber,
                        bg = TacAmberContainer
                    )
                    TagBadge(
                        text = lineup.purpose.label,
                        color = purposeColor,
                        bg = purposeBg
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("fav_lineup_${lineup.id}")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = if (isFavorite) "取消收藏" else "收藏点位",
                            tint = if (isFavorite) TacAmber else TacTextMuted
                        )
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "收起详情" else "展开详情",
                        tint = TacTextSecondary
                    )
                }
            }

            // Title + difficulty / side tag
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = lineup.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TacTextPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "[${lineup.sideTag}]",
                        style = MaterialTheme.typography.labelSmall,
                        color = purposeColor
                    )
                    Text(
                        text = "难度：${lineup.difficulty.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TacTextSecondary
                    )
                    Text(
                        text = "手法：${lineup.powerLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TacCyan
                    )
                }
            }

            // Always visible Stand & Aim cue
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

            // Expanded Ultra-Detailed Tactical Breakdown
            AnimatedVisibility(visible = isExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TrajectoryVisualCard(
                        elevationDeg = lineup.elevationDeg,
                        bounceCount = lineup.bounceCount,
                        powerLabel = lineup.powerLabel,
                        trajectoryStyle = lineup.trajectoryStyle,
                        accentColor = purposeColor
                    )

                    // Step-by-Step Execution Checklist
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = TacObsidian.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, TacGridBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "实操分步指令（照做即可）",
                                style = MaterialTheme.typography.labelMedium,
                                color = TacEmerald
                            )
                            lineup.executionSteps.forEach { step ->
                                Text(
                                    text = step,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TacTextPrimary
                                )
                            }
                        }
                    }

                    // Landing effect + timing + counterplay warnings
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = TacArmorElevated.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "落点效果：${lineup.landingEffect}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TacCyan
                            )
                            Text(
                                text = "出手时机：${lineup.timingTip}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TacAmber
                            )
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = TacCrimson,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "避坑防反制：${lineup.counterPlay}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TacTextPrimary
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onSpeakLineup,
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
                            onClick = onOpenMapSector,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TacEmerald,
                                contentColor = TacObsidian
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("open_map_sector_${lineup.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Map,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("点位图位置")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrajectoryVisualCard(
    elevationDeg: Int,
    bounceCount: Int,
    powerLabel: String,
    trajectoryStyle: TrajectoryStyle,
    accentColor: Color
) {
    val styleLabel = when (trajectoryStyle) {
        TrajectoryStyle.STRAIGHT -> "直射 / 近点抛投"
        TrajectoryStyle.HIGH_ARC -> "高抛越障弹道"
        TrajectoryStyle.BOUNCE_WALL -> "墙体/吊顶折射弹道"
        TrajectoryStyle.DRONE_FLIGHT -> "巡飞弹/无人机制导航线"
        TrajectoryStyle.JET_LEAP -> "喷气跃迁登高路径"
        TrajectoryStyle.TRAP_PLACE -> "门框/楼梯盲区贴片位"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(106.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(TacObsidian)
            .border(1.dp, TacGridBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val start = Offset(w * 0.10f, h * 0.80f)
            val target = when (trajectoryStyle) {
                TrajectoryStyle.JET_LEAP -> Offset(w * 0.86f, h * 0.30f)
                TrajectoryStyle.TRAP_PLACE -> Offset(w * 0.76f, h * 0.34f)
                else -> Offset(w * 0.88f, h * 0.66f)
            }

            // Ground line
            drawLine(
                color = TacGridBorder,
                start = Offset(0f, h * 0.85f),
                end = Offset(w, h * 0.85f),
                strokeWidth = 1.5f
            )

            // Obstacle / Wall / Ledge visual context
            when (trajectoryStyle) {
                TrajectoryStyle.BOUNCE_WALL -> {
                    // Ceiling / rebound surface
                    drawRect(
                        color = TacArmorElevated,
                        topLeft = Offset(w * 0.44f, h * 0.12f),
                        size = Size(w * 0.16f, h * 0.14f)
                    )
                }
                TrajectoryStyle.JET_LEAP -> {
                    // Elevated ledge platform
                    drawRect(
                        color = TacArmorElevated,
                        topLeft = Offset(w * 0.68f, h * 0.36f),
                        size = Size(w * 0.28f, h * 0.49f)
                    )
                }
                TrajectoryStyle.TRAP_PLACE -> {
                    // Doorframe silhouette
                    drawRect(
                        color = TacArmorElevated,
                        topLeft = Offset(w * 0.66f, h * 0.22f),
                        size = Size(w * 0.22f, h * 0.63f),
                        style = Stroke(width = 3f)
                    )
                }
                else -> {
                    // Mid-field cover block
                    drawRect(
                        color = TacArmorElevated.copy(alpha = 0.7f),
                        topLeft = Offset(w * 0.46f, h * 0.56f),
                        size = Size(w * 0.08f, h * 0.29f)
                    )
                }
            }

            // Elevation guide angle vector
            val angleRad = Math.toRadians(elevationDeg.coerceIn(-25, 65).toDouble())
            val guideLen = w * 0.20f
            val guideEnd = Offset(
                start.x + (guideLen * cos(angleRad)).toFloat(),
                start.y - (guideLen * sin(angleRad)).toFloat()
            )
            drawLine(
                color = TacCyan.copy(alpha = 0.75f),
                start = start,
                end = guideEnd,
                strokeWidth = 2f
            )

            val dash = Stroke(
                width = 3.2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
            )

            when (trajectoryStyle) {
                TrajectoryStyle.BOUNCE_WALL -> {
                    val bouncePt = Offset(w * 0.52f, h * 0.26f)
                    val path = Path().apply {
                        moveTo(start.x, start.y)
                        lineTo(bouncePt.x, bouncePt.y)
                        lineTo(target.x, target.y)
                    }
                    drawPath(path = path, color = accentColor, style = dash)
                    drawCircle(color = TacAmber, radius = 5.5f, center = bouncePt)
                }
                TrajectoryStyle.DRONE_FLIGHT -> {
                    val path = Path().apply {
                        moveTo(start.x, start.y)
                        cubicTo(w * 0.32f, h * 0.16f, w * 0.62f, h * 0.14f, target.x, target.y)
                    }
                    drawPath(path = path, color = accentColor, style = dash)
                }
                TrajectoryStyle.JET_LEAP -> {
                    val mid = Offset(w * 0.44f, h * 0.34f)
                    val path = Path().apply {
                        moveTo(start.x, start.y)
                        quadraticTo(w * 0.28f, h * 0.44f, mid.x, mid.y)
                        quadraticTo(w * 0.58f, h * 0.14f, target.x, target.y)
                    }
                    drawPath(path = path, color = accentColor, style = dash)
                }
                TrajectoryStyle.TRAP_PLACE -> {
                    drawLine(
                        color = accentColor.copy(alpha = 0.7f),
                        start = start,
                        end = target,
                        strokeWidth = 2.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    )
                }
                else -> {
                    val peakY = if (elevationDeg >= 25) h * 0.08f else if (elevationDeg < 0) h * 0.76f else h * 0.44f
                    val path = Path().apply {
                        moveTo(start.x, start.y)
                        quadraticTo(w * 0.48f, peakY, target.x, target.y)
                    }
                    drawPath(path = path, color = accentColor, style = dash)
                }
            }

            drawCircle(color = TacCyan, radius = 6f, center = start)
            drawCircle(color = accentColor, radius = 9.5f, center = target, style = Stroke(width = 2.5f))
            drawCircle(color = accentColor, radius = 3.5f, center = target)
        }

        Row(
            modifier = Modifier.align(Alignment.TopStart),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = styleLabel,
                style = MaterialTheme.typography.labelSmall,
                color = TacTextSecondary
            )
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
                text = buildString {
                    append("仰角 ${elevationDeg}°")
                    if (bounceCount > 0) append(" · ${bounceCount}次折射")
                    append(" · $powerLabel")
                },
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
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .background(bg, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 3.dp)
    )
}
