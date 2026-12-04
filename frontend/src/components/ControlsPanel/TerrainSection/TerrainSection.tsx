import { Field } from "../../ui/Field";
import { SegmentedControl, type SegmentOption } from "../../ui/SegmentedControl";
import { terrains, type TerrainSymbol } from '../../../data/terrain';
import { heightLevels } from '../../../data/height';
import type { HeightTool, Tool } from '../../../state/appState';

import styles from './TerrainSection.module.css'

const terrainOptions: SegmentOption<TerrainSymbol>[] = terrains.map((terrain) => ({
    value: terrain.symbol,
    label: terrain.name,
    keyColor: terrain.colour,
    keyOutline: terrain.symbol === '.',
}))

const heightOptions: SegmentOption<HeightTool>[] = heightLevels.map((height) => ({
    value: `height${height.level}`,
    label: height.name,
}))

type TerrainSectionProps = {
    hidden?: boolean
    tool: Tool
    onToolChange: (tool: Tool) => void
}

export function TerrainSection({ hidden, tool, onToolChange }: TerrainSectionProps) {
    const selected = terrainOptions.find((option) => option.value === tool)?.value
    const selectedHeight = heightOptions.find((option) => option.value === tool)?.value

    return (
        <section
            id="panel-terrain"
            className={styles.section}
            role="tabpanel"
            aria-labelledby="tab-terrain"
            hidden={hidden}
        >
            <p className={styles.lead}>Paint cells with different ground.</p>

            <Field label="Type" labelId="terrain-type-label">
                <SegmentedControl
                    options={terrainOptions}
                    selected={selected}
                    onSelect={onToolChange}
                    labelId="terrain-type-label"
                    layout="grid"
                />
            </Field>

            <p className={styles.note}>
                Entering a cell costs its terrain factor (Pandolf): sand takes 2.1 times the
                effort of pavement. BFS and DFS ignore terrain.
            </p>

            <Field label="Height" labelId="terrain-height-label">
                <SegmentedControl
                    options={heightOptions}
                    selected={selectedHeight}
                    onSelect={onToolChange}
                    labelId="terrain-height-label"
                />
            </Field>

            <p className={styles.note}>
                Raise cells to make hills; a thicker ring is higher. One level is a 10% slope.
                Walking up costs more and gently down costs less (Minetti): on pavement, one
                level up is 2 steps of effort and one level down is half a step.
            </p>
        </section>
    )
}
