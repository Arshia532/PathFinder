package pathfinder.grid;

/**
 * How much walking up or down a slope multiplies the cost of a move.
 *
 * <p>The factors come from Minetti et al. (2002), who measured the energy cost
 * of walking on slopes from -45% to +45%. Their fitted curve gives the energy
 * per kilogram per metre for a gradient {@code i} (height change divided by
 * distance):
 *
 * <pre>
 * C(i) = 280.5 i^5 - 58.7 i^4 - 76.8 i^3 + 51.9 i^2 + 19.6 i + 2.5
 * </pre>
 *
 * <p>A slope factor is {@code C(i) / C(0)}: the energy of the slope compared
 * with flat ground. Uphill costs more, and gentle downhill costs less than flat
 * ground. Like the Pandolf terrain factors in {@link TerrainType}, it measures
 * energy, so the two can be multiplied.
 *
 * <p>One height level is {@link #LEVEL_HEIGHT_METERS} and one cell is
 * {@link #CELL_LENGTH_METERS} across, so a move can change height by at most
 * {@link Grid#MAX_HEIGHT} levels, a 30% slope.
 */
public final class SlopeCost {
    /** The height of one height level, in metres. */
    public static final double LEVEL_HEIGHT_METERS = 1.0;

    /** The distance between the centres of two neighbouring cells, in metres. */
    public static final double CELL_LENGTH_METERS = 10.0;

    // FACTORS[heightChange + Grid.MAX_HEIGHT] is the factor for that change.
    // A move changes height by -MAX_HEIGHT to +MAX_HEIGHT, so 7 factors are enough.
    private static final double[] FACTORS = buildFactors();

    private SlopeCost() {
    }

    /**
     * Returns Minetti's energy cost of walking at a gradient.
     *
     * @param gradient the height change divided by the distance walked, such as
     *        {@code 0.1} for a 10% uphill slope or {@code -0.1} for downhill
     * @return the energy in joules per kilogram per metre
     */
    public static double energyPerMeter(double gradient) {
        double i = gradient;
        return 280.5 * Math.pow(i, 5) - 58.7 * Math.pow(i, 4) - 76.8 * Math.pow(i, 3)
                + 51.9 * i * i + 19.6 * i + 2.5;
    }

    /**
     * Returns how much a change in height multiplies the cost of a move.
     *
     * @param heightChange the destination's height minus the source's height,
     *        from {@code -Grid.MAX_HEIGHT} to {@code Grid.MAX_HEIGHT}
     * @return the slope factor; {@code 1.0} for flat ground
     * @throws IllegalArgumentException if the change is outside that range
     */
    public static double factor(int heightChange) {
        if (Math.abs(heightChange) > Grid.MAX_HEIGHT) {
            throw new IllegalArgumentException("A move can change height by at most "
                    + Grid.MAX_HEIGHT + " levels.");
        }
        return FACTORS[heightChange + Grid.MAX_HEIGHT];
    }

    /**
     * Returns the cost of a move: the terrain cost times the slope factor,
     * rounded to the nearest integer and never less than {@code 1}.
     *
     * @param terrainCost the terrain cost of the cell being entered
     * @param heightChange the destination's height minus the source's height
     * @return the positive cost of the move
     * @throws IllegalArgumentException if the height change is out of range
     */
    public static int moveCost(int terrainCost, int heightChange) {
        long rounded = Math.round(terrainCost * factor(heightChange));
        return (int) Math.max(1, rounded);
    }

    /** Computes the factor for every possible height change once. */
    private static double[] buildFactors() {
        double flat = energyPerMeter(0);
        double[] factors = new double[2 * Grid.MAX_HEIGHT + 1];
        for (int change = -Grid.MAX_HEIGHT; change <= Grid.MAX_HEIGHT; change++) {
            double gradient = change * LEVEL_HEIGHT_METERS / CELL_LENGTH_METERS;
            factors[change + Grid.MAX_HEIGHT] = energyPerMeter(gradient) / flat;
        }
        return factors;
    }
}
