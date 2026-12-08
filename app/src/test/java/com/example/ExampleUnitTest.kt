package com.example

import com.example.data.catalog.DeltaForceCatalog
import com.example.data.catalog.LineupGuideCatalog
import com.example.data.model.OperatorRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun lineupCatalog_hasUniqueIdsAndValidMapReferences() {
        val lineups = LineupGuideCatalog.lineups
        assertTrue("Expected at least 100 lineups, got ${lineups.size}", lineups.size >= 100)
        assertEquals(lineups.size, lineups.map { it.id }.distinct().size)

        val mapIds = DeltaForceCatalog.maps.map { it.id }.toSet()
        val sectorIdsByMap = DeltaForceCatalog.maps.associate { map ->
            map.id to map.sectors.map { it.id }.toSet()
        }

        lineups.forEach { lineup ->
            assertTrue("Unknown mapId ${lineup.mapId}", lineup.mapId in mapIds)
            assertTrue(
                "Unknown sectorId ${lineup.sectorId} for ${lineup.mapId}",
                lineup.sectorId in (sectorIdsByMap[lineup.mapId] ?: emptySet())
            )
            assertTrue(lineup.executionSteps.size >= 3)
        }
    }

    @Test
    fun spaceCityCatalog_meetsLunaAndVyronRequirements() {
        val spaceLineups = LineupGuideCatalog.lineupsForMap("space_city")
        val lunaCount = spaceLineups.count { it.operator == OperatorRole.LUNA }
        val vyronCount = spaceLineups.count { it.operator == OperatorRole.VYRON }
        assertTrue("Expected >= 40 Luna lineups in Space City, got $lunaCount", lunaCount >= 40)
        assertTrue("Expected >= 15 Vyron lineups in Space City, got $vyronCount", vyronCount >= 15)
    }

    @Test
    fun operatorGuides_coverAllSevenOperators() {
        val covered = DeltaForceCatalog.operatorGuides.map { it.operator }.toSet()
        assertEquals(OperatorRole.entries.toSet(), covered)
    }
}
