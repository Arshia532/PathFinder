package pathfinder.api;

import java.util.Arrays;

import org.springframework.stereotype.Service;

import pathfinder.grid.Grid;
import pathfinder.grid.Position;
import pathfinder.search.AStarSearch;
import pathfinder.search.BidirectionalSearch;
import pathfinder.search.BreadthFirstSearch;
import pathfinder.search.DepthFirstSearch;
import pathfinder.search.DijkstraSearch;
import pathfinder.search.SearchAlgorithm;
import pathfinder.search.SearchResult;

/**
 * Checks a search request, runs the chosen algorithm, and records every step.
 */
@Service
final class SearchService {
    /** The message sent when bi-directional search is asked for depth-first search. */
    static final String BIDIRECTIONAL_DFS_MESSAGE =
            "Bi-directional search is not available for depth-first search.";

    /**
     * Runs one search.
     *
     * @param request the map and search settings
     * @return the recorded steps, path, and stats
     * @throws InvalidRequestException if the request is invalid or asks for
     *                                 bi-directional depth-first search
     */
    SearchResponse search(SearchRequest request) {
        if (request.algorithm() == null) {
            throw new InvalidRequestException("Choose an algorithm.");
        }
        GridMap map = MapRules.check(new GridMap(
                request.width(), request.height(), request.start(), request.end(), request.walls()));
        SearchAlgorithm algorithm = algorithmFor(request.algorithm());
        if (request.bidirectional() && !BidirectionalSearch.supports(algorithm)) {
            throw new InvalidRequestException(BIDIRECTIONAL_DFS_MESSAGE);
        }

        Grid grid = toGrid(map);
        StepRecorder recorder = new StepRecorder(grid);
        SearchResult result;
        if (request.bidirectional()) {
            result = new BidirectionalSearch(algorithm).search(grid, map.start(), map.end(),
                    recorder.observer(SearchSide.FORWARD), recorder.observer(SearchSide.BACKWARD));
        } else {
            result = algorithm.search(grid, map.start(), map.end(),
                    recorder.observer(SearchSide.FORWARD));
        }

        boolean found = result.found();
        SearchStats stats = new SearchStats(
                result.expandedCount(),
                found ? result.moves() : null,
                found ? result.cost() : null);
        return new SearchResponse(found, recorder.steps(), result.path(), stats);
    }

    private static SearchAlgorithm algorithmFor(AlgorithmId id) {
        return switch (id) {
            case BFS -> new BreadthFirstSearch();
            case DFS -> new DepthFirstSearch();
            case ASTAR -> new AStarSearch();
            case DIJKSTRA -> new DijkstraSearch();
        };
    }

    private static Grid toGrid(GridMap map) {
        int cellCount = map.width() * map.height();
        boolean[] blocked = new boolean[cellCount];
        for (Position wall : map.walls()) {
            blocked[wall.row() * map.width() + wall.column()] = true;
        }
        int[] costs = new int[cellCount];
        Arrays.fill(costs, 1);
        return new Grid(map.height(), map.width(), blocked, costs);
    }
}