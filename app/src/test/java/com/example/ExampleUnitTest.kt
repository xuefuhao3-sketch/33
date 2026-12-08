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
        assertTrue(lineups.size >= 48)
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
    fun operatorGuides_coverAllSevenOperators() {
        val covered = DeltaForceCatalog.operatorGuides.map { it.operator }.toSet()
        assertEquals(OperatorRole.entries.toSet(), covered)
    }
}
