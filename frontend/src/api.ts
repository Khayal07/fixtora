import type { TournamentState } from './types'

const TIMEOUT_MS = 30_000

/** The server answered and refused: the message comes from a Java exception. */
export class RefusedError extends Error {}

async function request(path: string, init?: RequestInit): Promise<TournamentState> {
  const response = await fetch(path, { ...init, signal: AbortSignal.timeout(TIMEOUT_MS) })
  // While a sleeping host wakes up it can answer with an HTML page. Then json() throws
  // and the caller treats it like a missing connection.
  const body = await response.json()
  if (typeof body.error === 'string') {
    throw new RefusedError(body.error)
  }
  if (!response.ok) {
    throw new Error(`Unexpected status ${response.status}`)
  }
  return body
}

export function fetchState() {
  return request('/api/state')
}

export function post(path: string, fields: Record<string, string> = {}) {
  return request(path, { method: 'POST', body: new URLSearchParams(fields) })
}
