# Requirements

## Problem

Pseudocode does not show why search algorithms behave differently. PathFinder
lets a student build a grid map with walls, terrain, and hills, run BFS, DFS, Dijkstra, or A* on it (also from
both ends), and replay the search one step at a time.

## Use cases

| ID | Use case | On success | On failure | Tested by |
|---|---|---|---|---|
| UC-1 | Edit the map: start, end, walls, terrain, height, size 10 to 50 | The search runs again on the new map. | Invalid edits, such as a wall on an endpoint, are ignored. | Manual check in the browser (the frontend has no automated tests) |
| UC-2 | Generate a random map or a maze from a seed | The same seed and size give the same map. A maze always has a route. | A bad seed, a size out of range, or an unreachable backend shows a message, and the map stays unchanged. | `RandomGridGeneratorTest`, `MazeGeneratorTest`, `MapServiceTest`, `MapControllerTest` |
| UC-3 | Run a search (`POST /api/search`) | Returns the steps, the path, and statistics (cells visited, path length, path cost). | An invalid map, or bidirectional DFS, returns `400` with a readable message. An unreachable end returns `found: false`; it is not an error. | `SearchControllerTest`, `ApiJsonTest` |
| UC-4 | Replay the search step by step | Shows the explored cells, then the path. | | `StepRecorderTest`; replay itself checked by hand |
| UC-5 | Save and load a map file | Loading a saved map gives back the same map. | A bad file shows a message, and the map stays unchanged. | `MapServiceTest` (export then import gives the same map), `MapControllerTest` |

## Rules

| ID | Rule | Enforced by | Tested by |
|---|---|---|---|
| R-1 | Width and height are 10 to 50. The start and end are inside the grid and are not walls. Every row has one cell per column, and each cell is a wall (`#`) or a terrain symbol. Heights are optional; when given, there is one digit from 0 to 3 per cell. | `MapRules` | `MapRulesTest`, `SearchControllerTest`, `MapControllerTest` |
| R-2 | A grid never changes after it is created. | `Grid` | `GridTest` (defensive copies), `SearchResultTest` |
| R-3 | Movement is up, right, down, or left. Edges do not wrap, and walls cannot be entered. A move costs the terrain cost of the cell entered times the slope factor of the height change (R-10); the start is free. | `Grid` | `GridTest` (neighbors at every edge), `SearchAlgorithmTest`, `HeightSearchTest` |
| R-4 | A returned path connects the start to the end through open cells, and its cost is the sum of its moves. | `SearchAlgorithm`, `SearchResult` | `SearchAlgorithmTest` (valid paths on random weighted maps), `SearchResultTest` |
| R-5 | BFS finds the fewest moves, Dijkstra and A* the lowest cost, and DFS any path. Bidirectional search keeps the same guarantee (for BFS, only when all cells cost the same). | Algorithm classes, `BidirectionalSearch` | `BreadthFirstSearchTest`, `DepthFirstSearchTest`, `DijkstraSearchTest`, `AStarSearchTest`, `BidirectionalSearchTest`, `HeightSearchTest` |
| R-6 | Each cell is discovered at most once and expanded at most once, in that order. Playback relies on this. | `SearchAlgorithm` | `SearchAlgorithmTest`, `StepRecorderTest` |
| R-7 | The same seed and size always give the same map. | `RandomGridGenerator`, `MazeGenerator` | `RandomGridGeneratorTest`, `MazeGeneratorTest`, `MapServiceTest` |
| R-8 | A failed request leaves nothing half-changed: the server stores nothing, and the frontend changes its map only after a successful response. | `pathfinder.api`, frontend | `SearchControllerTest`, `MapControllerTest` (bad requests get a 400 error); frontend part checked by hand |
| R-9 | Each terrain costs 10 × its Pandolf terrain factor: pavement 10, dirt 11, bushes 12, thick bushes 15, mud 18, sand 21. | `TerrainType` | `TerrainTypeTest`, `MapRulesTest` |
| R-10 | Each cell has a height from 0 to 3. A move's cost is multiplied by Minetti's slope factor, so uphill costs more, gentle downhill costs less, and a move can cost different amounts in each direction. A map without heights is flat. | `Grid`, `SlopeCost`, `MapRules` | `SlopeCostTest`, `GridTest`, `HeightSearchTest`, `MapRulesTest`, `MapServiceTest` |

## Limitations

- Movement is in four directions only, and grids are at most 50 by 50.
- Random maps may have no route. Mazes always have one.
- Random maps and mazes contain only walls and pavement, and are flat.
- Heights have four levels only (0 to 3).
- DFS cannot run bidirectionally.
- Nothing is stored on the server, and there are no user accounts.
- The backend requires JDK 26.
- The frontend has no automated tests.
