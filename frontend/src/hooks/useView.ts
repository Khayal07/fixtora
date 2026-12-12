import { useEffect, useState } from 'react'

export const VIEWS = [
  { id: 'teams', label: 'Teams' },
  { id: 'league', label: 'League' },
  { id: 'head-to-head', label: 'Head to head' },
  { id: 'knockout', label: 'Knockout' },
] as const

export type ViewId = (typeof VIEWS)[number]['id']

function readHash(): ViewId {
  const id = window.location.hash.slice(1)
  return VIEWS.find((view) => view.id === id)?.id ?? 'teams'
}

export function openView(id: ViewId) {
  window.location.hash = id
}

/** The view is in the address, so reload and the back button work. */
export function useView() {
  const [view, setView] = useState(readHash)

  useEffect(() => {
    const update = () => {
      setView(readHash())
      window.scrollTo(0, 0)
    }
    window.addEventListener('hashchange', update)
    return () => window.removeEventListener('hashchange', update)
  }, [])

  return view
}
