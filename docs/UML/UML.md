# UML class diagram

The Java backend, grouped by package. GitHub renders this diagram directly.
Only the main members are shown. `+` public, `#` protected, `~` package-private;
an *italic* method is abstract, an underlined one is static.

```mermaid
classDiagram
    direction TB

    namespace api {
        class SearchController
        class MapController
        class SearchService {
            ~search(SearchRequest) SearchResponse
        }
        class MapService {
            ~random(RandomMapRequest) GridMap
            ~maze(RandomMapRequest) GridMap
            ~export(GridMap) String
            ~importMap(String) GridMap
        }
        class MapRules {
            ~check(GridMap) GridMap$
            ~toGrid(GridMap) Grid$
        }
        class StepRecorder {
            ~observer(SearchSide) SearchObserver
            ~steps() List~SearchStep~
        }
    }

    namespace search {
        class SearchAlgorithm {
            <<abstract>>
            +search(Grid, Position start, Position goal, SearchObserver) SearchResult
            #createFrontier(Grid, int target) Frontier*
            #shouldUpdate(long candidateCost, long knownCost) boolean*
        }
        class SearchRun {
            <<inner class>>
            ~step()
            ~result() SearchResult
        }
        class BreadthFirstSearch
        class DepthFirstSearch
        class DijkstraSearch
        class AStarSearch
        class BidirectionalSearch {
            +search(Grid, Position start, Position goal) SearchResult
        }
        class Frontier {
            <<interface>>
            +push(int cell, long cost)
            +pop() int
            +isEmpty() boolean
        }
        class QueueFrontier
        class StackFrontier
        class PriorityFrontier
        class SearchObserver {
            <<interface>>
            +cellDiscovered(int cell)
            +cellExpanded(int cell)
        }
        class SearchResult {
            <<record>>
            +List~Position~ path
            +long cost
            +int expandedCount
        }
    }

    namespace generation {
        class RandomGridGenerator {
            +generate(int rows, int columns, long seed, double wallProbability) Grid
        }
        class MazeGenerator {
            +generate(int rows, int columns, long seed) Maze
        }
    }

    namespace grid {
        class Grid {
            <<final>>
            -boolean[] blocked
            -int[] terrainCosts
            +neighbors(int index, int[] buffer) int
            +terrainCost(int index) int
        }
        class Position {
            <<record>>
            +int row
            +int column
        }
        class TerrainType {
            <<enumeration>>
            PAVEMENT
            DIRT
            BUSHES
            THICK_BUSHES
            MUD
            SAND
            +symbol() char
            +cost() int
            +fromSymbol(char symbol) TerrainType$
        }
    }

    SearchController --> SearchService
    MapController --> MapService
    SearchService ..> MapRules
    SearchService ..> StepRecorder
    SearchService ..> SearchAlgorithm : chooses
    SearchService ..> BidirectionalSearch
    MapService ..> MapRules
    MapRules ..> TerrainType
    MapRules ..> Grid : creates
    MapService --> RandomGridGenerator
    MapService --> MazeGenerator
    StepRecorder ..> SearchObserver : creates one per side

    SearchAlgorithm <|-- BreadthFirstSearch
    SearchAlgorithm <|-- DepthFirstSearch
    SearchAlgorithm <|-- DijkstraSearch
    SearchAlgorithm <|-- AStarSearch
    SearchAlgorithm ..> SearchRun : creates per search
    SearchRun --> Frontier
    SearchRun --> SearchObserver
    SearchRun --> Grid
    SearchRun ..> SearchResult : builds
    Frontier <|.. QueueFrontier
    Frontier <|.. StackFrontier
    Frontier <|.. PriorityFrontier
    BidirectionalSearch o-- SearchAlgorithm : wraps

    RandomGridGenerator ..> Grid : creates
    MazeGenerator ..> Grid : creates
    Grid ..> Position
```

- BFS uses `QueueFrontier`, DFS uses `StackFrontier`, and Dijkstra and A* use
  `PriorityFrontier`.
- Not shown: the JSON records (`SearchRequest`, `SearchResponse`, `GridMap`, and
  so on), `ApiErrorHandler`, and the exception class.
