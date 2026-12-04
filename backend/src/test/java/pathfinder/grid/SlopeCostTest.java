package pathfinder.grid;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SlopeCostTest {
    @Test
    void flatGroundMatchesMinettisLevelWalkingCost() {
        assertEquals(2.5, SlopeCost.energyPerMeter(0), 1e-9, "2.5 J/(kg m) on level ground");
        assertEquals(1.0, SlopeCost.factor(0), 1e-9, "Flat ground does not change the cost");
    }

    @Test
    void factorsFollowMinettisCurve() {
        // Each level is 1 m over a 10 m cell, so a change of 1 level is a 10% slope.
        assertEquals(0.883, SlopeCost.factor(-3), 0.001, "30% downhill");
        assertEquals(0.435, SlopeCost.factor(-2), 0.001, "20% downhill");
        assertEquals(0.451, SlopeCost.factor(-1), 0.001, "10% downhill");
        assertEquals(1.960, SlopeCost.factor(1), 0.001, "10% uphill");
        assertEquals(3.151, SlopeCost.factor(2), 0.001, "20% uphill");
        assertEquals(4.473, SlopeCost.factor(3), 0.001, "30% uphill");
    }

    @Test
    void uphillCostsMoreAndDownhillCostsLess() {
        for (int change = 1; change <= Grid.MAX_HEIGHT; change++) {
            assertTrue(SlopeCost.factor(change) > 1, "Uphill by " + change);
            assertTrue(SlopeCost.factor(-change) < 1, "Downhill by " + change);
            assertTrue(SlopeCost.factor(change) > SlopeCost.factor(change - 1),
                    "Steeper uphill costs more");
        }
    }

    @Test
    void moveCostsAreRoundedTerrainCostTimesTheFactor() {
        int pavement = TerrainType.PAVEMENT.cost();
        assertEquals(10, SlopeCost.moveCost(pavement, 0));
        assertEquals(20, SlopeCost.moveCost(pavement, 1));
        assertEquals(45, SlopeCost.moveCost(pavement, 3));
        assertEquals(5, SlopeCost.moveCost(pavement, -1));
        assertEquals(4, SlopeCost.moveCost(pavement, -2));
    }

    @Test
    void steepestSandStaysUnderTheGridCap() {
        int steepestSand = SlopeCost.moveCost(TerrainType.SAND.cost(), Grid.MAX_HEIGHT);
        assertEquals(94, steepestSand);
        assertTrue(steepestSand <= Grid.MAX_TERRAIN_COST);
    }

    @Test
    void moveCostsAreNeverZero() {
        assertEquals(1, SlopeCost.moveCost(1, -2), "0.43 would round down to 0");
    }

    @Test
    void rejectsHeightChangesBeyondTheHighestLevel() {
        assertThrows(IllegalArgumentException.class, () -> SlopeCost.factor(Grid.MAX_HEIGHT + 1));
        assertThrows(IllegalArgumentException.class, () -> SlopeCost.factor(-Grid.MAX_HEIGHT - 1));
        assertThrows(IllegalArgumentException.class, () -> SlopeCost.moveCost(10, 4));
    }

    @Test
    void gridMoveCostsDependOnDirection() {
        // A pavement cell at height 0 next to a pavement cell at height 2.
        Grid grid = new Grid(1, 2, new boolean[2], new int[] {10, 10}, new int[] {0, 2}, 21);
        assertEquals(32, grid.moveCost(0, 1), "Walking up two levels");
        assertEquals(4, grid.moveCost(1, 0), "Walking down two levels");

        Grid flat = new Grid(1, 2, new boolean[2], new int[] {10, 21}, 21);
        assertEquals(21, flat.moveCost(0, 1), "On flat ground a move costs the terrain cost");
        assertThrows(IndexOutOfBoundsException.class, () -> flat.moveCost(0, 2));
    }
}
