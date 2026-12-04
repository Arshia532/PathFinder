package pathfinder.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import pathfinder.grid.Position;
import tools.jackson.databind.json.JsonMapper;

/**
 * Checks that the records match the JSON shapes in frontend/src/api/types.ts.
 */
class ApiJsonTest {
    private final JsonMapper json = JsonMapper.builder().build();

    @Test
    void readsTheFrontendSearchRequest() {
        String body = """
                {"width": 10, "height": 10,
                    "start": {"row": 4, "column": 1}, "end": {"row": 4, "column": 8},
                    "cells": ["..........", ".....#...."],
                    "heights": ["0000000000", "0123000000"],
                    "algorithm": "astar", "bidirectional": false}
                """;

        SearchRequest request = json.readValue(body, SearchRequest.class);

        assertEquals(10, request.width());
        assertEquals(new Position(4, 1), request.start());
        assertEquals(List.of("..........", ".....#...."), request.cells());
        assertEquals(List.of("0000000000", "0123000000"), request.heights());
        assertEquals(AlgorithmId.ASTAR, request.algorithm());
    }

    @Test
    void missingCellsAndHeightsBecomeEmptyLists() {
        String body = """
                {"width": 10, "height": 10,
                    "start": {"row": 0, "column": 0}, "end": {"row": 9, "column": 9},
                    "algorithm": "bfs", "bidirectional": false}
                """;

        SearchRequest request = json.readValue(body, SearchRequest.class);
        assertEquals(List.of(), request.cells());
        assertEquals(List.of(), request.heights(), "A request without heights is flat");
    }

    @Test
    void writesLowercaseSideAndNullStatsWhenNotFound() {
        SearchResponse response = new SearchResponse(
                false,
                List.of(new SearchStep(new Position(0, 0), List.of(), SearchSide.FORWARD)),
                List.of(),
                new SearchStats(1, null, null));

        String text = json.writeValueAsString(response);

        assertTrue(text.contains("\"side\":\"forward\""), text);
        assertTrue(text.contains("\"pathLength\":null"), text);
        assertTrue(text.contains("\"pathCost\":null"), text);
    }
}