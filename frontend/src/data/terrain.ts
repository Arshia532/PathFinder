/**
 * Ground types and their costs, mirroring TerrainType in the backend.
 * Costs are 10 × the Pandolf terrain factor, so 10 cost points are one step on pavement.
 */
export const terrains = [
    { symbol: '.', name: 'Pavement', factor: 1.0, cost: 10, colour: 'var(--color-cell-empty)' },
    { symbol: 'd', name: 'Dirt', factor: 1.1, cost: 11, colour: 'var(--color-terrain-dirt)' },
    { symbol: 'b', name: 'Bushes', factor: 1.2, cost: 12, colour: 'var(--color-terrain-bushes)' },
    { symbol: 't', name: 'Thick bushes', factor: 1.5, cost: 15, colour: 'var(--color-terrain-thick-bushes)' },
    { symbol: 'm', name: 'Mud', factor: 1.8, cost: 18, colour: 'var(--color-terrain-mud)' },
    { symbol: 's', name: 'Sand', factor: 2.1, cost: 21, colour: 'var(--color-terrain-sand)' },
] as const

export type TerrainSymbol = (typeof terrains)[number]['symbol']

export const WALL = '#'
export const PAVEMENT: TerrainSymbol = '.'

/** Cost points in one step on pavement. */
export const PAVEMENT_COST = 10

export function terrainCost(symbol: string): number {
    return terrains.find((terrain) => terrain.symbol === symbol)?.cost ?? PAVEMENT_COST
}

/** Formats a path cost as pavement steps, e.g. 341 -> "34.1". */
export function formatEffort(cost: number): string {
    return (cost / PAVEMENT_COST).toFixed(1)
}
