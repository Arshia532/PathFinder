package pathfinder.api;

import java.util.ArrayList;
import java.util.List;

import pathfinder.grid.Grid;
import pathfinder.grid.Position;
import pathfinder.search.SearchObserver;

/**
 * Builds the playback steps of one search from its observer events. A
 * bidirectional search reports through one observer per side; both write to the
 * same list, so the steps stay in the order they happened.
 */
final class StepRecorder {
    private final Grid grid;
    private final List<SearchStep> steps = new ArrayList<>();
    private final List<Position> discovered = new ArrayList<>();
    private Position expanded;
    private SearchSide expandedSide;

    StepRecorder(Grid grid) {
        this.grid = grid;
    }

    /**
     * Returns an observer that records the steps of one side of the search.
     *
     * @param side the side whose events the observer receives
     * @return the observer
     */
    SearchObserver observer(SearchSide side) {
        return new SearchObserver() {
            @Override
            public void cellExpanded(int cell) {
                finishStep();
                expanded = grid.positionAt(cell);
                expandedSide = side;
            }

            @Override
            public void cellDiscovered(int cell) {
                // Each side's start is discovered before any expansion; it is the initial
                // frontier, not a step
                if (expanded != null) {
                    discovered.add(grid.positionAt(cell));
                }
            }
        };
    }

    /**
     * Returns the recorded steps; call after the search has finished.
     *
     * @return one step per expanded cell, in order
     */
    List<SearchStep> steps() {
        finishStep();
        return List.copyOf(steps);
    }

    private void finishStep() {
        if (expanded != null) {
            steps.add(new SearchStep(expanded, discovered, expandedSide));
            discovered.clear();
            expanded = null;
        }
    }
}
