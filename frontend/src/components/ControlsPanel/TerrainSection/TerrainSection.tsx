import { LockIcon } from '../../icons/LockIcon'
import { Tag } from '../../ui/Tag'

import { Field } from "../../ui/Field";
import { SegmentedControl, type SegmentOption } from "../../ui/SegmentedControl";
import { terrains, type TerrainSymbol } from '../../../data/terrain';
import type { Tool } from '../../../state/appState';

import styles from './TerrainSection.module.css'

const terrainOptions: SegmentOption<TerrainSymbol>[] = terrains.map((terrain) => ({
    value: terrain.symbol,
    label: terrain.name,
    keyColor: terrain.colour,
    keyOutline: terrain.symbol === '.',
}))

type TerrainSectionProps = {
    hidden?: boolean
    tool: Tool
    onToolChange: (tool: Tool) => void
}

export function TerrainSection({ hidden, tool, onToolChange }: TerrainSectionProps) {
    const selected = terrainOptions.find((option) => option.value === tool)?.value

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

            <fieldset className={styles.locked} disabled>
                <legend className="visually-hidden">Height, not available yet</legend>
                <Field
                    label="Height"
                    htmlFor="terrain-height"
                    trailing={
                        <Tag>
                            <LockIcon size={12} strokeWidth={2.2} />
                            Coming soon
                        </Tag>
                    }
                >
                    <input
                        id="terrain-height"
                        className={styles.slider}
                        type="range"
                        min={0}
                        max={5}
                        defaultValue={0}
                    />
                    <div className={styles.scale}>
                        <span>Flat</span>
                        <span>Steep</span>
                    </div>
                </Field>
            </fieldset>
        </section>
    )
}
