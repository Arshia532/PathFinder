package pathfinder.search;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.IntConsumer;

import pathfinder.grid.Grid;
import pathfinder.grid.Position;

/**
 * The base class of every grid search. It contains the single search loop that
 * all algorithms share; each subclass only answers two questions:
 *
 * <ol>
 *   <li>{@link #createFrontier(Grid, int) Which frontier?} The frontier's pop
 *       order decides which discovered cell is expanded next.</li>
 *   <li>{@link #shouldUpdate(long, long) Keep a newly found route?} When a
 *       cell is reached again by a different route, should that route replace
 *       the one already recorded?</li>
 * </ol>
 *
 * <p>This is the Template Method pattern: {@link #search} is {@code final}, so
 * the loop and its rules are identical for every algorithm, while the two
 * {@code protected abstract} methods are the steps subclasses fill in.
 *
 * <p>Endpoint rules: endpoints outside the grid or on walls are rejected. A
 * start on a wall and a destination on a wall have separate messages; when
 * both are walls, the start is reported.
 * Identical traversable endpoints succeed at once with zero moves and zero cost.
 * An unreachable goal produces a result whose {@link SearchResult#found()} is
 * {@code false}.
 *
 * <p>Instances hold no state between searches, so one instance can be reused
 * and shared between threads. Each search takes time and memory proportional
 * to the number of grid cells.
 */
public abstract class SearchAlgorithm {
    /** The cost recorded for a cell that no route has reached yet. */
    protected static final long UNREACHED = Long.MAX_VALUE;

    /** The message of the exception thrown when the start cell is a wall. */
    public static final String START_BLOCKED_MESSAGE =
            "The start cell is a wall. Choose a traversable start cell.";

    /** The message of the exception thrown when the destination cell is a wall. */
    public static final String DESTINATION_BLOCKED_MESSAGE =
            "The destination cell is a wall. Choose a traversable destination cell.";

    /** The parent of the start cell, where every path begins. */
    private static final int NO_PARENT = -1;

    /** Creates an algorithm; called by subclass constructors. */
    protected SearchAlgorithm() {
    }

    /**
     * Searches for a path from {@code start} to {@code goal}.
     *
     * @param grid the map to search
     * @param start the starting cell
     * @param goal the destination cell
     * @return the path found, or an unreachable result
     * @throws NullPointerException if any argument is null
     * @throws IndexOutOfBoundsException if an endpoint is outside the grid
     * @throws IllegalArgumentException if the start is a wall (with
     *         {@link #START_BLOCKED_MESSAGE}) or the destination is a wall
     *         (with {@link #DESTINATION_BLOCKED_MESSAGE})
     */
    public final SearchResult search(Grid grid, Position start, Position goal) {
        return search(grid, start, goal, SearchObserver.NONE);
    }

    /**
     * Searches for a path from {@code start} to {@code goal}, reporting each
     * cell to {@code observer} when it is first discovered and when it is
     * expanded.
     *
     * @param grid the map to search
     * @param start the starting cell
     * @param goal the destination cell
     * @param observer receives each search step
     * @return the path found, or an unreachable result
     * @throws NullPointerException if any argument is null
     * @throws IndexOutOfBoundsException if an endpoint is outside the grid
     * @throws IllegalArgumentException if the start is a wall (with
     *         {@link #START_BLOCKED_MESSAGE}) or the destination is a wall
     *         (with {@link #DESTINATION_BLOCKED_MESSAGE})
     */
    public final SearchResult search(Grid grid, Position start, Position goal,
                                     SearchObserver observer) {
        Objects.requireNonNull(grid, "grid");
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(goal, "goal");
        Objects.requireNonNull(observer, "observer");
        int source = grid.indexOf(start);
        int target = grid.indexOf(goal);
        checkEndpoints(grid, source, target);

        SearchRun run = newRun(grid, source, target, false, observer);
        while (!run.isFinished()) {
            run.step();
        }
        return run.result();
    }

