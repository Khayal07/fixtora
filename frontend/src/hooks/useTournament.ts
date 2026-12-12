import { useCallback, useEffect, useRef, useState } from 'react'
import { fetchState, post, RefusedError } from '../api'
import type { Toast, TournamentState } from '../types'

const SLOW_AFTER_MS = 1200
const RETRY_AFTER_MS = 2500
const TOAST_MS = 5000

const wait = (ms: number) => new Promise((resolve) => setTimeout(resolve, ms))

export function useTournament() {
  const [state, setState] = useState<TournamentState | null>(null)
  const [waking, setWaking] = useState(false)
  const [busy, setBusy] = useState(false)
  const [toast, setToast] = useState<Toast | null>(null)
  const [connection, setConnection] = useState(0)
  const nextToastId = useRef(1)

  const showToast = useCallback((message: string) => {
    const id = nextToastId.current++
    setToast({ id, message })
    // Hide it later, but only if no newer message has replaced it.
    setTimeout(() => setToast((current) => (current?.id === id ? null : current)), TOAST_MS)
  }, [])

  // Keeps asking for the state until the server answers. Reading is safe to repeat.
  useEffect(() => {
    let stopped = false
    const slowTimer = setTimeout(() => setWaking(true), SLOW_AFTER_MS)

    async function connect() {
      while (!stopped) {
        try {
          const fresh = await fetchState()
          if (!stopped) {
            clearTimeout(slowTimer)
            setState(fresh)
            setWaking(false)
          }
          return
        } catch {
          if (!stopped) {
            setWaking(true)
            await wait(RETRY_AFTER_MS)
          }
        }
      }
    }

    connect()
    return () => {
      stopped = true
      clearTimeout(slowTimer)
    }
  }, [connection])

  /** Sends one change. Returns true if the server accepted it. Never repeats by itself. */
  const act = useCallback(
    async (path: string, fields?: Record<string, string>) => {
      setBusy(true)
      // An old error says nothing about the new action.
      setToast(null)
      try {
        setState(await post(path, fields))
        return true
      } catch (error) {
        if (error instanceof RefusedError) {
          showToast(error.message)
        } else {
          showToast('The server did not answer. Check the last change and try again.')
          setConnection((count) => count + 1)
        }
        return false
      } finally {
        setBusy(false)
      }
    },
    [showToast],
  )

  return { state, waking, busy, toast, act }
}

export type Act = ReturnType<typeof useTournament>['act']
