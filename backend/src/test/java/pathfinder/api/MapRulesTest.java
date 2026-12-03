package pathfinder.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import pathfinder.grid.Grid;
import pathfinder.grid.Position;
import pathfinder.grid.TerrainType;
import pathfinder.search.SearchAlgorithm;

class MapRulesTest {
    private static final Position START = new Position(0, 0);
    private static final Position END = new Position(9, 9);

    @Test
    void acceptsEveryTerrainSymbolAndWalls() {
        List<String> cells = TestMaps.open(10, 10).rows();
        cells.set(4, "#.dbtms#..");
        GridMap map = new GridMap(10, 10, START, END, cells);

        assertEquals(map, MapRules.check(map));
    }

    @Test
    void rejectsAWallOnTheEnd() {
        List<String> cells = TestMaps.open(10, 10).set(9, 9, '#').rows();

        assertRejected(new GridMap(10, 10, START, END, cells),
                SearchAlgorithm.DESTINATION_BLOCKED_MESSAGE);
    }

    @Test
    void rejectsAMissingEnd() {
        assertRejected(new GridMap(10, 10, START, null, TestMaps.open(10, 10).rows()),
                "Start and end are required.");
    }

    @Test
    void rejectsTheWrongNumberOfRows() {
        assertRejected(new GridMap(10, 10, START, END, TestMaps.open(10, 9).rows()),
                "The map must have 10 rows of cells.");
    }

    @Test
    void rejectsARowOfTheWrongLength() {
        List<String> cells = TestMaps.open(10, 10).rows();
        cells.set(3, ".........");

        assertRejected(new GridMap(10, 10, START, END, cells), "Row 3 must have 10 cells.");
    }

    @Test
    void rejectsAnUnknownSymbol() {
        List<String> cells = TestMaps.open(10, 10).set(2, 7, 'x').rows();

        assertRejected(new GridMap(10, 10, START, END, cells), "Unknown cell 'x' at (7, 2).");
    }

    @Test
    void buildsAGridWithTerrainCostsCappedAtSand() {
        List<String> cells = TestMaps.open(10, 10).rows();
        cells.set(0, ".dbtms#...");

        Grid grid = MapRules.toGrid(new GridMap(10, 10, START, END, cells));

        assertEquals(TerrainType.MAX_COST, grid.maxTerrainCost());
        int[] expected = {10, 11, 12, 15, 18, 21};
        for (int column = 0; column < expected.length; column++) {
            assertEquals(expected[column], grid.terrainCost(column), "column " + column);
            assertFalse(grid.isBlocked(column));
        }
        assertTrue(grid.isBlocked(6));
    }

    private static void assertRejected(GridMap map, String message) {
        InvalidRequestException error =
                assertThrows(InvalidRequestException.class, () -> MapRules.check(map));
        assertEquals(message, error.getMessage());
    }
}
