package pathfinder.api;

import java.util.Collections;

import pathfinder.grid.Grid;
import pathfinder.grid.Position;
import pathfinder.grid.TerrainType;
import pathfinder.search.SearchAlgorithm;

/** The rules every map must follow; shared by the search and map endpoints. */
final class MapRules {
    static final int MIN_SIZE = 10;
    static final int MAX_SIZE = 50;

    private MapRules() {
    }

    /**
     * Checks a map. A map without heights is flat, and gets rows of {@code 0}.
     *
     * @param map the map to check
     * @return the map, with heights filled in if it had none
     * @throws InvalidRequestException if the map breaks a rule
     */
    static GridMap check(GridMap map) {
        checkSize(map.width(), map.height());
        require(map.start() != null && map.end() != null, "Start and end are required.");
        requireInside(map.start(), "Start", map);
        requireInside(map.end(), "End", map);

        require(map.cells().size() == map.height(),
                "The map must have " + map.height() + " rows of cells.");
        for (int row = 0; row < map.height(); row++) {
            String cells = map.cells().get(row);
            require(cells.length() == map.width(),
                    "Row " + row + " must have " + map.width() + " cells.");
            for (int column = 0; column < map.width(); column++) {
                char symbol = cells.charAt(column);
                require(symbol == TerrainType.WALL_SYMBOL || TerrainType.fromSymbol(symbol) != null,
                        "Unknown cell '" + symbol + "' at (" + column + ", " + row + ").");
            }
        }
        require(!isWall(map, map.start()), SearchAlgorithm.START_BLOCKED_MESSAGE);
        require(!isWall(map, map.end()), SearchAlgorithm.DESTINATION_BLOCKED_MESSAGE);

        if (map.heights().isEmpty()) {
            return withFlatHeights(map);
        }
        require(map.heights().size() == map.height(),
                "The map must have " + map.height() + " rows of heights.");
        for (int row = 0; row < map.height(); row++) {
            String heights = map.heights().get(row);
            require(heights.length() == map.width(),
                    "Row " + row + " must have " + map.width() + " heights.");
            for (int column = 0; column < map.width(); column++) {
                char digit = heights.charAt(column);
                require(digit >= '0' && digit <= '0' + Grid.MAX_HEIGHT,
                        "Height '" + digit + "' at (" + column + ", " + row
                                + ") must be from 0 to " + Grid.MAX_HEIGHT + ".");
            }
        }
        return map;
    }

    /**
     * Returns a copy of a map with every height set to {@code 0}.
     *
     * @param map the map
     * @return the same map, flat
     */
    static GridMap withFlatHeights(GridMap map) {
        String flatRow = "0".repeat(map.width());
        return new GridMap(map.width(), map.height(), map.start(), map.end(), map.cells(),
                Collections.nCopies(map.height(), flatRow));
    }

    /**
     * Builds the search grid of a checked map. Terrain costs come from
     * {@link TerrainType}, and the grid's limit is {@link TerrainType#MAX_COST}.
     * Heights come from the height digits.
     *
     * @param map a map returned by {@link #check(GridMap)}
     * @return the grid
     */
    static Grid toGrid(GridMap map) {
        int width = map.width();
        boolean[] blocked = new boolean[width * map.height()];
        int[] costs = new int[blocked.length];
        int[] heights = new int[blocked.length];
        for (int row = 0; row < map.height(); row++) {
            String cells = map.cells().get(row);
            String heightDigits = map.heights().get(row);
            for (int column = 0; column < width; column++) {
                int index = row * width + column;
                heights[index] = heightDigits.charAt(column) - '0';
                TerrainType terrain = TerrainType.fromSymbol(cells.charAt(column));
                blocked[index] = terrain == null;
                // A wall keeps the cheapest cost, since Grid stores a cost for every cell.
                costs[index] = terrain == null ? TerrainType.MIN_COST : terrain.cost();
            }
        }
        return new Grid(map.height(), width, blocked, costs, heights, TerrainType.MAX_COST);
    }

    /**
     * Checks that a size is within the supported limits.
     *
     * @param width  the number of columns
     * @param height the number of rows
     * @throws InvalidRequestException if either is out of range
     */
    static void checkSize(int width, int height) {
        require(inRange(width) && inRange(height),
                "Width and height must be from " + MIN_SIZE + " to " + MAX_SIZE + ".");
    }

    private static boolean isWall(GridMap map, Position cell) {
        return map.cells().get(cell.row()).charAt(cell.column()) == TerrainType.WALL_SYMBOL;
    }

    private static void requireInside(Position cell, String name, GridMap map) {
        require(cell.row() < map.height() && cell.column() < map.width(),
                name + " (" + cell.column() + ", " + cell.row() + ") is outside the "
                        + map.width() + " × " + map.height() + " grid.");
    }

    private static boolean inRange(int size) {
        return size >= MIN_SIZE && size <= MAX_SIZE;
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new InvalidRequestException(message);
        }
    }
}
