package pathfinder.grid;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class TerrainTypeTest {
    @Test
    void costsAreTenTimesThePandolfTerrainFactors() {
        assertEquals(10, TerrainType.PAVEMENT.cost());
        assertEquals(11, TerrainType.DIRT.cost());
        assertEquals(12, TerrainType.BUSHES.cost());
        assertEquals(15, TerrainType.THICK_BUSHES.cost());
        assertEquals(18, TerrainType.MUD.cost());
        assertEquals(21, TerrainType.SAND.cost());
        assertEquals(1.5, TerrainType.THICK_BUSHES.factor());
    }

    @Test
    void limitsMatchTheCheapestAndDearestTerrain() {
        int min = Integer.MAX_VALUE;
        int max = 0;
        for (TerrainType terrain : TerrainType.values()) {
            min = Math.min(min, terrain.cost());
            max = Math.max(max, terrain.cost());
        }
        assertEquals(TerrainType.MIN_COST, min);
        assertEquals(TerrainType.MAX_COST, max);
    }

    @Test
    void symbolsRoundTripAndWallsHaveNoTerrain() {
        for (TerrainType terrain : TerrainType.values()) {
            assertSame(terrain, TerrainType.fromSymbol(terrain.symbol()));
        }
        assertNull(TerrainType.fromSymbol(TerrainType.WALL_SYMBOL));
        assertNull(TerrainType.fromSymbol('x'));
    }
}
