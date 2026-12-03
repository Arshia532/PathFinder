package pathfinder.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import tools.jackson.databind.json.JsonMapper;

import org.junit.jupiter.api.Test;

import pathfinder.grid.Position;
import pathfinder.search.BreadthFirstSearch;

class MapServiceTest {
    private final MapService service = new MapService(JsonMapper.builder().build());

    @Test
    void sameSeedAndSizeGiveTheSameMap() {
        RandomMapRequest request = new RandomMapRequest(30, 21, 48213L);

        assertEquals(service.random(request), service.random(request));
    }

    @Test
    void randomMapsAreValidWallsAndPavement() {
        for (long seed = 0; seed < 50; seed++) {
            GridMap map = service.random(new RandomMapRequest(30, 21, seed));

            assertEquals(map, MapRules.check(map), "seed " + seed);
            for (String row : map.cells()) {
                assertTrue(row.matches("[#.]{30}"), "unexpected row: " + row);
            }
        }
    }

    @Test
    void sameSeedAndSizeGiveTheSameMaze() {
        RandomMapRequest request = new RandomMapRequest(30, 21, 48213L);

        assertEquals(service.maze(request), service.maze(request));
    }

    @Test
    void mazeEndpointsAreOpenCornersJoinedByARoute() {
        for (long seed = 0; seed < 20; seed++) {
            GridMap map = service.maze(new RandomMapRequest(30, 21, seed));

            assertEquals(new Position(1, 1), map.start());
            assertEquals(new Position(19, 29), map.end());
            assertEquals(map, MapRules.check(map), "seed " + seed);
            assertTrue(new BreadthFirstSearch()
                            .search(MapRules.toGrid(map), map.start(), map.end()).found(),
                    "no route, seed " + seed);
        }
    }

    @Test
    void exportThenImportGivesTheSameMap() {
        GridMap map = service.random(new RandomMapRequest(30, 21, 48213L));

        assertEquals(map, service.importMap(service.export(map)));
    }
}
