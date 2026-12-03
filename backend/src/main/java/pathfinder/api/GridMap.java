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
 * @param width  the number of columns
 * @param height the number of rows
 * @param start  the start cell
 * @param end    the end cell
 * @param cells  the rows of cells
 */
public record GridMap(int width, int height, Position start, Position end, List<String> cells) {

    /**
     * Creates a map, treating missing cells as no rows and copying the list.
     *
     * @param width  the number of columns
     * @param height the number of rows
     * @param start  the start cell
     * @param end    the end cell
     * @param cells  the rows of cells, or null for none
     * @throws NullPointerException if the list contains null
     */
    public GridMap {
        cells = cells == null ? List.of() : List.copyOf(cells);
    }
}
