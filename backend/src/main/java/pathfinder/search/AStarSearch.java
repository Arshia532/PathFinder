package pathfinder.search;

import pathfinder.grid.Grid;

/**
 * A* search: expands cells in order of lowest {@code f(n) = g(n) + h(n)},
 * adding the known path cost from the start {@code g(n)} to a heuristic lower
 * bound on the remaining cost to the goal {@code h(n)}.
 *
 * <p>The heuristic is the Manhattan distance {@code |r1 - r2| + |c1 - c2|}
 * multiplied by the cheapest single move anywhere in the grid, found with one
 * scan of the grid per search. Reaching the goal takes at least that many
 * moves, and each move costs at least that much, so the heuristic never
 * overestimates the true remaining cost (admissible). It changes by at most
 * that cost per move, which is no more than the cost of the move made
 * (consistent). Every cell's first expansion is therefore already optimal, and
 * A* always finds a lowest-cost path while typically expanding far fewer cells
 * than {@link DijkstraSearch}.
 *
 * <p>The cheapest move is used rather than the cheapest terrain because moving
 * downhill can cost less than the terrain alone (see
 * {@link pathfinder.grid.SlopeCost}). On a flat grid the two are the same.
 *
 * <p>The same estimate holds for the backward side of a
 * {@link BidirectionalSearch}, which pays for the moves between a cell and the
 * goal instead, each of which also costs at least the cheapest move.
 */
public final class AStarSearch extends SearchAlgorithm {
    /** Creates a reusable A* search. */
    public AStarSearch() {
    }

    @Override
    protected Frontier createFrontier(Grid grid, int target) {
        int columns = grid.columns();
        int targetRow = target / columns;
        int targetColumn = target % columns;
        long cheapestMove = cheapestMoveCost(grid);
        return new PriorityFrontier(grid.size(), cell -> {
            long distance = (long) Math.abs(cell / columns - targetRow)
                    + Math.abs(cell % columns - targetColumn);
            return cheapestMove * distance;
        });
    }

    /**
     * Returns the cost of the cheapest move between two open neighbouring
     * cells, or 1 if the grid has no such move.
     */
    private static long cheapestMoveCost(Grid grid) {
        int cheapest = Integer.MAX_VALUE;
        int[] neighbors = new int[Grid.MAX_NEIGHBORS];
        for (int cell = 0; cell < grid.size(); cell++) {
            // A wall has no neighbours, so only moves between open cells are counted.
            int count = grid.neighbors(cell, neighbors);
            for (int i = 0; i < count; i++) {
                cheapest = Math.min(cheapest, grid.moveCost(cell, neighbors[i]));
            }
        }
        return cheapest == Integer.MAX_VALUE ? 1 : cheapest;
    }

    @Override
    protected boolean shouldUpdate(long candidateCost, long knownCost) {
        // Replace the recorded route only when a strictly cheaper one is found.
        return candidateCost < knownCost;
    }

    @Override
    protected boolean canStopBidirectional(long bestCost, long forwardPriority,
            long backwardPriority) {
        // Both priorities include a heuristic, so adding them would count it twice.
        return Math.max(forwardPriority, backwardPriority) >= bestCost;
    }
}
