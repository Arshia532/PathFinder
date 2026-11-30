import { Icon, type IconBaseProps } from './Icon'

export function MazeIcon(props: IconBaseProps) {
  return (
    <Icon {...props}>
      <rect x="3" y="3" width="18" height="18" rx="2" />
      <path d="M8 3v8h8" />
      <path d="M3 16h8" />
      <path d="M16 21v-5" />
    </Icon>
  )
}
