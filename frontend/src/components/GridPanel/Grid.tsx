import type { Cell, GridMap } from '../../api/types'
import styles from './Grid.module.css'
import { cellKey, type CellMark } from '../../state/searchView'
import type { CSSProperties, ReactNode } from 'react'
import { WALL } from '../../data/terrain'

type GridProps = {
    map: GridMap
    onPaintStart: (cell: Cell) => void
    onPaintMove: (cell: Cell) => void
    marks: Map<string, CellMark> | null
    stale: boolean
    pathOrder: Map<string, number> | null
    animatePath: boolean
}

const keyOf = (row: number, column: number) => cellKey({ row, column })

const groundClass: Record<string, string> = {
    d: styles.dirt,
    b: styles.bushes,
    t: styles.thickBushes,
    m: styles.mud,
    s: styles.sand,
}

const heightClass: Record<string, string> = {
    '1': styles.height1,
    '2': styles.height2,
    '3': styles.height3,
}

export function Grid({ map, marks, stale, onPaintStart, onPaintMove, pathOrder, animatePath }: GridProps) {
    function kindClass(row: number, column: number) {
        // Height shows as a ring inside the cell, so it stays visible under every colour
        const height = heightClass[map.heights[row][column]] ?? ''
        if (row === map.start.row && column === map.start.column) return `${styles.start} ${height}`
        if (row === map.end.row && column === map.end.column) return `${styles.end} ${height}`
        const symbol = map.cells[row][column]
        if (symbol === WALL) return styles.wall
        const mark = marks?.get(keyOf(row, column))
        // Search marks are tinted over the ground, so terrain stays visible during playback
        return `${groundClass[symbol] ?? ''} ${mark ? styles[mark] : ''} ${height}`
    }

    function pathStyle(row: number, column: number): CSSProperties | undefined {
        const i = animatePath ? pathOrder?.get(keyOf(row, column)) : undefined
        return i === undefined ? undefined : ({ '--i': i } as CSSProperties)
    }

    const cells: ReactNode[] = []
    for (let row = 0; row < map.height; row++) {
        for (let column = 0; column < map.width; column++) {
            cells.push(
                <div
                    key={keyOf(row, column)}
                    className={`${styles.cell} ${kindClass(row, column)}`} style={pathStyle(row, column)}
                    onPointerDown={(e) => {
                        if (e.button !== 0) return
                        if (e.currentTarget.hasPointerCapture(e.pointerId)) {
                            e.currentTarget.releasePointerCapture(e.pointerId)
                        }
                        onPaintStart({ row, column })
                    }}
                    onPointerEnter={(e) => {
                        if (e.buttons !== 1) return 
                        onPaintMove({ row, column })
                    }}
                />
            )
        }
    }

    const pathCells = pathOrder?.size ?? 0
    const stepMs = Math.min(40, 800 / Math.max(1, pathCells))
    const gridStyle = animatePath
        ? ({ '--path-step': `${stepMs}ms`, '--path-total': `${pathCells * stepMs}ms` } as CSSProperties)
        : undefined

    return (
        <div
            className={`${styles.grid} ${stale ? styles.stale : ''} ${animatePath ? styles.animatePath : ''}`}
            style={gridStyle}
        >
            {cells}
        </div>
    )
}