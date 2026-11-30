package pathfinder.search;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import pathfinder.grid.Grid;
import pathfinder.grid.Position;

/**
 * Bidirectional search: runs a wrapped algorithm from the start toward the goal
 * and from the goal toward the start, one step on each side in turn, and joins
 * the two halves at the cell where they meet.
 *
 * <p>Each side is an ordinary run of the wrapped {@link SearchAlgorithm}, so that
 * algorithm still decides the expansion order. The search keeps the cheapest cell
 * reached by both sides and stops once the wrapped algorithm's stopping rule
 * shows that no cheaper route is possible. Dijkstra's algorithm and A* therefore
 * still find a lowest-cost path; breadth-first search finds a path with the
 * fewest moves when every cell has the same terrain cost.
 *
 * <p>Instances hold no state between searches, so one instance can be reused and
 * shared between threads.
 */
public final class BidirectionalSearch {
    /** The message of the exception thrown for an algorithm that cannot run from both ends. */
    public static final String UNSUPPORTED_MESSAGE =
            "This algorithm cannot search from both ends at once.";

    private static final int NO_MEETING = -1;

    private final SearchAlgorithm algorithm;

    /**
     * Creates a bidirectional version of an algorithm.
     *
     * @param algorithm the search to run from each end
     * @throws NullPointerException     if {@code algorithm} is null
     * @throws IllegalArgumentException if the algorithm cannot run from both
     *                                  ends (with {@link #UNSUPPORTED_MESSAGE})
     */
    public BidirectionalSearch(SearchAlgorithm algorithm) {
        this.algorithm = Objects.requireNonNull(algorithm, "algorithm");
        if (!supports(algorithm)) {
            throw new IllegalArgumentException(UNSUPPORTED_MESSAGE);
        }
    }

    /**
     * Tests whether an algorithm can run from both ends at once.
     *
     * @param algorithm the algorithm to check
     * @return whether {@link #BidirectionalSearch(SearchAlgorithm)} accepts it
     * @throws NullPointerException if {@code algorithm} is null
     */
    public static boolean supports(SearchAlgorithm algorithm) {
        return Objects.requireNonNull(algorithm, "algorithm").supportsBidirectional();
    }

    /**
     * Searches for a path from {@code start} to {@code goal} from both ends.
     *
     * @param grid  the map to search
     * @param start the starting cell
     * @param goal  the destination cell
     * @return the path found, or an unreachable result
     * @throws NullPointerException      if any argument is null
     * @throws IndexOutOfBoundsException if an endpoint is outside the grid
     * @throws IllegalArgumentException  if an endpoint is a wall, with the same
     *                                   messages as {@link SearchAlgorithm}
     */
    public SearchResult search(Grid grid, Position start, Position goal) {
        return search(grid, start, goal, SearchObserver.NONE, SearchObserver.NONE);
    }

    /**
     * Searches for a path from {@code start} to {@code goal} from both ends,
     * reporting each side's steps to its own observer in the order they happen.
     *
     * @param grid             the map to search
     * @param start            the starting cell
     * @param goal             the destination cell
     * @param forwardObserver  receives the steps of the search from the start
     * @param backwardObserver receives the steps of the search from the goal
     * @return the path found, or an unreachable result
     * @throws NullPointerException      if any argument is null
     * @throws IndexOutOfBoundsException if an endpoint is outside the grid
     * @throws IllegalArgumentException  if an endpoint is a wall, with the same
     *                                   messages as {@link SearchAlgorithm}
     */
    public SearchResult search(Grid grid, Position start, Position goal,
            SearchObserver forwardObserver, SearchObserver backwardObserver) {
        Objects.requireNonNull(grid, "grid");
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(goal, "goal");
        Objects.requireNonNull(forwardObserver, "forwardObserver");
        Objects.requireNonNull(backwardObserver, "backwardObserver");
        int source = grid.indexOf(start);
        int target = grid.indexOf(goal);
        SearchAlgorithm.checkEndpoints(grid, source, target);

        SearchAlgorithm.SearchRun forward =
                algorithm.newRun(grid, source, target, false, forwardObserver);
        SearchAlgorithm.SearchRun backward =
                algorithm.newRun(grid, target, source, true, backwardObserver);
        Meeting meeting = new Meeting(forward, backward);
        forward.onReached(meeting::consider);
        backward.onReached(meeting::consider);
        meeting.consider(source);

        boolean forwardTurn = true;
        while (!forward.isFinished() && !backward.isFinished()) {
            if (meeting.cell != NO_MEETING && algorithm.canStopBidirectional(
                    meeting.cost, forward.peekPriority(), backward.peekPriority())) {
                break;
            }
            if (forwardTurn) {
                forward.step();
            } else {
                backward.step();
            }
            forwardTurn = !forwardTurn;
        }

        int expandedCount = forward.expandedCount() + backward.expandedCount();
        if (meeting.cell == NO_MEETING) {
            return SearchResult.unreachable(expandedCount);
        }
        List<Position> path = new ArrayList<>(forward.pathTo(meeting.cell));
        List<Position> fromGoal = backward.pathTo(meeting.cell);
        for (int i = fromGoal.size() - 2; i >= 0; i--) {
            path.add(fromGoal.get(i));
        }
        return new SearchResult(path, meeting.cost, expandedCount);
    }

    /** The cheapest cell reached by both sides so far. */
    private static final class Meeting {
        private final SearchAlgorithm.SearchRun forward;
        private final SearchAlgorithm.SearchRun backward;
        private int cell = NO_MEETING;
        private long cost = SearchAlgorithm.UNREACHED;

        private Meeting(SearchAlgorithm.SearchRun forward, SearchAlgorithm.SearchRun backward) {
            this.forward = forward;
            this.backward = backward;
        }

        /** Keeps {@code candidate} if both sides reached it and it gives a cheaper route. */
        private void consider(int candidate) {
            long forwardCost = forward.costOf(candidate);
            long backwardCost = backward.costOf(candidate);
            if (forwardCost == SearchAlgorithm.UNREACHED
                    || backwardCost == SearchAlgorithm.UNREACHED) {
                return;
            }
            long total = forwardCost + backwardCost;
            if (total < cost) {
                cost = total;
                cell = candidate;
            }
        }
    }
}
