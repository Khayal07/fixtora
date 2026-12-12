interface Props {
  label: string
  value: string
  onChange: (value: string) => void
  small?: boolean
}

/**
 * Score input with minus and plus. It does not stop at zero on purpose:
 * the Java code decides what a valid score is, and its message is shown.
 */
export function ScoreStepper({ label, value, onChange, small = false }: Props) {
  const step = (amount: number) => onChange(String((Number.parseInt(value, 10) || 0) + amount))
  const button =
    'grid size-11 place-items-center rounded-md border border-rail bg-stand-up text-2xl font-semibold leading-none hover:border-haze'

  return (
    <div className="flex items-center justify-center gap-1.5">
      <button type="button" className={button} onClick={() => step(-1)} aria-label={`${label}: one less`}>
        {'−'}
      </button>
      <input
        value={value}
        onChange={(event) => onChange(event.target.value)}
        onFocus={(event) => event.target.select()}
        inputMode="numeric"
        autoComplete="off"
        aria-label={label}
        className={`w-full min-w-0 max-w-24 rounded-md bg-night text-center font-display font-extrabold leading-none ${small ? 'h-12 text-3xl' : 'h-20 text-6xl'}`}
      />
      <button type="button" className={button} onClick={() => step(1)} aria-label={`${label}: one more`}>
        +
      </button>
    </div>
  )
}
