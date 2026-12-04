/** Zero-based cell. Rows grow downward, columns grow right (same as Java Position). */
export type Cell = {
    row: number
    column: number
}

export type AlgorithmId = 'bfs' | 'dfs' | 'astar' | 'dijkstra'

/** Which search produced a step. Always 'forward' unless bidirectional is on. */
export type SearchSide = 'forward' | 'backward'

/**
 * The editable map. Also the shape of a saved map file.
 * `cells` has one string per row, one character per cell: '#' for a wall,
 * or a terrain symbol from data/terrain.ts ('.' is pavement).
 * `heights` has the same shape, one digit per cell from '0' (flat) to '3'.
 */
export type GridMap = {
    width: number
    height: number
    start: Cell
    end: Cell
    cells: string[]
    heights: string[]
}

/** POST /api/search body: the whole map plus the search settings. */
export type SearchRequest = GridMap & {
    algorithm: AlgorithmId
    bidirectional: boolean
}

/** One expansion: the cell taken off the frontier, and cells that entered it for the first time. */
export type SearchStep = {
    expanded: Cell
    discovered: Cell[]
    side: SearchSide
}

export type SearchStats = {
    visited: number //steps.length
    pathLength: number | null //path.length - 1
    pathCost: number | null //sum of move costs (terrain × slope); 10 points are one step on flat pavement
}

export type SearchResponse = {
    found: boolean
    steps: SearchStep []
    path: Cell[]
    stats: SearchStats
}

export type ApiError = {
    message: string
}

export type RandomMapRequest = {
    width: number
    height: number
    seed: number
}