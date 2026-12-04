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

@WebMvcTest(MapController.class)
@Import(MapService.class)
class MapControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @Test
    void returnsAMapOfTheRequestedSize() {
        MvcTestResult result = random("{\"width\": 30, \"height\": 21, \"seed\": 48213}");

        assertThat(result).hasStatusOk();
        assertThat(result).bodyJson().extractingPath("$.width").isEqualTo(30);
        assertThat(result).bodyJson().extractingPath("$.height").isEqualTo(21);
        assertThat(result).bodyJson().extractingPath("$.start.row").isEqualTo(15);
        assertThat(result).bodyJson().extractingPath("$.end.column").isEqualTo(26);
    }

    @Test
    void sizeOutOfRangeIsRejected() {
        MvcTestResult result = random("{\"width\": 60, \"height\": 21, \"seed\": 1}");

        assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(result).bodyJson().extractingPath("$.message")
                .isEqualTo("Width and height must be from 10 to 50.");
    }

    @Test
    void returnsAMazeOfTheRequestedSize() {
        MvcTestResult result = post("/api/maps/maze", "{\"width\": 30, \"height\": 21, \"seed\": 48213}");

        assertThat(result).hasStatusOk();
        assertThat(result).bodyJson().extractingPath("$.width").isEqualTo(30);
        assertThat(result).bodyJson().extractingPath("$.height").isEqualTo(21);
        assertThat(result).bodyJson().extractingPath("$.start.row").isEqualTo(1);
        assertThat(result).bodyJson().extractingPath("$.end.column").isEqualTo(29);
    }

    @Test
    void mazeSizeOutOfRangeIsRejected() {
        MvcTestResult result = post("/api/maps/maze", "{\"width\": 30, \"height\": 9, \"seed\": 1}");

        assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(result).bodyJson().extractingPath("$.message")
                .isEqualTo("Width and height must be from 10 to 50.");
    }

    private MvcTestResult random(String json) {
        return mvc.post().uri("/api/maps/random")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
                .exchange();
    }

    private static final String MAP_WITH_TERRAIN = """
            {"width": 10, "height": 10,
                "start": {"row": 0, "column": 0}, "end": {"row": 9, "column": 9},
                "cells": %s}
            """.formatted(TestMaps.open(10, 10).set(2, 2, '#').set(3, 3, 's').json());

    @Test
    void exportReturnsPrettyJsonWithTheCells() {
        MvcTestResult result = post("/api/maps/export", MAP_WITH_TERRAIN);

        assertThat(result).hasStatusOk();
        assertThat(result).bodyText().contains("\n");
        assertThat(result).bodyJson().extractingPath("$.cells").asArray().hasSize(10);
        assertThat(result).bodyJson().extractingPath("$.cells[3]").isEqualTo("...s......");
    }

    @Test
    void importReturnsACheckedMap() {
        MvcTestResult result = post("/api/maps/import", MAP_WITH_TERRAIN);

        assertThat(result).hasStatusOk();
        assertThat(result).bodyJson().extractingPath("$.cells[2]").isEqualTo("..#.......");
    }

    @Test
    void generatedMapsUseCells() {
        MvcTestResult result = random("{\"width\": 12, \"height\": 10, \"seed\": 7}");

        assertThat(result).hasStatusOk();
        assertThat(result).bodyJson().extractingPath("$.cells").asArray().hasSize(10);
        assertThat(result).bodyJson().extractingPath("$.cells[0]").asString().hasSize(12);
        assertThat(result).bodyJson().extractingPath("$.heights").asArray().hasSize(10);
        assertThat(result).bodyJson().extractingPath("$.heights[0]").isEqualTo("000000000000");
    }

    @Test
    void exportAndImportKeepHeights() {
        String text = """
                {"width": 10, "height": 10,
                    "start": {"row": 0, "column": 0}, "end": {"row": 9, "column": 9},
                    "cells": %s, "heights": %s}
                """.formatted(TestMaps.open(10, 10).json(), TestMaps.heights(10, 10)
                        .set(0, 1, '1').set(0, 2, '2').set(0, 3, '3').json());

        for (String uri : new String[] {"/api/maps/export", "/api/maps/import"}) {
            MvcTestResult result = post(uri, text);

            assertThat(result).hasStatusOk();
            assertThat(result).bodyJson().extractingPath("$.heights[0]").isEqualTo("0123000000");
            assertThat(result).bodyJson().extractingPath("$.heights[9]").isEqualTo("0000000000");
        }
    }

    @Test
    void importGivesAFileWithoutHeightsFlatHeights() {
        MvcTestResult result = post("/api/maps/import", MAP_WITH_TERRAIN);

        assertThat(result).hasStatusOk();
        assertThat(result).bodyJson().extractingPath("$.heights").asArray().hasSize(10);
        assertThat(result).bodyJson().extractingPath("$.heights[4]").isEqualTo("0000000000");
    }

    @Test
    void importRejectsAnInvalidHeight() {
        String text = """
                {"width": 10, "height": 10,
                    "start": {"row": 0, "column": 0}, "end": {"row": 9, "column": 9},
                    "cells": %s, "heights": %s}
                """.formatted(TestMaps.open(10, 10).json(), TestMaps.heights(10, 10).set(1, 6, '7').json());

        MvcTestResult result = post("/api/maps/import", text);

        assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(result).bodyJson().extractingPath("$.message")
                .isEqualTo("Height '7' at (6, 1) must be from 0 to 3.");
    }

    @Test
    void importRejectsTextThatIsNotAMap() {
        MvcTestResult result = post("/api/maps/import", "{\"width\": 10,");

        assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(result).bodyJson().extractingPath("$.message").isEqualTo(MapService.NOT_A_MAP);
    }

    @Test
    void importRejectsAFileWithoutCells() {
        String text = """
                {"width": 10, "height": 10,
                    "start": {"row": 0, "column": 0}, "end": {"row": 9, "column": 9},
                    "walls": [{"row": 2, "column": 2}]}
                """;

        MvcTestResult result = post("/api/maps/import", text);

        assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(result).bodyJson().extractingPath("$.message").isEqualTo(MapService.NOT_A_MAP);
    }

    @Test
    void importRejectsAnUnknownCell() {
        String text = """
                {"width": 10, "height": 10,
                    "start": {"row": 0, "column": 0}, "end": {"row": 9, "column": 9},
                    "cells": %s}
                """.formatted(TestMaps.open(10, 10).set(5, 4, 'g').json());

        MvcTestResult result = post("/api/maps/import", text);

        assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(result).bodyJson().extractingPath("$.message")
                .isEqualTo("Unknown cell 'g' at (4, 5).");
    }

    @Test
    void importRejectsAWallOnTheStart() {
        String text = """
                {"width": 10, "height": 10,
                    "start": {"row": 0, "column": 0}, "end": {"row": 9, "column": 9},
                    "cells": %s}
                """.formatted(TestMaps.open(10, 10).set(0, 0, '#').json());

        MvcTestResult result = post("/api/maps/import", text);

        assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(result).bodyJson().extractingPath("$.message")
                .isEqualTo(SearchAlgorithm.START_BLOCKED_MESSAGE);
    }

    private MvcTestResult post(String uri, String body) {
        return mvc.post().uri(uri)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
                .exchange();
    }
}