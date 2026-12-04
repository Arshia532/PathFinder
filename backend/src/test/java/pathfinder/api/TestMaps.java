package pathfinder.api;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/** Builds the {@code cells} or {@code heights} rows of small test maps. */
final class TestMaps {
    private final char[][] cells;

    private TestMaps(int width, int height, char fill) {
        cells = new char[height][width];
        for (char[] row : cells) {
            Arrays.fill(row, fill);
        }
    }

    /** Starts a map of pavement. */
    static TestMaps open(int width, int height) {
        return new TestMaps(width, height, '.');
    }

    /** Starts rows of height digits, all {@code 0} (flat). */
    static TestMaps heights(int width, int height) {
        return new TestMaps(width, height, '0');
    }

    /** Sets one cell to a symbol. */
    TestMaps set(int row, int column, char symbol) {
        cells[row][column] = symbol;
        return this;
    }

    /** Sets a whole column to a symbol. */
    TestMaps column(int column, char symbol) {
        for (char[] row : cells) {
            row[column] = symbol;
        }
        return this;
    }

    /** Returns the rows. */
    List<String> rows() {
        List<String> rows = new ArrayList<>();
        for (char[] row : cells) {
            rows.add(new String(row));
        }
        return rows;
    }

    /** Returns the rows as a JSON array. */
    String json() {
        return rows().stream().map(row -> "\"" + row + "\"")
                .collect(Collectors.joining(", ", "[", "]"));
    }
}
