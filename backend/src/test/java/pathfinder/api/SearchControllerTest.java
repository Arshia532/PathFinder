package pathfinder.api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import pathfinder.search.SearchAlgorithm;

@WebMvcTest(SearchController.class)
@Import(SearchService.class)
class SearchControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @Test
    void bfsFindsTheShortestPathAroundAWall() {
        TestMaps walls = wallAcrossColumnFive();
        MvcTestResult result = search(body(10, cell(4, 1), cell(4, 8), walls, "bfs"));

        assertThat(result).hasStatusOk();
        assertThat(result).bodyJson().extractingPath("$.found").isEqualTo(true);
        assertThat(result).bodyJson().extractingPath("$.stats.pathLength").isEqualTo(11);
        assertThat(result).bodyJson().extractingPath("$.path").asArray().hasSize(12);
        assertThat(result).bodyJson().extractingPath("$.steps[0].side").isEqualTo("forward");
    }

    @Test
    void unreachableEndIsANormalResult() {
        TestMaps walls = TestMaps.open(10, 10).set(0, 1, '#').set(1, 0, '#');
        MvcTestResult result = search(body(10, cell(0, 0), cell(9, 9), walls, "dfs"));

        assertThat(result).hasStatusOk();
        assertThat(result).bodyJson().extractingPath("$.found").isEqualTo(false);
        assertThat(result).bodyJson().extractingPath("$.path").asArray().isEmpty();
        assertThat(result).bodyJson().extractingPath("$.stats.pathLength").isNull();
    }

    @Test
    void startOnAWallIsRejected() {
        assertBadRequest(body(10, cell(0, 0), cell(9, 9), TestMaps.open(10, 10).set(0, 0, '#'), "bfs"),
                SearchAlgorithm.START_BLOCKED_MESSAGE);
    }

    @Test
    void cellsOfTheWrongSizeAreRejected() {
        assertBadRequest(body(10, cell(0, 0), cell(9, 9), TestMaps.open(10, 9), "bfs"),
                "The map must have 10 rows of cells.");
    }

    @Test
    void sizeBelowTheMinimumIsRejected() {
        assertBadRequest(body(5, cell(0, 0), cell(4, 4), TestMaps.open(5, 5), "bfs"),
                "Width and height must be from 10 to 50.");
    }

    @Test
    void dijkstraAndAStarFindShortestPathsAndAStarVisitsFewerCells() {
        TestMaps walls = wallAcrossColumnFive();
        MvcTestResult dijkstra = search(body(10, cell(4, 1), cell(4, 8), walls, "dijkstra"));
        MvcTestResult astar = search(body(10, cell(4, 1), cell(4, 8), walls, "astar"));

        assertThat(dijkstra).hasStatusOk();
        assertThat(dijkstra).bodyJson().extractingPath("$.found").isEqualTo(true);
        assertThat(dijkstra).bodyJson().extractingPath("$.stats.pathLength").isEqualTo(11);
        assertThat(dijkstra).bodyJson().extractingPath("$.stats.pathCost").isEqualTo(110);

        assertThat(astar).hasStatusOk();
        assertThat(astar).bodyJson().extractingPath("$.found").isEqualTo(true);
        assertThat(astar).bodyJson().extractingPath("$.stats.pathLength").isEqualTo(11);
        assertThat(astar).bodyJson().extractingPath("$.stats.pathCost").isEqualTo(110);

        int dijkstraVisited = (Integer) assertThat(dijkstra).bodyJson()
                .extractingPath("$.stats.visited").actual();
        int astarVisited = (Integer) assertThat(astar).bodyJson()
                .extractingPath("$.stats.visited").actual();
        assertThat(astarVisited).isLessThan(dijkstraVisited);
    }

    @Test
    void bidirectionalSearchFindsTheShortestPathFromBothEnds() {
        TestMaps walls = wallAcrossColumnFive();
        MvcTestResult result = search(body(10, cell(4, 1), cell(4, 8), walls, "astar", true));

        assertThat(result).hasStatusOk();
        assertThat(result).bodyJson().extractingPath("$.found").isEqualTo(true);
        assertThat(result).bodyJson().extractingPath("$.stats.pathLength").isEqualTo(11);
        assertThat(result).bodyJson().extractingPath("$.stats.pathCost").isEqualTo(110);
        assertThat(result).bodyJson().extractingPath("$.steps[0].side").isEqualTo("forward");
        assertThat(result).bodyJson().extractingPath("$.steps[1].side").isEqualTo("backward");
    }

    @Test
    void costAwareSearchesWalkAroundSandThatBreadthFirstSearchCrosses() {
        // Crossing four columns of sand costs 114; going around them costs 90.
        TestMaps sand = TestMaps.open(10, 10);
        for (int column = 3; column <= 6; column++) {
            sand.column(column, 's').set(0, column, '.');
        }

        MvcTestResult bfs = search(body(10, cell(1, 1), cell(1, 8), sand, "bfs"));
        assertThat(bfs).bodyJson().extractingPath("$.stats.pathLength").isEqualTo(7);
        assertThat(bfs).bodyJson().extractingPath("$.stats.pathCost").isEqualTo(114);

        for (String algorithm : new String[] {"dijkstra", "astar"}) {
            for (boolean bidirectional : new boolean[] {false, true}) {
                MvcTestResult result =
                        search(body(10, cell(1, 1), cell(1, 8), sand, algorithm, bidirectional));
                String name = algorithm + (bidirectional ? " from both ends" : "");
                assertThat(result).bodyJson().extractingPath("$.stats.pathLength")
                        .as(name).isEqualTo(9);
                assertThat(result).bodyJson().extractingPath("$.stats.pathCost")
                        .as(name).isEqualTo(90);
            }
        }
    }

    @Test
    void bidirectionalDepthFirstSearchIsRejected() {
        assertBadRequest(body(10, cell(0, 0), cell(9, 9), TestMaps.open(10, 10), "dfs", true),
                SearchService.BIDIRECTIONAL_DFS_MESSAGE);
    }

    @Test
    void malformedJsonIsRejected() {
        assertBadRequest("{\"width\": 10,", "The request is not valid JSON or has the wrong shape.");
    }

    @Test
    void unknownAlgorithmIsRejected() {
        assertBadRequest(body(10, cell(0, 0), cell(9, 9), TestMaps.open(10, 10), "teleport"),
                "The request is not valid JSON or has the wrong shape.");
    }

    @Test
    void lowestCostSearchesWalkAroundAHillWhileBfsClimbsIt() {
        // A ridge of height 3 on row 4, columns 3 to 6, between start and end.
        TestMaps heights = TestMaps.heights(10, 10);
        for (int column = 3; column <= 6; column++) {
            heights.set(4, column, '3');
        }
        String start = cell(4, 1);
        String end = cell(4, 8);

        // Straight along the ridge, 7 moves: up 3 levels (45), 3 flat moves on top (30),
        // down 3 levels (9) and 2 flat moves (20) = 104.
        MvcTestResult bfs = search(body(10, start, end, TestMaps.open(10, 10), heights, "bfs", false));
        assertThat(bfs).hasStatusOk();
        assertThat(bfs).bodyJson().extractingPath("$.stats.pathLength").isEqualTo(7);
        assertThat(bfs).bodyJson().extractingPath("$.stats.pathCost").isEqualTo(104);

        // Around the ridge through row 3 or 5, 9 flat moves = 90: two moves longer but cheaper.
        for (String algorithm : new String[] {"dijkstra", "astar"}) {
            for (boolean bidirectional : new boolean[] {false, true}) {
                MvcTestResult result = search(body(10, start, end, TestMaps.open(10, 10), heights,
                        algorithm, bidirectional));
                assertThat(result).hasStatusOk();
                assertThat(result).bodyJson().extractingPath("$.stats.pathLength").isEqualTo(9);
                assertThat(result).bodyJson().extractingPath("$.stats.pathCost").isEqualTo(90);
            }
        }
    }

    @Test
    void invalidHeightsAreRejected() {
        assertBadRequest(body(10, cell(0, 0), cell(9, 9), TestMaps.open(10, 10),
                TestMaps.heights(10, 9), "bfs", false), "The map must have 10 rows of heights.");
    }

    @Test
    void negativeCoordinateIsRejected() {
        assertBadRequest(body(10, cell(-1, 0), cell(9, 9), TestMaps.open(10, 10), "bfs"),
                "The request is not valid JSON or has the wrong shape.");
    }

    private MvcTestResult search(String json) {
        return mvc.post().uri("/api/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
                .exchange();
    }

    private void assertBadRequest(String json, String message) {
        MvcTestResult result = search(json);
        assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(result).bodyJson().extractingPath("$.message").isEqualTo(message);
    }

    private static TestMaps wallAcrossColumnFive() {
        return TestMaps.open(10, 10).set(3, 5, '#').set(4, 5, '#').set(5, 5, '#');
    }

    private static String body(int size, String start, String end, TestMaps cells,
            String algorithm) {
        return body(size, start, end, cells, algorithm, false);
    }

    private static String body(int size, String start, String end, TestMaps cells,
            String algorithm, boolean bidirectional) {
        return """
                {"width": %d, "height": %d, "start": %s, "end": %s,
                    "cells": %s, "algorithm": "%s", "bidirectional": %b}
                """.formatted(size, size, start, end, cells.json(), algorithm, bidirectional);
    }

    private static String body(int size, String start, String end, TestMaps cells,
            TestMaps heights, String algorithm, boolean bidirectional) {
        return """
                {"width": %d, "height": %d, "start": %s, "end": %s, "cells": %s,
                    "heights": %s, "algorithm": "%s", "bidirectional": %b}
                """.formatted(size, size, start, end, cells.json(), heights.json(), algorithm,
                bidirectional);
    }

    private static String cell(int row, int column) {
        return "{\"row\": %d, \"column\": %d}".formatted(row, column);
    }
}