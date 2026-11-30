package pathfinder.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import pathfinder.grid.Grid;
import pathfinder.grid.Position;
import pathfinder.search.BreadthFirstSearch;
import pathfinder.search.DepthFirstSearch;
import pathfinder.search.SearchObserver;
import pathfinder.search.SearchResult;

class StepRecorderTest {

    @Test
    void groupsDiscoveriesUnderTheExpandedCell() {
        Grid grid = new Grid(2, 2);
        StepRecorder recorder = new StepRecorder(grid);
        SearchObserver forward = recorder.observer(SearchSide.FORWARD);

        forward.cellDiscovered(0); // start
        forward.cellExpanded(0);
        forward.cellDiscovered(1);
        forward.cellDiscovered(2);
        forward.cellExpanded(1);

        assertEquals(List.of(
                new SearchStep(new Position(0, 0),
                        List.of(new Position(0, 1), new Position(1, 0)), SearchSide.FORWARD),
                new SearchStep(new Position(0, 1), List.of(), SearchSide.FORWARD)),
                recorder.steps());
    }

    @Test
    void recordsOneStepPerExpansionEndingAtTheGoal() {
        Grid grid = new Grid(1, 3);
        StepRecorder recorder = new StepRecorder(grid);

        SearchResult result = new BreadthFirstSearch()
                .search(grid, new Position(0, 0), new Position(0, 2),
                        recorder.observer(SearchSide.FORWARD));
        List<SearchStep> steps = recorder.steps();

        assertEquals(result.expandedCount(), steps.size());
        assertEquals(new Position(0, 2), steps.getLast().expanded());
        assertEquals(List.of(), steps.getLast().discovered());
    }

    @Test
    void discoversEachCellAtMostOnce() {
        Grid grid = new Grid(5, 5);
        StepRecorder recorder = new StepRecorder(grid);

        new DepthFirstSearch().search(grid, new Position(0, 0), new Position(4, 4),
                recorder.observer(SearchSide.FORWARD));

        Set<Position> seen = new HashSet<>();
        for (SearchStep step : recorder.steps()) {
            for (Position cell : step.discovered()) {
                assertTrue(seen.add(cell), "discovered twice: " + cell);
            }
        }
    }

    @Test
    void keepsBothSidesStepsInTheOrderTheyHappen() {
        Grid grid = new Grid(1, 4);
        StepRecorder recorder = new StepRecorder(grid);
        SearchObserver forward = recorder.observer(SearchSide.FORWARD);
        SearchObserver backward = recorder.observer(SearchSide.BACKWARD);

        forward.cellDiscovered(0);
        backward.cellDiscovered(3);
        forward.cellExpanded(0);
        forward.cellDiscovered(1);
        backward.cellExpanded(3);
        backward.cellDiscovered(2);

        assertEquals(List.of(
                new SearchStep(new Position(0, 0), List.of(new Position(0, 1)), SearchSide.FORWARD),
                new SearchStep(new Position(0, 3), List.of(new Position(0, 2)), SearchSide.BACKWARD)),
                recorder.steps());
    }
}