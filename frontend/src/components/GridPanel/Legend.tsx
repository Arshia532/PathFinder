import styles from "./Legend.module.css";
import { terrains } from "../../data/terrain";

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
    </div>
  );
}
