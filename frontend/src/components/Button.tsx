import type { ButtonHTMLAttributes } from 'react'

const STYLES = {
  primary: 'bg-flood text-night hover:bg-[#ffd566]',
  quiet: 'border border-rail bg-stand text-chalk hover:border-haze',
  danger: 'bg-loss text-white hover:bg-[#e04a6c]',
}

interface Props extends ButtonHTMLAttributes<HTMLButtonElement> {
  look?: keyof typeof STYLES
}

export function Button({ look = 'quiet', className = '', type = 'button', ...rest }: Props) {
  return (
    <button
      type={type}
      className={`inline-flex min-h-11 items-center justify-center rounded-md px-4 font-semibold transition-colors disabled:opacity-50 ${STYLES[look]} ${className}`}
      {...rest}
    />
  )
}