    /**
     * Starts a search that can be advanced one expansion at a time.
     *
     * @param grid the map to search
     * @param source the starting cell's row-major index
     * @param target the goal cell's row-major index
     * @param backward whether the run moves against the direction of travel,
     *        paying for each move as it is walked from the start to the goal
     * @param observer receives each search step
     * @return the new run
     */
    final SearchRun newRun(Grid grid, int source, int target, boolean backward,
                           SearchObserver observer) {
        return new SearchRun(grid, source, target, backward, observer);
    }

    /**
     * Rejects endpoints that are walls, reporting the start first.
     *
     * @param grid the map being searched
     * @param source the starting cell's row-major index
     * @param target the goal cell's row-major index
     * @throws IllegalArgumentException if the start is a wall (with
     *         {@link #START_BLOCKED_MESSAGE}) or the destination is a wall
     *         (with {@link #DESTINATION_BLOCKED_MESSAGE})
     */
    static void checkEndpoints(Grid grid, int source, int target) {
        // The start is checked first, so it is the one reported when both are walls.
        if (grid.isBlocked(source)) {
            throw new IllegalArgumentException(START_BLOCKED_MESSAGE);
        }
        if (grid.isBlocked(target)) {
            throw new IllegalArgumentException(DESTINATION_BLOCKED_MESSAGE);
        }
    }

    /**
     * Creates the empty frontier for one search. Its pop order defines the
     * order in which cells are expanded.
     *
     * @param grid the map being searched, for sizing the frontier
     * @param target the goal cell's row-major index, for frontiers that
     *        prioritize cells close to the goal
     * @return a new, empty frontier
     */
    protected abstract Frontier createFrontier(Grid grid, int target);

    /**
     * Decides whether a newly found route to an unexpanded cell replaces the
     * route already recorded for it. Returning {@code true} records the new
     * parent and cost and pushes the cell onto the frontier again.
     *
     * @param candidateCost the total cost of the newly found route
     * @param knownCost the cost of the recorded route, or {@link #UNREACHED}
     *        if the cell has not been reached before
     * @return whether to record the new route
     */
    protected abstract boolean shouldUpdate(long candidateCost, long knownCost);

    /**
     * Tells whether this algorithm can run from both ends at once with
     * {@link BidirectionalSearch}.
     *
     * @return {@code true} unless a subclass opts out
     */
    protected boolean supportsBidirectional() {
        return true;
    }

    /**
     * Decides whether a bidirectional search can stop because no route cheaper
     * than the best one found through a meeting cell is still possible. The
     * default suits frontiers whose priorities are path costs.
     *
     * @param bestCost the cost of the cheapest route found so far
     * @param forwardPriority the priority of the forward side's next cell
     * @param backwardPriority the priority of the backward side's next cell
     * @return whether to stop searching
     */
    protected boolean canStopBidirectional(long bestCost, long forwardPriority,
                                           long backwardPriority) {
        return forwardPriority + backwardPriority >= bestCost;
    }

    /** Follows parent links back from the goal, then reverses them into start-to-goal order. */
    private static List<Position> tracePath(Grid grid, int[] parent, int target) {
        List<Position> path = new ArrayList<>();
        for (int cell = target; cell != NO_PARENT; cell = parent[cell]) {
            path.add(grid.positionAt(cell));
        }
        Collections.reverse(path);
        return path;
    }

    /**
     * One search in progress from a source cell toward a target cell, advanced
     * one expansion at a time.
     */
    final class SearchRun {
        private final Grid grid;
        private final int target;
        private final boolean backward;
        private final SearchObserver observer;
        private final int[] parent;
        private final long[] cost;
        private final boolean[] expanded;
        private final int[] neighbors = new int[Grid.MAX_NEIGHBORS];
        private final Frontier frontier;
        private int expandedCount;
        private boolean reachedTarget;
        private IntConsumer reachedListener = cell -> { };

