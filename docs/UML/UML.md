# UML class diagram

![PathFinder class diagram](class-diagram.png)

The Java backend's main classes, grouped by package. Only the members needed to
understand the design are shown.

## How to read it

| Symbol | Meaning |
|---|---|
| Solid line, hollow triangle | Inheritance (`extends`) |
| Dashed line, hollow triangle | Implements an interface |
| Solid line, open arrow | Association: keeps a reference in a field |
| Hollow diamond | Aggregation: wraps another object |
| Dashed line, open arrow | Dependency: uses or creates |
| `+` `#` `~` `-` | public, protected, package-private, private |
| *Italic* | Abstract class or method |
| Underlined | Static method |

## Packages

- **`api`**: the HTTP layer and the only package that uses Spring. Controllers
  pass requests to services; `MapRules` checks every map and builds the `Grid`;
  `StepRecorder` records each search step for playback.
- **`search`**: one shared search loop in `SearchAlgorithm`, four algorithms
  built on it, and `BidirectionalSearch`.
- **`generation`**: seeded random maps and mazes.
- **`grid`**: the immutable map model. `Grid` stores walls, terrain costs and
  heights; `SlopeCost` turns a height change into the cost of a move.

## Design patterns

| Pattern | Where |
|---|---|
| Template Method | `SearchAlgorithm.search` is `final` and runs the same loop for every algorithm; each subclass fills in `createFrontier` and `shouldUpdate`. |
| Factory Method | `createFrontier` picks the frontier: `QueueFrontier` for BFS, `StackFrontier` for DFS, and `PriorityFrontier` for Dijkstra and A*. |
| Observer | `SearchRun` reports each step to a `SearchObserver`; `StepRecorder` creates one observer per search side to record playback. |
| Composition | `BidirectionalSearch` wraps any algorithm except DFS and steps two `SearchRun`s, one from each end. |

Why each choice was made, and its alternatives, is in the
[design rationale](../design-rationale.md).

## Not shown

The JSON records (`SearchRequest`, `SearchResponse`, `GridMap` and so on),
`ApiErrorHandler`, the exception class, `PathFinderApplication`, and private
helpers.
