import styles from "./Legend.module.css";
import { terrains } from "../../data/terrain";
import { heightLevels, slopeFactor } from "../../data/height";

const entries = [
  { label: "Start", colour: styles.start },
  { label: "End", colour: styles.end },
  { label: "Wall", colour: styles.wall },
  { label: "Visited", colour: styles.visited },
  { label: "Frontier", colour: styles.frontier },
  { label: "Current", colour: styles.current },
  { label: "Path found", colour: styles.path },
];

const bidirectionalEntries = [
  { label: "Start", colour: styles.start },
  { label: "End", colour: styles.end },
  { label: "Wall", colour: styles.wall },
  { label: "Visited from start", colour: styles.visited },
  { label: "Frontier from start", colour: styles.frontier },
  { label: "Visited from end", colour: styles.visitedBackward },
  { label: "Frontier from end", colour: styles.frontierBackward },
  { label: "Current", colour: styles.current },
  { label: "Path found", colour: styles.path },
];

type LegendProps = {
  bidirectional: boolean
}

export function Legend({ bidirectional }: LegendProps) {
  const shown = bidirectional ? bidirectionalEntries : entries;
  return (
    <div className={styles.rows}>
      <ul className={styles.legend}>
        {shown.map((entry) => (
          <li key={entry.label} className={styles.item}>
            <span
              className={`${styles.key} ${entry.colour}`}
              aria-hidden="true"
            />
            {entry.label}
          </li>
        ))}
      </ul>
      <ul className={styles.legend} aria-label="Terrain effort compared with pavement">
        {terrains.map((terrain) => (
          <li key={terrain.symbol} className={styles.item}>
            <span
              className={`${styles.key} ${styles.terrainKey}`}
              style={{ background: terrain.colour }}
              aria-hidden="true"
            />
            {terrain.name}
            <span className={styles.factor}>×{terrain.factor.toFixed(1)}</span>
          </li>
        ))}
      </ul>
      <ul className={styles.legend} aria-label="Height levels and the effort of one level up or down">
        {heightLevels.filter((height) => height.level > 0).map((height) => (
          <li key={height.level} className={styles.item}>
            <span
              className={`${styles.key} ${styles[`height${height.level}`]}`}
              style={{ background: 'var(--color-cell-empty)' }}
              aria-hidden="true"
            />
            {height.name}
          </li>
        ))}
        <li className={styles.item}>
          Up one level
          <span className={styles.factor}>×{slopeFactor(1).toFixed(2)}</span>
        </li>
        <li className={styles.item}>
          Down one level
          <span className={styles.factor}>×{slopeFactor(-1).toFixed(2)}</span>
        </li>
      </ul>
    </div>
  );
}
