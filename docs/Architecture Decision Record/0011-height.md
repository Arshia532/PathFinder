# 0011: Height

Status: Implemented. `Grid` stores a height for every cell, moves cost more
uphill and less downhill, and every search pays these costs. Maps carry heights
in a `heights` layer, and the frontend's Terrain tab paints them.

## Context

[0010](0010-terrain-costs.md) made each cell's cost the energy of walking on its
ground, and left height for later. Walking uphill takes more energy than walking
on flat ground, and walking gently downhill takes less, so a lowest-cost path
should go around a hill when that saves energy.

Until now a move cost only the terrain of the cell it entered. With height, the
cost also depends on the direction of the move: going up a slope costs more
than coming down it.

## Decision

- Each cell has a height level from `0` to `Grid.MAX_HEIGHT` (3). Grids built
  without heights are flat (all `0`), so existing code and maps are unchanged.
- One level is 1 m and a cell is 10 m across, so a move between neighbours can
  have a slope of at most 30%. This stays inside the range Minetti et al. (2002)
  measured (−45% to +45%).
- The slope factor of a move is `C(i) / C(0)`, where `C` is Minetti's energy
  cost of walking at gradient `i` (height change divided by distance):

  `C(i) = 280.5 i⁵ − 58.7 i⁴ − 76.8 i³ + 51.9 i² + 19.6 i + 2.5`

  Like Pandolf's terrain factors, it is a ratio of energies, so the two can be
  multiplied.

  | Height change | Slope | Factor | Pavement | Sand |
  | ------------- | ----- | ------ | -------- | ---- |
  | −3            | −30%  | 0.88   | 9        | 19   |
  | −2            | −20%  | 0.43   | 4        | 9    |
  | −1            | −10%  | 0.45   | 5        | 9    |
  | 0             | 0%    | 1.00   | 10       | 21   |
  | +1            | +10%  | 1.96   | 20       | 41   |
  | +2            | +20%  | 3.15   | 32       | 66   |
  | +3            | +30%  | 4.47   | 45       | 94   |

- A new class `SlopeCost` in `pathfinder.grid` holds the formula and a table of
  the seven factors. `Grid.moveCost(from, to)` returns the terrain cost of `to`
  times the factor, rounded to an integer and at least `1`.
- The search loop pays `moveCost` instead of `terrainCost`. The backward side of
  a bidirectional search pays `moveCost(next, cell)`, the move in the direction
  it will be walked.
- A* multiplies the Manhattan distance by the cheapest move between any two open
  neighbours, found with one scan of the grid per search, instead of the
  cheapest terrain cost.
- Maps in `GridMap` and `SearchRequest` gain a `heights` layer with the same
  shape as `cells`: one string per row, one digit from `0` to `3` per cell. For
  example `["00000", "01230", "00000"]`. The layer is optional, so maps saved
  before height was added still load, as flat maps. `MapRules.check` checks the
  row count, row lengths and digits, and fills in flat heights when the layer is
  missing, so the API always returns `heights`. Random maps and mazes are flat.
- Frontend: the Terrain tab has a Height control with four levels (Flat, 1 m,
  2 m, 3 m) that paints heights without changing the ground. A raised cell shows
  a ring inside it that thickens with each level, so height stays visible over
  terrain colours and search marks. The legend lists the levels and the factors
  for one level up and down. `src/data/height.ts` mirrors `SlopeCost` for the
  legend and the mock API.

## Consequences

- Costs stay integers and in units of energy, so path costs can still be read as
  pavement steps (`cost / 10`).
- A move can cost more than the grid's terrain limit: sand at +30% costs 94.
  This is still below `Grid.MAX_TERRAIN_COST` (100), as 0010 asked to check.
- Gentle downhill costs less than flat ground, as in Minetti's measurements.
  Every move still costs at least `1`, so Dijkstra's algorithm stays correct.
- A* stays admissible and consistent, because no move costs less than the
  cheapest move it assumes. On a flat map the cheapest move is the cheapest
  terrain, so A* behaves as before. On a hilly map the estimate is lower, so A*
  expands more cells than on a flat one, but still finds a lowest-cost path.
- BFS and DFS still ignore costs when choosing a route, so BFS climbs straight
  over a hill and reports the cost of doing so.
- `Grid` equality now includes heights.
- Walls keep their height, like their terrain, so removing a wall restores the
  ground underneath. Erasing terrain keeps the height; painting Flat clears it.
- The slope factors exist in both Java and TypeScript. They must be changed
  together, as with the terrain costs in [0010](0010-terrain-costs.md).

## Verification

- `GridTest` checks that grids are flat by default, that heights are stored,
  copied and limited to 0–3, and that equality includes heights.
- `SlopeCostTest` checks Minetti's level-ground cost, every factor, that uphill
  costs more and downhill less, rounding, the minimum of `1`, that steep sand
  stays under 100, and that a move up costs more than the same move down.
- `MapRulesTest` checks that a map without heights is flat, that heights reach
  the grid, and that wrong row counts, row lengths and digits above 3 are
  rejected. `ApiJsonTest` reads `heights` from a request and treats a missing
  layer as flat.
- `MapControllerTest` checks that generated maps return flat heights, that
  export and import keep heights, that a file without heights loads flat, and
  that an invalid height is rejected with `400`. `SearchControllerTest` checks
  over HTTP that BFS climbs over a ridge (7 moves, cost 104) while Dijkstra and
  A*, one-way and from both ends, walk around it (9 moves, cost 90).
- `HeightSearchTest` checks that Dijkstra, A* and both bidirectional versions
  walk around a ridge (6 moves, cost 60) while BFS climbs over it (4 moves,
  cost 74), that a slope costs 60 going up and 15 coming down, that A* finds the
  cheapest path when downhill moves cost less than the terrain (41, not 51), and
  that every lowest-cost search matches a reference on 200 random hilly maps.
- `clean verify` passes on JDK 26 (184 tests), and the frontend passes
  `npm run build` and `npm run lint`.