        /**
         * Starts a search by discovering the source cell.
         *
         * @param grid the map to search
         * @param source the starting cell's row-major index
         * @param target the goal cell's row-major index
         * @param backward whether to pay for moves in the reverse direction
         * @param observer receives each search step
         */
        SearchRun(Grid grid, int source, int target, boolean backward,
                  SearchObserver observer) {
            this.grid = grid;
            this.target = target;
            this.backward = backward;
            this.observer = observer;

            // Per-search state, indexed by cell. parent[] is only read for reached cells.
            int cellCount = grid.size();
            parent = new int[cellCount];
            cost = new long[cellCount];
            Arrays.fill(cost, UNREACHED);
            expanded = new boolean[cellCount];
            frontier = createFrontier(grid, target);

            parent[source] = NO_PARENT;
            cost[source] = 0;
            frontier.push(source, 0);
            observer.cellDiscovered(source);
        }

        /**
         * Tests whether the search has reached the target or run out of cells.
         *
         * @return whether no more steps can be taken
         */
        boolean isFinished() {
            return reachedTarget || frontier.isEmpty();
        }

        /**
         * Takes the next cell from the frontier and expands it. Call only while
         * {@link #isFinished()} is {@code false}.
         */
        void step() {
            int cell = frontier.pop();
            if (expanded[cell]) {
                return; // An outdated copy of a cell that was already handled.
            }
            expanded[cell] = true;
            expandedCount++;
            observer.cellExpanded(cell);
            if (cell == target) {
                reachedTarget = true;
                return;
            }

            int neighborCount = grid.neighbors(cell, neighbors);
            for (int i = 0; i < neighborCount; i++) {
                int next = neighbors[i];
                if (expanded[next]) {
                    continue; // An expanded cell's route is final.
                }
                // A move's cost depends on its direction (uphill or downhill). A backward
                // run explores the path in reverse, so it pays for walking from next to cell.
                int moveCost = backward ? grid.moveCost(next, cell) : grid.moveCost(cell, next);
                long nextCost = cost[cell] + moveCost;
                long knownCost = cost[next];
                if (shouldUpdate(nextCost, knownCost)) {
                    parent[next] = cell;
                    cost[next] = nextCost;
                    reachedListener.accept(next);
                    frontier.push(next, nextCost);
                    if (knownCost == UNREACHED) {
                        // Report only the first route; later ones just replace it.
                        observer.cellDiscovered(next);
                    }
                }
            }
        }

        /**
         * Builds the outcome of the search so far.
         *
         * @return the path to the target, or an unreachable result
         */
        SearchResult result() {
            if (!reachedTarget) {
                return SearchResult.unreachable(expandedCount);
            }
            return new SearchResult(tracePath(grid, parent, target), cost[target], expandedCount);
        }

        /**
         * Returns the cost recorded for a cell so far.
         *
         * @param cell the cell's row-major index
         * @return the cost from this run's source, or {@link #UNREACHED}
         */
        long costOf(int cell) {
            return cost[cell];
        }

        /**
         * Returns how many cells this run has expanded.
         *
         * @return the expanded-cell count
         */
        int expandedCount() {
            return expandedCount;
        }

        /**
         * Returns the priority of the cell this run would expand next.
         *
         * @return that priority, or {@link #UNREACHED} if the frontier is empty
         */
        long peekPriority() {
            return frontier.isEmpty() ? UNREACHED : frontier.peekPriority();
        }

        /**
         * Returns the cells from this run's source to a reached cell.
         *
         * @param cell a reached cell's row-major index
         * @return the cells in source-to-cell order
         */
        List<Position> pathTo(int cell) {
            return tracePath(grid, parent, cell);
        }

        /**
         * Sets the listener called each time a cell gets a new or cheaper cost.
         *
         * @param listener receives the cell's row-major index
         */
        void onReached(IntConsumer listener) {
            reachedListener = Objects.requireNonNull(listener, "listener");
        }
    }
}
