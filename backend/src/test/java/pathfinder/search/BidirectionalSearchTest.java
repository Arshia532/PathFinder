package pathfinder.search;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

import pathfinder.generation.RandomGridGenerator;
import pathfinder.grid.Grid;
import pathfinder.grid.Position;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static pathfinder.search.SearchFixtures.assertValidPath;
import static pathfinder.search.SearchFixtures.parse;
import static pathfinder.search.SearchFixtures.randomOpenCell;
import static pathfinder.search.SearchFixtures.randomWeighted;
import static pathfinder.search.SearchFixtures.referenceCosts;
import static pathfinder.search.SearchFixtures.referenceDistances;

class BidirectionalSearchTest {
    @Test
    void dijkstraAndAStarFindTheLowestCostOnWeightedGrids() {
        List<BidirectionalSearch> searches = List.of(
                new BidirectionalSearch(new DijkstraSearch()),
                new BidirectionalSearch(new AStarSearch()));
        int foundCount = 0;
        for (long seed = 0; seed < 100; seed++) {
            Grid grid = randomWeighted(seed, 10, 12, 0.25);
            Random random = new Random(seed);
            Position start = randomOpenCell(grid, random);
            Position goal = randomOpenCell(grid, random);
            long expected = referenceCosts(grid, start)[grid.indexOf(goal)];
            for (BidirectionalSearch search : searches) {
                SearchResult result = search.search(grid, start, goal);
                assertEquals(expected >= 0, result.found(), "Seed " + seed);
                if (result.found()) {
                    assertEquals(expected, result.cost(), "Seed " + seed);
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
    void breadthFirstFindsTheFewestMovesOnUniformGrids() {
        BidirectionalSearch bfs = new BidirectionalSearch(new BreadthFirstSearch());
        RandomGridGenerator generator = new RandomGridGenerator();
        int foundCount = 0;
        for (long seed = 0; seed < 100; seed++) {
            Grid grid = generator.generate(10, 12, seed, 0.25);
            Random random = new Random(seed);
            if (!hasOpenCell(grid)) {
                continue;
            }
            Position start = randomOpenCell(grid, random);
            Position goal = randomOpenCell(grid, random);
            int expected = referenceDistances(grid, start)[grid.indexOf(goal)];
            SearchResult result = bfs.search(grid, start, goal);
            assertEquals(expected >= 0, result.found(), "Seed " + seed);
            if (result.found()) {
                assertEquals(expected, result.moves(), "Seed " + seed);
                assertValidPath(grid, start, goal, result);
                foundCount++;
            }
        }
        assertTrue(foundCount > 0, "Some random maps must be solvable for this test to mean anything");
    }

    @Test
    void reportsAnUnreachableGoalAsNotFound() {
        Grid grid = parse(
                "..#..",
                "..#..");
        SearchResult result = new BidirectionalSearch(new BreadthFirstSearch())
                .search(grid, new Position(0, 0), new Position(1, 4));
        assertFalse(result.found());
        assertEquals(0, result.cost());
        assertTrue(result.expandedCount() > 0);
    }

    @Test
    void identicalEndpointsGiveAOneCellPathWithZeroCost() {
        Grid grid = parse("...");
        Position cell = new Position(0, 1);
        SearchResult result = new BidirectionalSearch(new AStarSearch()).search(grid, cell, cell);
        assertEquals(List.of(cell), result.path());
        assertEquals(0, result.cost());
    }

    @Test
    void rejectsWallEndpointsWithTheSameMessages() {
        Grid grid = parse(".#.");
        BidirectionalSearch search = new BidirectionalSearch(new DijkstraSearch());
        Position open = new Position(0, 0);
        Position wall = new Position(0, 1);
        IllegalArgumentException startError = assertThrows(IllegalArgumentException.class,
                () -> search.search(grid, wall, open));
        assertEquals(SearchAlgorithm.START_BLOCKED_MESSAGE, startError.getMessage());
        IllegalArgumentException goalError = assertThrows(IllegalArgumentException.class,
                () -> search.search(grid, open, wall));
        assertEquals(SearchAlgorithm.DESTINATION_BLOCKED_MESSAGE, goalError.getMessage());
    }

    @Test
    void rejectsDepthFirstSearch() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new BidirectionalSearch(new DepthFirstSearch()));
        assertEquals(BidirectionalSearch.UNSUPPORTED_MESSAGE, error.getMessage());
        assertFalse(BidirectionalSearch.supports(new DepthFirstSearch()));
        assertTrue(BidirectionalSearch.supports(new AStarSearch()));
    }

    @Test
    void bothSidesSearchAndTogetherExpandFewerCellsThanOneSide() {
        Grid grid = new Grid(15, 15);
        Position start = new Position(7, 0);
        Position goal = new Position(7, 14);
        List<Integer> forwardCells = new ArrayList<>();
        List<Integer> backwardCells = new ArrayList<>();
        SearchObserver forward = new SearchObserver() {
            @Override
            public void cellExpanded(int cell) {
                forwardCells.add(cell);
            }
        };
        SearchObserver backward = new SearchObserver() {
            @Override
            public void cellExpanded(int cell) {
                backwardCells.add(cell);
            }
        };

        SearchResult result = new BidirectionalSearch(new BreadthFirstSearch())
                .search(grid, start, goal, forward, backward);
        SearchResult oneWay = new BreadthFirstSearch().search(grid, start, goal);

        assertFalse(forwardCells.isEmpty());
        assertFalse(backwardCells.isEmpty());
        assertEquals(forwardCells.size() + backwardCells.size(), result.expandedCount());
        assertEquals(oneWay.moves(), result.moves());
        assertTrue(result.expandedCount() < oneWay.expandedCount());
    }

    private static boolean hasOpenCell(Grid grid) {
        for (int index = 0; index < grid.size(); index++) {
            if (!grid.isBlocked(index)) {
                return true;
            }
        }
        return false;
    }
}
