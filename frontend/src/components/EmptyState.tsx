import type { ReactNode } from 'react'

interface Props {
  title: string
  text: string
  children?: ReactNode
}

export function EmptyState({ title, text, children }: Props) {
  return (
    <section className="mx-auto flex max-w-xl flex-col items-center py-16 text-center sm:py-24">
      <h1 className="text-5xl font-black sm:text-7xl">{title}</h1>
      <p className="mt-5 max-w-md text-lg text-haze">{text}</p>
      <div className="mt-8 flex flex-wrap justify-center gap-3">{children}</div>
    </section>
  )
}
