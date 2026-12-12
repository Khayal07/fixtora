import { useId } from 'react'
import { crestStyle, initials } from '../lib/crest'

const SHIELD = 'M4 4h40v22c0 12-9 19-20 24C13 45 4 38 4 26z'

interface Props {
  name: string
  className?: string
}

/** A generated team badge. The colour and the pattern come from the team name. No name, no colours yet. */
export function Crest({ name, className = 'size-9' }: Props) {
  const clipId = useId()
  if (name.trim() === '') {
    return (
      <svg viewBox="0 0 48 54" className={`shrink-0 ${className}`} aria-hidden="true">
        <path d={SHIELD} fill="none" stroke="var(--color-haze)" strokeWidth="1.5" strokeDasharray="4 4" />
      </svg>
    )
  }

  const { pattern, main, second, edge } = crestStyle(name)

  return (
    <svg viewBox="0 0 48 54" className={`shrink-0 ${className}`} aria-hidden="true">
      <clipPath id={clipId}>
        <path d={SHIELD} />
      </clipPath>
      <g clipPath={`url(#${clipId})`}>
        <rect width="48" height="54" fill={main} />
        {pattern === 'halves' && <rect x="24" width="24" height="54" fill={second} />}
        {pattern === 'sash' && <path d="M0 40 40 0h20L0 60z" fill={second} />}
        {pattern === 'hoops' && <path d="M0 4h48v10H0zM0 34h48v10H0z" fill={second} />}
      </g>
      <path d={SHIELD} fill="none" stroke={edge} strokeWidth="2.5" />
      <text
        x="24"
        y="32"
        textAnchor="middle"
        fill="#fff"
        fontFamily="var(--font-display)"
        fontWeight="800"
        fontSize="21"
      >
        {initials(name)}
      </text>
    </svg>
  )
}
