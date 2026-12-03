package pathfinder.grid;

/**
 * The kinds of ground a map cell can have, with the cost of entering each one.
 *
 * <p>Costs come from the terrain factors {@code η} of the Pandolf load-carriage
 * equation (Pandolf, Givoni and Goldman, 1977; factors measured by Soule and
 * Goldman, 1972). A factor says how much more energy walking on that ground
 * takes than walking on pavement. Each cost is {@code 10 × η}, so costs stay
 * integers and one cost point is a tenth of a step on pavement.
 *
 * <p>Every terrain has a one-character symbol, used in map files and API
 * requests. Walls use {@link #WALL_SYMBOL} and have no terrain.
 */
public enum TerrainType {
    /** Pavement; Pandolf's blacktop road, {@code η = 1.0}. */
    PAVEMENT('.', 10),
    /** Dirt; Pandolf's dirt road, {@code η = 1.1}. */
    DIRT('d', 11),
    /** Bushes; Pandolf's light brush, {@code η = 1.2}. */
    BUSHES('b', 12),
    /** Thick bushes; Pandolf's heavy brush, {@code η = 1.5}. */
    THICK_BUSHES('t', 15),
    /** Mud; Pandolf's swampy bog, {@code η = 1.8}. */
    MUD('m', 18),
    /** Sand; Pandolf's loose sand, {@code η = 2.1}. */
    SAND('s', 21);

    /** The symbol of a wall cell, which has no terrain. */
    public static final char WALL_SYMBOL = '#';

    /** The cost of the cheapest terrain, pavement. */
    public static final int MIN_COST = 10;

    /** The cost of the most expensive terrain, sand. */
    public static final int MAX_COST = 21;

    private static final TerrainType[] VALUES = values();

    private final char symbol;
    private final int cost;

    TerrainType(char symbol, int cost) {
        this.symbol = symbol;
        this.cost = cost;
    }

    /**
     * Returns the character that stands for this terrain in map rows.
     *
     * @return the symbol
     */
    public char symbol() {
        return symbol;
    }

    /**
     * Returns the cost of entering a cell with this terrain.
     *
     * @return {@code 10 × η}, from {@link #MIN_COST} to {@link #MAX_COST}
     */
    public int cost() {
        return cost;
    }

    /**
     * Returns the Pandolf terrain factor {@code η}.
     *
     * @return the factor, such as {@code 1.5} for thick bushes
     */
    public double factor() {
        return cost / 10.0;
    }

    /**
     * Finds the terrain for a symbol.
     *
     * @param symbol the character to look up
     * @return the terrain, or {@code null} if no terrain has that symbol
     *         (including {@link #WALL_SYMBOL})
     */
    public static TerrainType fromSymbol(char symbol) {
        for (TerrainType terrain : VALUES) {
            if (terrain.symbol == symbol) {
                return terrain;
            }
        }
        return null;
    }
}
