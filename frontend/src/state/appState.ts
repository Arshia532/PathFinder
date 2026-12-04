import type { AlgorithmId, Cell, GridMap } from "../api/types";
import { GRID_MAX_SIZE, GRID_MIN_SIZE } from "../data/gridPresets";
import { PAVEMENT, WALL, type TerrainSymbol } from "../data/terrain";
import { FLAT, flatHeights, type HeightLevel } from "../data/height";

/** A tool that paints a height level, such as 'height2'. */
export type HeightTool = `height${HeightLevel}`

/**
 * Map tools, a terrain symbol to paint that ground, or a height tool to raise or
 * lower cells. Erase turns a cell back into pavement but keeps its height.
 */
export type Tool = 'start' | 'end' | 'wall' | 'erase' | TerrainSymbol | HeightTool

export type AppState = {
    map: GridMap
    tool: Tool
    algorithm: AlgorithmId
    bidirectional: boolean
    painting: boolean
    fileError: string | null
    seed: string
}

export type AppAction = 
| {type: 'setTool'; tool: Tool}
| {type: 'setAlgorithm'; algorithm: AlgorithmId}
| {type: 'setBidirectional'; bidirectional: boolean}
| {type: 'paintStart'; cell: Cell}
| {type: 'paintMove'; cell: Cell}
| {type: 'paintEnd'}
| {type: 'resetMap'}
| {type: 'resizeMap'; width: number; height: number}
| {type: 'loadMap'; map: GridMap}
| {type: 'fileFailed'; message: string}
| {type: 'setSeed'; seed: string}


// Default start and end. MapService.random in the backend uses the same spots; change both together.
export function createMap(width: number, height: number): GridMap {
    return {
        width,
        height,
        start: {row: height - 6, column: 3},
        end: {row: 5, column: width - 4},
        cells: Array.from({ length: height }, () => PAVEMENT.repeat(width)),
        heights: flatHeights(width, height),
    }
}

/** Gives a map without heights, such as one saved before height was added, flat heights. */
export function withHeights(map: GridMap): GridMap {
    return map.heights?.length ? map : {...map, heights: flatHeights(map.width, map.height)}
}


export const initialState: AppState = {
    map: createMap(30, 21),
    tool: 'wall',
    algorithm: 'bfs',
    bidirectional: false,
    painting: false,
    fileError: null,
    seed: '',
}

export function appReducer(state: AppState, action: AppAction): AppState {
    switch (action.type) {
        case 'setTool': 
            return {...state, tool: action.tool}
        case 'setAlgorithm': 
            return {...state, algorithm: action.algorithm}
        case 'setBidirectional': 
            return {...state, bidirectional: action.bidirectional}
        case 'paintStart':
            return {...state, painting: true, fileError: null, map: paintCell(state.map, state.tool, action.cell)}
        case 'paintMove': {
            if (!state.painting) return state
            const movingEndpoint = state.tool === 'start' || state.tool === 'end'
            if (movingEndpoint && isWall(state.map, action.cell)) return state
            const map = paintCell(state.map, state.tool, action.cell)
            return map === state.map ? state : {...state, map}
        }
        case 'paintEnd':
            return state.painting ? {...state, painting: false} : state
        case 'resetMap':
            return {...state, fileError: null, map: createMap(state.map.width, state.map.height)}
        case 'resizeMap': {
            const width = clampSize(action.width)
            const height = clampSize(action.height)
            if (width === state.map.width && height === state.map.height) return state
            return {...state, fileError: null, map: resizeMap(state.map, width, height)}
        }
        case 'loadMap':
            return {...state, map: withHeights(action.map), fileError: null}
        case 'fileFailed':
            return {...state, fileError: action.message}
        case 'setSeed':
            return {...state, seed: action.seed}

    }   
}

function symbolAt(map: GridMap, cell: Cell) {
    return map.cells[cell.row][cell.column]
}

function isWall(map: GridMap, cell: Cell) {
    return symbolAt(map, cell) === WALL
}

function sameCell(a: Cell, b: Cell) {
    return a.row === b.row && a.column === b.column
}

/** Returns the rows with one character changed, or the same rows if it already had that character. */
function setChar(rows: string[], cell: Cell, char: string): string[] {
    const row = rows[cell.row]
    if (row[cell.column] === char) return rows
    const changed = [...rows]
    changed[cell.row] = row.slice(0, cell.column) + char + row.slice(cell.column + 1)
    return changed
}

/** Returns the map with one cell changed, or the same map if it already had that symbol. */
function setSymbol(map: GridMap, cell: Cell, symbol: string): GridMap {
    const cells = setChar(map.cells, cell, symbol)
    return cells === map.cells ? map : {...map, cells}
}

/** Returns the map with one cell's height changed, or the same map if it already had that height. */
function setHeight(map: GridMap, cell: Cell, level: string): GridMap {
    const heights = setChar(map.heights, cell, level)
    return heights === map.heights ? map : {...map, heights}
}

function isHeightTool(tool: Tool): tool is HeightTool {
    return tool.startsWith('height')
}

function paintCell(map: GridMap, tool: Tool, cell: Cell): GridMap {
    const isStart = sameCell(cell, map.start)
    const isEnd = sameCell(cell, map.end)

    switch (tool) {
        case 'start':
            if (isStart || isEnd) return map
            return {...openCell(map, cell), start: cell}
        case 'end':
            if (isEnd || isStart) return map
            return {...openCell(map, cell), end: cell}
        case 'wall':
            if (isStart || isEnd) return map
            return setSymbol(map, cell, WALL)
        case 'erase':
            return setSymbol(map, cell, PAVEMENT)
        default:
            // 'height2' paints height '2'; anything else is a terrain symbol
            if (isHeightTool(tool)) return setHeight(map, cell, tool.slice('height'.length))
            return setSymbol(map, cell, tool)
    }
}

/** Turns a wall into pavement, so an endpoint can stand there. Ground is kept. */
function openCell(map: GridMap, cell: Cell): GridMap {
    return isWall(map, cell) ? setSymbol(map, cell, PAVEMENT) : map
}

function clampSize(size: number) {
    return Math.max(GRID_MIN_SIZE, Math.min(GRID_MAX_SIZE, Math.round(size)))
}

/** Keeps the cells that still fit; new cells are flat pavement. Endpoints outside the new size move to the nearest edge cell. */
function resizeMap(map: GridMap, width: number, height: number): GridMap {
    const clamp = (cell: Cell): Cell => ({
        row: Math.min(cell.row, height - 1),
        column: Math.min(cell.column, width - 1),
    })
    const start = clamp(map.start)
    const end = clamp(map.end)
    if (sameCell(start, end)) return createMap(width, height)

    const fit = (rows: string[], fill: string) => Array.from({ length: height }, (_, row) =>
        (rows[row] ?? '').slice(0, width).padEnd(width, fill),
    )
    const cells = fit(map.cells, PAVEMENT)
    const heights = fit(map.heights, FLAT)
    return openCell(openCell({width, height, start, end, cells, heights}, start), end)
}