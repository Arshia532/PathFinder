/**
 * Height levels and slope factors, mirroring SlopeCost in the backend.
 * One level is 1 m and a cell is 10 m across, so one level up is a 10% slope.
 * A factor multiplies the terrain cost of a move (Minetti et al., 2002).
 */
export const heightLevels = [
    { level: 0, name: 'Flat' },
    { level: 1, name: '1 m' },
    { level: 2, name: '2 m' },
    { level: 3, name: '3 m' },
] as const

export type HeightLevel = (typeof heightLevels)[number]['level']

export const MAX_HEIGHT = 3
export const FLAT = '0'

/** Slope factor for a height change from -3 to +3, indexed by change + 3. */
const SLOPE_FACTORS = [0.883, 0.4347, 0.4508, 1, 1.9597, 3.151, 4.4734]

/** How much a change in height multiplies the cost of a move, e.g. +1 -> 1.96. */
export function slopeFactor(heightChange: number): number {
    return SLOPE_FACTORS[heightChange + MAX_HEIGHT]
}

/** The cost of a move: terrain cost times the slope factor, rounded, at least 1. */
export function moveCost(terrainCost: number, heightChange: number): number {
    return Math.max(1, Math.round(terrainCost * slopeFactor(heightChange)))
}

/** Rows of '0' for a flat map. */
export function flatHeights(width: number, height: number): string[] {
    return Array.from({ length: height }, () => FLAT.repeat(width))
}
