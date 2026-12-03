# 0009: Bidirectional search

Status: Implemented. `BidirectionalSearch` runs BFS, Dijkstra, or A* from both
ends on the shared search loop, and `POST /api/search` serves
`bidirectional: true`. DFS does not support it. Terrain costs reached API
requests in [0010](0010-terrain-costs.md).

## Context

The frontend has a Bi-directional switch, and the API format already has a
`side` on every step (see [0006](0006-http-api.md)), but the API answered
`bidirectional: true` with `400`. ADR [0004](0004-shared-search-engine.md)
expected bidirectional search to need its own driver, because the shared loop
in `SearchAlgorithm.search` ran a single frontier to the end. Writing a second
loop would break the rule that every algorithm uses the same search loop.

A bidirectional search must also:

- charge terrain correctly on the backward side, since cost is paid on entering
  a cell (see [0001](0001-grid-foundation.md));
- stop at a point that still guarantees the shortest path, which differs
  between algorithms;
- keep the order of steps from both sides for playback.

## Decision

- Move the body of the shared loop into a package-private inner class
  `SearchAlgorithm.SearchRun`. It holds one search's state and expands one cell
  per `step()`. `search` stays `final` and only steps one run until it is
  finished, so one-way behaviour does not change. The algorithm's two steps
  (`createFrontier`, `shouldUpdate`) are unchanged.
- Add `public final class BidirectionalSearch` in `pathfinder.search`. It wraps
  a `SearchAlgorithm`, creates a forward run (start to goal) and a backward run
  (goal to start), and steps them in turn, starting with the forward run.
- Give `SearchRun` a `backward` flag. A backward run pays the terrain cost of
  the cell it leaves instead of the cell it enters, so its cost for a cell
  equals the forward cost from that cell to the goal.
- Track the meeting cell through a listener on each run that fires whenever a
  cell gets a new or cheaper cost. If both sides have reached the cell, the
  search keeps it when its combined cost is the lowest so far. The path is the
  forward path to the meeting cell followed by the backward path reversed.
- Let each algorithm decide when the search may stop, through a `protected`
  hook `canStopBidirectional(bestCost, forwardPriority, backwardPriority)`:
  - default (BFS, Dijkstra): stop when the two frontier priorities add up to at
    least `bestCost`;
  - A*: stop when the larger of the two priorities reaches `bestCost`. Each
    priority already includes a lower bound on the remaining cost, so adding
    them would count it twice.
- Add `peekPriority()` to `Frontier`. `QueueFrontier` and `StackFrontier` now
  store each cell's pushed cost in a parallel `long[]` so they can report it.
- Let an algorithm opt out with `protected boolean supportsBidirectional()`.
  `DepthFirstSearch` returns `false`, because its two sides would meet at an
  arbitrary cell. `BidirectionalSearch` rejects it with
  `IllegalArgumentException` and `UNSUPPORTED_MESSAGE`, and the API answers
  `400`.
- In the API, `StepRecorder` hands out one observer per side. Both write to the
  same list, so steps stay in the order they happened and carry their `side`.
  This replaces the `400` for `bidirectional: true` decided in 0006.

## Consequences

- There is still one search loop. A new algorithm gets bidirectional search for
  free if its frontier priorities are path costs, or by overriding
  `canStopBidirectional` if they are not.
- Dijkstra and A* return a lowest-cost path from both ends. Stale entries left
  in a heap by lazy deletion can only make `peekPriority()` lower than the real
  minimum, which delays the stop but never makes it early.
- BFS returns a path with the fewest moves only when every cell has the same
  terrain cost, because its meeting cell is chosen by cost. This holds through
  the API until requests carry terrain.
- `expandedCount()` adds up both sides, so a cell expanded by both counts twice.
  A* usually expands more cells from both ends than from one, because it
  already heads for the goal; the frontend says so.
- Memory doubles for a bidirectional search (two sets of per-cell arrays). No
  objects are allocated per step: the listeners are bound once per search.
- `SearchRun` and `newRun` are package-private, so only code in
  `pathfinder.search` can drive a search step by step.

## Verification

- `BidirectionalSearchTest` checks that Dijkstra and A* match the lowest cost
  from an independent reference solver on 100 seeded weighted maps, that BFS
  matches the reference move count on 100 seeded uniform maps, unreachable
  goals, identical endpoints, wall endpoints with the same messages as
  `SearchAlgorithm`, and rejection of DFS. On an open grid it checks that both
  sides of a BFS expand cells and together expand fewer than a one-way BFS.
- `SearchAlgorithmTest` checks that a backward Dijkstra run finds the same cost
  as a forward search on 50 seeded weighted maps.
- `FrontierTest` checks `peekPriority()` for every frontier.
- `StepRecorderTest` checks that two observers record steps in order with their
  side.
- `SearchControllerTest` checks bidirectional A* over HTTP and the `400` for
  bidirectional DFS.
- `clean verify` passes on JDK 26.
