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
        assertTrue("Expected at least 200 lineups, got ${lineups.size}", lineups.size >= 200)
        assertEquals("Duplicate lineup IDs found", lineups.size, lineups.map { it.id }.distinct().size)
        assertEquals("Duplicate lineup titles found", lineups.size, lineups.map { it.title }.distinct().size)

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
    fun allMapsAndOperators_meetExpandedCoverageTargets() {
        assertTrue(LineupGuideCatalog.lineupsForMap("zero_dam").size >= 32)
        assertTrue(LineupGuideCatalog.lineupsForMap("space_city").size >= 128)
        assertTrue(LineupGuideCatalog.lineupsForMap("layali_grove").size >= 15)
        assertTrue(LineupGuideCatalog.lineupsForMap("brakkesh").size >= 15)
        assertTrue(LineupGuideCatalog.lineupsForMap("tide_prison").size >= 10)

        val spaceLineups = LineupGuideCatalog.lineupsForMap("space_city")
        val lunaLineups = spaceLineups.filter { it.operator == OperatorRole.LUNA }
        val vyronLineups = spaceLineups.filter { it.operator == OperatorRole.VYRON }

        assertTrue("Expected >= 76 Luna lineups in Space City, got ${lunaLineups.size}", lunaLineups.size >= 76)
        assertTrue("Expected >= 14 Luna lineups in CEO corridor", lunaLineups.count { it.sectorId == "sc_ceo" } >= 14)
        assertTrue("Expected >= 14 Luna lineups in Core", lunaLineups.count { it.sectorId == "sc_core" } >= 14)
        assertTrue("Expected >= 10 Luna lineups in Buoyancy", lunaLineups.count { it.sectorId == "sc_buoyancy" } >= 10)
        assertTrue("Expected >= 8 Luna lineups in Blue", lunaLineups.count { it.sectorId == "sc_blue" } >= 8)
        assertTrue("Expected >= 8 Luna lineups in Black", lunaLineups.count { it.sectorId == "sc_black" } >= 8)
        assertTrue("Expected >= 34 Vyron lineups in Space City, got ${vyronLineups.size}", vyronLineups.size >= 34)

        OperatorRole.entries.forEach { op ->
            val count = LineupGuideCatalog.lineups.count { it.operator == op }
            assertTrue("Expected >= 8 lineups for ${op.displayName}, got $count", count >= 8)
        }
    }

    @Test
    fun operatorGuides_coverAllSevenOperators() {
        val covered = DeltaForceCatalog.operatorGuides.map { it.operator }.toSet()
        assertEquals(OperatorRole.entries.toSet(), covered)
    }
}
