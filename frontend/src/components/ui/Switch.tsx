import styles from './Switch.module.css'

type SwitchProps = {
    id: string
    label: string
    checked?: boolean
    disabled?: boolean
    onChange: (checked: boolean) => void
}

export function Switch({id, label, checked, disabled, onChange}: SwitchProps) {
    return (
        <label htmlFor={id} className={styles.row}>
            {label}
            <input 
                id={id}
                className={styles.switch}
                type='checkbox'
                role='switch'
                checked={checked}
                disabled={disabled}
                onChange={(e) => onChange(e.target.checked)}
            />
        </label>
    )
}