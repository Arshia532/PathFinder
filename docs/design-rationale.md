# Design rationale

Why the Java backend is designed this way. Each decision is recorded in full in
the [Architecture Decision Records](Architecture%20Decision%20Record/), and the
classes are drawn in the [UML class diagram](UML/UML.md).

## Structure

| Package | Role |
|---|---|
| `grid` | `Grid` and `Position`: the immutable map model; `TerrainType`: the kinds of ground and their costs; `SlopeCost`: how a height change scales the cost of a move |
| `generation` | Seeded random maps and mazes |
| `search` | The shared search loop, the four algorithms, and bidirectional search |
| `api` | Spring Boot controllers and services; the only package that uses Spring |

The server keeps nothing between requests. The React frontend only shows and
replays what the backend returns. Terrain costs come from the Pandolf
walking-effort equation (ADR 0010) and slope costs from Minetti's (ADR 0011).
A gentle downhill move can cost less than its terrain, so A* multiplies its
distance estimate by the cheapest move in the grid to stay admissible.

## Patterns

| Pattern | Why we need it | Classes | Alternative and trade-off |
|---|---|---|---|
| Template Method | Every algorithm must follow the same loop and rules. | `SearchAlgorithm` (its `search` method is `final`) and four subclasses that override `createFrontier` and `shouldUpdate` | Passing the frontier and update rule in as objects (Strategy) would be more flexible, but each algorithm is a fixed pair, so subclasses are simpler. The cost is that an algorithm cannot extend another class. |
| Factory Method and an interface | Only the order in which cells are expanded differs between algorithms. | `createFrontier` returns a `Frontier`: `QueueFrontier` (BFS), `StackFrontier` (DFS), or `PriorityFrontier` (Dijkstra, A*) | Java's `ArrayDeque` and `PriorityQueue`. Ours store primitives, so nothing is boxed, and they break ties in a fixed order. The cost is more code to test (`FrontierTest`). |
| Observer | Playback needs every step; other callers do not. | `SearchObserver` (with a do-nothing `NONE`), `StepRecorder` | Returning the full trace in every result. Observer leaves the loop unchanged and costs nothing when no one listens; in return, observers depend on a documented event order. |
| Composition | Bidirectional search for every algorithm without writing a second loop. | `BidirectionalSearch` wraps a `SearchAlgorithm` and runs two `SearchRun`s in turns | A bidirectional subclass for each algorithm. One wrapper serves them all, but it depends on the package-private `SearchRun`. |

## SOLID and GRASP

- **Single responsibility:** `Grid` stores the map as numbers, `TerrainType`
  knows the kinds of ground and their costs, `SlopeCost` turns a height change
  into a cost factor, `SearchRun` holds one
  search's state, `StepRecorder` records playback, `MapRules` checks maps, and
  controllers only handle HTTP.
- **Open/closed:** a new algorithm is one subclass with two methods.
- **Liskov substitution:** the same contract tests run against all four
  algorithms. DFS opts out of bidirectional search through
  `supportsBidirectional()` instead of throwing an exception.
- **Dependency inversion:** the search loop depends on the `Frontier`
  interface, and the core packages do not depend on Spring.
- **GRASP:**
  - Information Expert: `Grid` finds neighbors.
  - Creator: each algorithm creates its own frontier.
  - Controller: `SearchController` and `MapController`.
  - Pure Fabrication: `StepRecorder` and `MapRules`.

## Data structures

| Structure | Where | Why |
|---|---|---|
| Flat `boolean[]` and `int[]` | `Grid` | O(1) lookup by cell index, with no object per cell |
| `int[]`, `long[]`, and `boolean[]` for each search | `SearchRun` | O(1) access with no boxing; `long` costs cannot overflow |
| Circular queue, stack, and binary min-heap on primitive arrays | Frontiers | O(1), O(1), and O(log n) per operation |
| `List<String>`, one string per row and one character per cell | `GridMap.cells` and `GridMap.heights` | Keeps map files small and readable; `MapRules.toGrid` turns it into `Grid`'s arrays |
| `enum` with a symbol and cost for each constant | `TerrainType` | A fixed set of terrains; `fromSymbol` finds the terrain for a character |

## Memory and resources

- `Grid` copies its input arrays, and records use `List.copyOf`, so no caller
  can change them later.
- Each search allocates its own state, which becomes garbage once the search
  returns. The loop allocates nothing per step.
- A request can have at most 2,500 cells.
- The backend opens no files or streams of its own: save and load convert JSON
  text, and the browser handles the file. So there is nothing to close with
  try-with-resources.

## Errors and concurrency

- The core packages throw standard exceptions, documented in Javadoc. An
  unreachable end is a normal result, not an exception.
- `MapRules` throws `InvalidRequestException`, which becomes `400` with a
  readable message. `ApiErrorHandler` turns any other error into a logged `500`
  with a generic message.
- Services and algorithms keep no per-request state in fields, so requests
  served at the same time cannot interfere with each other.
