import type { Cell, SearchRequest, SearchResponse } from '../api/types'
import type { SearchState } from '../hooks/useSearch'
import { formatEffort } from '../data/terrain'

export type CellMark =
    | 'visited' | 'frontier' | 'visitedBackward' | 'frontierBackward' | 'current' | 'path'

export type StepInfo = {
    verb: string
    cell: Cell
    index: number // steps shown so far
    total: number
}

export type Frame = {
    marks: Map<string, CellMark> // key: cellKey(cell)
    visited: number
    frontier: number
    pathLength: number | null // only on the finished frame, and only if found
    pathCost: number | null // same rule as pathLength
    step: StepInfo
    pathOrder: Map<string, number>
}

export type ResultMessage = {
    tone: 'info' | 'success' | 'error'
    text: string
}

export const cellKey = (cell: Cell) => `${cell.row},${cell.column}`

/** Replays the first `stepCount` steps. When every step is shown, the path is drawn too. */
export function buildFrame(request: SearchRequest, response: SearchResponse, stepCount: number): Frame {
    const shown = response.steps.slice(0, stepCount)
    const finished = shown.length === response.steps.length
    const marks = new Map<string, CellMark>()
    const pathOrder = new Map<string, number>()

    marks.set(cellKey(request.start), 'frontier')
    if (request.bidirectional) marks.set(cellKey(request.end), 'frontierBackward')

    for (const step of shown) {
        const backward = step.side === 'backward'
        marks.set(cellKey(step.expanded), backward ? 'visitedBackward' : 'visited')
        for (const cell of step.discovered) {
            // In a bidirectional search one side can discover a cell the other side has
            // already reached. Keep that mark, so a visited cell is not shown as frontier.
            const key = cellKey(cell)
            if (!marks.has(key)) marks.set(key, backward ? 'frontierBackward' : 'frontier')
        }
    }

    let frontier = 0
    for (const mark of marks.values()) {
        if (mark === 'frontier' || mark === 'frontierBackward') frontier++
    }

    const last = shown.at(-1)
    if (finished) {
        response.path.forEach((cell, i) => {
            marks.set(cellKey(cell), 'path')
            pathOrder.set(cellKey(cell), i)
        })
    } else if (last) {
        marks.set(cellKey(last.expanded), 'current')
    }

    return {
        marks,
        visited: shown.length,
        frontier,
        pathLength: finished && response.found ? response.stats.pathLength : null,
        pathCost: finished && response.found ? response.stats.pathCost : null,
        step: last
            ? { verb: 'Expanded', cell: last.expanded, index: shown.length, total: response.steps.length }
            : { verb: 'Start at', cell: request.start, index: 0, total: response.steps.length },
        pathOrder
    }
}

export function resultMessage(search: SearchState): ResultMessage {
    if (search.pending && search.resultRequest === null) {
        return { tone: 'info', text: 'Waking up the server… the first search can take up to 20 seconds.' }
    }
    if (search.pending) return { tone: 'info', text: 'Searching…' }
    if (search.error) return { tone: 'error', text: search.error }
    if (!search.result) return { tone: 'info', text: 'Searching…' }
    if (!search.result.found) return { tone: 'error', text: 'No path: the end cannot be reached' }
    const { pathLength: moves, pathCost } = search.result.stats
    const effort = pathCost === null ? '' : `, effort of ${formatEffort(pathCost)} pavement steps`
    return { tone: 'success', text: `Path found: ${moves} ${moves === 1 ? 'move' : 'moves'}${effort}` }
}