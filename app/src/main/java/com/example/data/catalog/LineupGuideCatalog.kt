package com.example.data.catalog

import com.example.data.model.GadgetLineup
import com.example.data.model.LineupDifficulty
import com.example.data.model.LineupPurpose
import com.example.data.model.OperatorRole

object LineupGuideCatalog {

    val lineups: List<GadgetLineup> =
        spaceCityLunaCoreLineups +
            spaceCityLunaOuterLineups +
            spaceCityLunaExpandedLineups +
            spaceCityVyronLineups +
            spaceCityVyronExpandedLineups +
            spaceCitySpecialistsExpandedLineups +
            damAndSpaceLineups +
            zeroDamExpandedLineups +
            valleyBrakkeshPrisonLineups +
            otherMapsExpandedLineups

    fun lineupsForMap(mapId: String): List<GadgetLineup> =
        lineups.filter { it.mapId == mapId }

    fun lineupsForSector(mapId: String, sectorId: String): List<GadgetLineup> =
        lineups.filter { it.mapId == mapId && it.sectorId == sectorId }

    fun countForSector(mapId: String, sectorId: String): Int =
        lineups.count { it.mapId == mapId && it.sectorId == sectorId }

    fun findById(id: String?): GadgetLineup? =
        if (id == null) null else lineups.firstOrNull { it.id == id }

    fun filterLineups(
        mapId: String?,
        sectorName: String?,
        operator: OperatorRole?,
        purpose: LineupPurpose?,
        difficulty: LineupDifficulty?,
        favoritesOnly: Boolean,
        favoriteIds: Set<String>,
        searchQuery: String
    ): List<GadgetLineup> {
        val query = searchQuery.trim()
        return lineups.filter { item ->
            val matchesMap = query.isNotEmpty() || mapId == null || item.mapId == mapId
            val matchesSector = sectorName == null || item.sectorName == sectorName
            val matchesOperator = operator == null || item.operator == operator
            val matchesPurpose = purpose == null || item.purpose == purpose
            val matchesDifficulty = difficulty == null || item.difficulty == difficulty
            val matchesFavorite = !favoritesOnly || item.id in favoriteIds
            val matchesQuery = query.isEmpty() ||
                item.title.contains(query, ignoreCase = true) ||
                item.mapName.contains(query, ignoreCase = true) ||
                item.sectorName.contains(query, ignoreCase = true) ||
                item.operator.displayName.contains(query, ignoreCase = true) ||
                item.gadgetName.contains(query, ignoreCase = true) ||
                item.standPoint.contains(query, ignoreCase = true) ||
                item.aimCue.contains(query, ignoreCase = true) ||
                item.landingEffect.contains(query, ignoreCase = true)

            matchesMap && matchesSector && matchesOperator && matchesPurpose &&
                matchesDifficulty && matchesFavorite && matchesQuery
        }
    }
}
