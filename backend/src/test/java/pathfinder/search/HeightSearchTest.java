package pathfinder.search;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

import pathfinder.grid.Grid;
import pathfinder.grid.Position;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static pathfinder.search.SearchFixtures.assertValidPath;
import static pathfinder.search.SearchFixtures.parseHeights;
import static pathfinder.search.SearchFixtures.randomHilly;
import static pathfinder.search.SearchFixtures.randomOpenCell;
import static pathfinder.search.SearchFixtures.referenceCosts;

/** Checks how heights change the paths and costs that searches find. */
class HeightSearchTest {
    // Pavement everywhere, with a ridge of height 3 between the start and the goal.
    private static final Grid RIDGE = parseHeights(
            "00000",
            "03330",
            "00000");
    private static final Position START = new Position(1, 0);
    private static final Position GOAL = new Position(1, 4);

    /** The searches that should always find a lowest-cost path. */
    private static final List<NamedSearch> LOWEST_COST_SEARCHES = List.of(
            new NamedSearch("Dijkstra", new DijkstraSearch()::search),
            new NamedSearch("A*", new AStarSearch()::search),
            new NamedSearch("Bidirectional Dijkstra",
                    new BidirectionalSearch(new DijkstraSearch())::search),
            new NamedSearch("Bidirectional A*",
                    new BidirectionalSearch(new AStarSearch())::search));

    /** Runs one search; lets one-way and bidirectional searches share a list. */
    private interface Search {
        SearchResult run(Grid grid, Position start, Position goal);
    }

    /** A search with a name for failure messages. */
    private record NamedSearch(String name, Search search) {
    }

    @Test
    void goingUphillCostsMoreThanComingBackDown() {
        Grid slope = parseHeights("0123");
        Position bottom = new Position(0, 0);
        Position top = new Position(0, 3);
        SearchAlgorithm dijkstra = new DijkstraSearch();

        // Each step up one level costs 20; each step down one level costs 5.
        assertEquals(60, dijkstra.search(slope, bottom, top).cost());
        assertEquals(15, dijkstra.search(slope, top, bottom).cost());
    }

    @Test
    void lowestCostSearchesWalkAroundAHill() {
        // Over the ridge: up 3 levels (45), two flat moves (20), down 3 levels (9) = 74.
        // Around it: 6 flat moves = 60, which is cheaper despite two extra moves.
        for (NamedSearch named : LOWEST_COST_SEARCHES) {
            SearchResult result = named.search().run(RIDGE, START, GOAL);
            assertEquals(60, result.cost(), named.name());
            assertEquals(6, result.moves(), named.name());
            assertValidPath(RIDGE, START, GOAL, result);
        }
    }

    @Test
    void breadthFirstSearchClimbsStraightOverTheHill() {
        // BFS only counts moves, so it takes the short way and pays for the climb.
        SearchResult result = new BreadthFirstSearch().search(RIDGE, START, GOAL);
        assertEquals(4, result.moves());
        assertEquals(74, result.cost());
    }

    @Test
    void lowestCostSearchesMatchAReferenceOnRandomHillyMaps() {
        int foundCount = 0;
        for (long seed = 0; seed < 200; seed++) {
            Grid grid = randomHilly(seed, 10, 12, 0.25);
            Random random = new Random(seed);
            Position start = randomOpenCell(grid, random);
            Position goal = randomOpenCell(grid, random);
            long expected = referenceCosts(grid, start)[grid.indexOf(goal)];
            for (NamedSearch named : LOWEST_COST_SEARCHES) {
                SearchResult result = named.search().run(grid, start, goal);
                String message = named.name() + " on seed " + seed;
                assertEquals(expected >= 0, result.found(), message);
                if (result.found()) {
                    assertEquals(expected, result.cost(), message);
                    assertValidPath(grid, start, goal, result);
                }
            }
            if (expected >= 0) {
                foundCount++;
            }
        }
        assertTrue(foundCount > 0, "Some random maps must be solvable for this test to mean anything");
    }

    @Test
    void aStarStaysOptimalWhenDownhillIsCheaperThanTheTerrain() {
        // Top route: up 2 (32), down 2 (4), down 1 (5) = 41, the cheapest.
        // Bottom route: flat (10), up 2 (32), down 3 (9) = 51.
        // The top route's downhill moves cost less than the pavement cost of 10.
        // An A* that assumed every move costs at least 10 would overestimate the
        // top route and return the bottom one.
        Grid grid = parseHeights(
                "131",
                "130");
        Position start = new Position(0, 0);
        Position goal = new Position(1, 2);
        SearchResult result = new AStarSearch().search(grid, start, goal);
        assertEquals(41, result.cost());
        assertValidPath(grid, start, goal, result);
    }
}
