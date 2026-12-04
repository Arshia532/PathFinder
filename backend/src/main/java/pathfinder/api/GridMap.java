package pathfinder.api;

import java.util.List;

import pathfinder.grid.Position;

/**
 * A map without search settings; the shape of a saved map file.
 *
 * <p>{@code cells} holds one string per row, top to bottom, with one character
 * per cell: {@code #} for a wall, or the symbol of a
 * {@link pathfinder.grid.TerrainType} ({@code . d b t m s}).
 *
 * <p>{@code heights} has the same shape, with one digit per cell from {@code 0}
 * to {@link pathfinder.grid.Grid#MAX_HEIGHT}: the cell's height level. It is
 * optional; a map without it is flat.
 *
 * @param width  the number of columns
 * @param height the number of rows
 * @param start  the start cell
 * @param end    the end cell
 * @param cells   the rows of cells
 * @param heights the rows of height digits, or an empty list for a flat map
 */
public record GridMap(int width, int height, Position start, Position end, List<String> cells,
        List<String> heights) {

    /**
     * Creates a map, treating missing cells or heights as no rows and copying
     * the lists.
     *
     * @param width  the number of columns
     * @param height the number of rows
     * @param start  the start cell
     * @param end    the end cell
     * @param cells   the rows of cells, or null for none
     * @param heights the rows of height digits, or null for a flat map
     * @throws NullPointerException if a list contains null
     */
    public GridMap {
        cells = cells == null ? List.of() : List.copyOf(cells);
        heights = heights == null ? List.of() : List.copyOf(heights);
    }
}
