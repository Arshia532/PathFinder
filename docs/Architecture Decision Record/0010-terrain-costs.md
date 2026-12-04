# 0010: Terrain costs

Status: Implemented. Maps carry terrain through a single `cells` layer, costs
come from the Pandolf terrain factors, and `POST /api/search` runs every
algorithm on terrain-weighted grids. Height (slopes) is added in
[0011](0011-height.md).

## Context

`Grid` has supported weighted cells since [0001](0001-grid-foundation.md), and
Dijkstra and A* ([0008](0008-dijkstra-and-astar.md)) find lowest-cost paths, but
API requests only carried walls, so every searched cell cost `1`. The frontend's
Terrain tab was locked.

The costs need a source that can be defended rather than numbers picked for the
demo. They also need a map format that stores walls and terrain together, and
A* must stay admissible once costs vary.

## Decision

- Use the terrain factors `η` of the Pandolf load-carriage equation (Pandolf,
  Givoni and Goldman, 1977; factors measured by Soule and Goldman, 1972). A
  factor is the energy of walking on that ground relative to pavement.
- Store each cost as the integer `10 × η`, so one cost point is a tenth of a
  step on pavement:

  | Terrain      | Pandolf's name | Symbol | `η` | Cost |
  | ------------ | -------------- | ------ | --- | ---- |
  | Pavement     | Blacktop road  | `.`    | 1.0 | 10   |
  | Dirt         | Dirt road      | `d`    | 1.1 | 11   |
  | Bushes       | Light brush    | `b`    | 1.2 | 12   |
  | Thick bushes | Heavy brush    | `t`    | 1.5 | 15   |
  | Mud          | Swampy bog     | `m`    | 1.8 | 18   |
  | Sand         | Loose sand     | `s`    | 2.1 | 21   |

  The app shows everyday names, and the table keeps Pandolf's names for
  reference. Snow is left out because its factor depends on depth. Stone and
  gravel are left out because Pandolf's table has no factor for them.
- Add `public enum TerrainType` in `pathfinder.grid` with each terrain's
  symbol, cost and factor, `MIN_COST` (10), `MAX_COST` (21), and
  `WALL_SYMBOL` (`#`). `Grid` stays general: it knows costs, not terrain names.
- Replace the `walls` list in `GridMap` and `SearchRequest` with `cells`: one
  string per row, one character per cell, `#` for a wall or a terrain symbol.
  For example `["..#..", ".mmt.", "#...."]`. Old map files are not supported,
  because the project has no users yet.
- `MapRules` checks the row count, each row's length, and every character, and
  still rejects a wall on the start or end. `MapRules.toGrid` builds the search
  grid with `TerrainType.MAX_COST` as its limit, so a cost above sand cannot
  enter a search. `Grid`'s hard cap of 100 is unchanged.
- Random maps and mazes are walls and pavement only.
- A* multiplies the Manhattan distance by the cheapest terrain cost of any open
  cell, found with one scan of the grid per search.
- `pathCost` in the API stays the raw integer sum. The frontend shows it as
  pavement steps (`cost / 10`), for example "effort of 34.1 pavement steps".
- Frontend: the Terrain tab paints the six terrains (pavement acts as an
  eraser), each terrain has a colour and a legend entry with its factor, and
  search marks are tinted over the ground so terrain stays visible during
  playback.

## Consequences

- Every cost in the app traces back to a published table, and the costs stay
  integers, so search code keeps using `int` and `long`.
- A plain cell now costs 10 instead of 1, so path costs are ten times larger
  than before on maps without terrain.
- A* stays admissible and consistent: reaching the goal takes at least the
  Manhattan distance in moves, and every entered cell is open and costs at
  least the cheapest open cost. Scaling the estimate keeps A* as focused on a
  pavement map as it was with cost `1`; without it, A* on costs of 10 would
  behave almost like Dijkstra. The same bound holds for the backward side of a
  bidirectional search ([0009](0009-bidirectional-search.md)), which pays for
  the cell it leaves; the stopping rule is unchanged.
- BFS and DFS ignore terrain when choosing a route, but report the cost of the
  path they return. As [0009](0009-bidirectional-search.md) anticipated,
  bidirectional BFS chooses its meeting cell by cost, so on mixed terrain its
  path may not have the fewest moves. The frontend says so.
- A wall stores no terrain, so erasing a wall leaves pavement.
- Height is a later change. It should use the energy cost of walking on slopes
  measured by Minetti et al. (2002), which keeps all costs in units of energy.
  Tobler's hiking function gives walking speed and would mix units. The
  maximum cost then becomes sand's cost times the steepest slope's factor, and
  `Grid`'s cap of 100 should be checked against it.

## Verification

- `TerrainTypeTest` checks every cost, the factor, the cost limits, and symbol
  lookups, including that walls and unknown symbols have no terrain.
- `MapRulesTest` checks every terrain symbol, wrong row counts and lengths,
  unknown characters, a wall on the end, and that `toGrid` sets each cost and
  the limit of 21.
- `MapServiceTest` and `MapControllerTest` check that random maps and mazes
  return valid `cells` rows, that export and import keep terrain, and that an
  unknown character or a file without `cells` is rejected with `400`.
- `SearchControllerTest` checks that BFS crosses four columns of sand (7 moves,
  cost 114) while Dijkstra and A*, one-way and from both ends, walk around
  them (9 moves, cost 90).
- `AStarSearchTest` checks that on a 20 × 20 grid of cost 10, with a cheaper
  wall that must be ignored, A* expands 39 cells, as on a cost-`1` grid.
- `clean verify` passes on JDK 26 (157 tests), and the frontend passes
  `npm run build` and `npm run lint`.
