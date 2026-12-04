package pathfinder.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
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
        GridMap map = new GridMap(10, 10, START, END, cells, null);

        assertEquals(cells, MapRules.check(map).cells());
    }

    @Test
    void rejectsAWallOnTheEnd() {
        List<String> cells = TestMaps.open(10, 10).set(9, 9, '#').rows();

        assertRejected(new GridMap(10, 10, START, END, cells, null),
                SearchAlgorithm.DESTINATION_BLOCKED_MESSAGE);
    }

    @Test
    void rejectsAMissingEnd() {
        assertRejected(new GridMap(10, 10, START, null, TestMaps.open(10, 10).rows(), null),
                "Start and end are required.");
    }

    @Test
    void rejectsTheWrongNumberOfRows() {
        assertRejected(new GridMap(10, 10, START, END, TestMaps.open(10, 9).rows(), null),
                "The map must have 10 rows of cells.");
    }

    @Test
    void rejectsARowOfTheWrongLength() {
        List<String> cells = TestMaps.open(10, 10).rows();
        cells.set(3, ".........");

        assertRejected(new GridMap(10, 10, START, END, cells, null), "Row 3 must have 10 cells.");
    }

    @Test
    void rejectsAnUnknownSymbol() {
        List<String> cells = TestMaps.open(10, 10).set(2, 7, 'x').rows();

        assertRejected(new GridMap(10, 10, START, END, cells, null), "Unknown cell 'x' at (7, 2).");
    }

    @Test
    void buildsAGridWithTerrainCostsCappedAtSand() {
        List<String> cells = TestMaps.open(10, 10).rows();
        cells.set(0, ".dbtms#...");

        Grid grid = MapRules.toGrid(MapRules.check(new GridMap(10, 10, START, END, cells, null)));

        assertEquals(TerrainType.MAX_COST, grid.maxTerrainCost());
        int[] expected = {10, 11, 12, 15, 18, 21};
        for (int column = 0; column < expected.length; column++) {
            assertEquals(expected[column], grid.terrainCost(column), "column " + column);
            assertFalse(grid.isBlocked(column));
        }
        assertTrue(grid.isBlocked(6));
    }

    @Test
    void aMapWithoutHeightsIsFlat() {
        GridMap checked = MapRules.check(new GridMap(10, 10, START, END,
                TestMaps.open(10, 10).rows(), null));

        assertEquals(10, checked.heights().size());
        assertEquals("0000000000", checked.heights().get(9));
        Grid grid = MapRules.toGrid(checked);
        for (int index = 0; index < grid.size(); index++) {
            assertEquals(0, grid.height(index));
        }
    }

    @Test
    void buildsAGridWithHeights() {
        List<String> heights = flatHeights();
        heights.set(1, "0123000000");
        GridMap map = new GridMap(10, 10, START, END, TestMaps.open(10, 10).rows(), heights);

        Grid grid = MapRules.toGrid(MapRules.check(map));

        assertEquals(0, grid.height(10));
        assertEquals(1, grid.height(11));
        assertEquals(2, grid.height(12));
        assertEquals(3, grid.height(13));
        assertEquals(20, grid.moveCost(10, 11), "One level up on pavement");
    }

    @Test
    void rejectsTheWrongNumberOfHeightRows() {
        List<String> heights = flatHeights().subList(0, 9);

        assertRejected(new GridMap(10, 10, START, END, TestMaps.open(10, 10).rows(), heights),
                "The map must have 10 rows of heights.");
    }

    @Test
    void rejectsAHeightRowOfTheWrongLength() {
        List<String> heights = flatHeights();
        heights.set(5, "00000");

        assertRejected(new GridMap(10, 10, START, END, TestMaps.open(10, 10).rows(), heights),
                "Row 5 must have 10 heights.");
    }

    @Test
    void rejectsAHeightAboveTheHighestLevel() {
        List<String> heights = flatHeights();
        heights.set(2, "0000400000");

        assertRejected(new GridMap(10, 10, START, END, TestMaps.open(10, 10).rows(), heights),
                "Height '4' at (4, 2) must be from 0 to 3.");
    }

    private static List<String> flatHeights() {
        return new ArrayList<>(Collections.nCopies(10, "0000000000"));
    }

    private static void assertRejected(GridMap map, String message) {
        InvalidRequestException error =
                assertThrows(InvalidRequestException.class, () -> MapRules.check(map));
        assertEquals(message, error.getMessage());
    }
}
