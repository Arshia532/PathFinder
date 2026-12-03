# Requirements

## Problem

Pseudocode does not show why search algorithms behave differently. PathFinder
lets a student build a grid map with walls and terrain, run BFS, DFS, Dijkstra, or A* on it (also from
both ends), and replay the search one step at a time.

## Use cases

| ID | Use case | On success | On failure |
|---|---|---|---|
| UC-1 | Edit the map: start, end, walls, terrain, size 10 to 50 | The search runs again on the new map. | Invalid edits, such as a wall on an endpoint, are ignored. |
| UC-2 | Generate a random map or a maze from a seed | The same seed and size give the same map. A maze always has a route. | A bad seed, a size out of range, or an unreachable backend shows a message, and the map stays unchanged. |
| UC-3 | Run a search (`POST /api/search`) | Returns the steps, the path, and statistics (cells visited, path length, path cost). | An invalid map, or bidirectional DFS, returns `400` with a readable message. An unreachable end returns `found: false`; it is not an error. |
| UC-4 | Replay the search step by step | Shows the explored cells, then the path. | |
| UC-5 | Save and load a map file | Loading a saved map gives back the same map. | A bad file shows a message, and the map stays unchanged. |

## Rules

| ID | Rule | Enforced by |
|---|---|---|
| R-1 | Width and height are 10 to 50. The start and end are inside the grid and are not walls. Every row has one cell per column, and each cell is a wall (`#`) or a terrain symbol. | `MapRules` |
| R-2 | A grid never changes after it is created. | `Grid` |
| R-3 | Movement is up, right, down, or left. Edges do not wrap, and walls cannot be entered. Entering a cell costs its terrain cost; the start is free. | `Grid` |
| R-4 | A returned path connects the start to the end through open cells, and its cost is the sum of the cells entered. | `SearchAlgorithm`, `SearchResult` |
| R-5 | BFS finds the fewest moves, Dijkstra and A* the lowest cost, and DFS any path. Bidirectional search keeps the same guarantee (for BFS, only when all cells cost the same). | Algorithm classes, `BidirectionalSearch` |
| R-6 | Each cell is discovered at most once and expanded at most once, in that order. Playback relies on this. | `SearchAlgorithm` |
| R-7 | The same seed and size always give the same map. | `RandomGridGenerator`, `MazeGenerator` |
| R-8 | A failed request leaves nothing half-changed: the server stores nothing, and the frontend changes its map only after a successful response. | `pathfinder.api`, frontend |
| R-9 | Each terrain costs 10 × its Pandolf terrain factor: pavement 10, dirt 11, bushes 12, thick bushes 15, mud 18, sand 21. | `TerrainType` |

## Limitations

- Movement is in four directions only, and grids are at most 50 by 50.
- Random maps may have no route. Mazes always have one.
- Random maps and mazes contain only walls and pavement.
- Height (slopes) is not supported yet.
- DFS cannot run bidirectionally.
- Nothing is stored on the server, and there are no user accounts.
- The backend requires JDK 26.
- The frontend has no automated tests.
