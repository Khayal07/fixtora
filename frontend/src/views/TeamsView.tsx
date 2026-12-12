import { AnimatePresence, motion } from 'motion/react'
import { type FormEvent, useState } from 'react'
import { Button } from '../components/Button'
import { Crest } from '../components/Crest'
import type { Act } from '../hooks/useTournament'
import { openView } from '../hooks/useView'
import { leagueMatches, plural } from '../lib/format'
import type { TournamentState } from '../types'

interface Props {
  state: TournamentState
  busy: boolean
  act: Act
  onLoadDemo: () => void
}

export function TeamsView({ state, busy, act, onLoadDemo }: Props) {
  const [name, setName] = useState('')
  const isEmpty = state.teams.length === 0
  const hasFixtures = state.rounds.length > 0

  const addTeam = async (event: FormEvent) => {
    event.preventDefault()
    if (await act('/api/teams/add', { name })) {
      setName('')
    }
  }

  const generate = async () => {
    if (await act('/api/fixtures')) {
      openView('league')
    }
  }

  return (
    <div className={isEmpty ? 'mx-auto max-w-2xl py-6 sm:py-12' : ''}>
      <div className={isEmpty ? 'text-center' : 'flex flex-wrap items-end justify-between gap-4'}>
        <div>
          {isEmpty && <Crest name={name} className="mx-auto mb-6 size-28 sm:size-36" />}
          <h1 className={`font-black ${isEmpty ? 'text-6xl sm:text-8xl' : 'text-5xl sm:text-6xl'}`}>
            {isEmpty ? 'Who is playing?' : plural(state.teams.length, 'team')}
          </h1>
          <p className={`mt-3 text-haze ${isEmpty ? 'text-lg' : ''}`}>{describe(state)}</p>
        </div>
        {!isEmpty && (
          <div className="flex flex-wrap gap-3">
            <Button onClick={onLoadDemo}>Load demo teams</Button>
            {hasFixtures ? (
              <Button look="primary" onClick={() => openView('league')}>
                Open the league
              </Button>
            ) : (
              <Button look="primary" disabled={busy} onClick={generate}>
                Generate fixtures
              </Button>
            )}
          </div>
        )}
      </div>

      {!state.hasResults && (
        <form onSubmit={addTeam} className="mt-8 flex gap-3">
          {!isEmpty && <Crest name={name} className="size-12" />}
          <input
            value={name}
            onChange={(event) => setName(event.target.value)}
            maxLength={30}
            placeholder="Team name"
            aria-label="Team name"
            autoComplete="off"
            className="h-12 min-w-0 flex-1 rounded-md border border-rail bg-stand px-4 text-lg placeholder:text-haze/70"
          />
          <Button type="submit" look={isEmpty ? 'primary' : 'quiet'} disabled={busy} className="h-12">
            Add team
          </Button>
        </form>
      )}

      {isEmpty && (
        <p className="mt-6 text-center text-haze">
          Only want to look around?{' '}
          <button
            type="button"
            onClick={onLoadDemo}
            className="font-semibold text-chalk underline decoration-flood decoration-2 underline-offset-4"
          >
            Load 4 demo teams
          </button>
        </p>
      )}

      <ul className="mt-8 grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
        <AnimatePresence>
          {state.teams.map((team) => (
            <motion.li
              key={team}
              layout
              initial={{ opacity: 0, scale: 0.94 }}
              animate={{ opacity: 1, scale: 1 }}
              exit={{ opacity: 0, scale: 0.94 }}
              className="flex items-center gap-4 rounded-lg border border-rail bg-stand p-4"
            >
              <Crest name={team} className="size-14" />
              <span className="min-w-0 flex-1 text-lg leading-tight font-semibold wrap-anywhere">{team}</span>
              {!state.hasResults && (
                <button
                  type="button"
                  disabled={busy}
                  onClick={() => act('/api/teams/remove', { name: team })}
                  aria-label={`Remove ${team}`}
                  className="rounded-md px-2 py-2 text-sm font-semibold text-haze hover:text-chalk"
                >
                  Remove
                </button>
              )}
            </motion.li>
          ))}
        </AnimatePresence>
      </ul>
    </div>
  )
}

function describe(state: TournamentState) {
  if (state.teams.length === 0) {
    return 'Add your teams. Every team then plays every other team once.'
  }
  if (state.hasResults) {
    return 'Teams are fixed after the first result. Reset the tournament to change them.'
  }
  if (state.rounds.length > 0) {
    const matches = plural(leagueMatches(state).length, 'match', 'matches')
    return `${matches} in ${plural(state.rounds.length, 'round')}. Changing the teams removes the fixtures.`
  }
  if (state.teams.length < 4) {
    return 'Two teams are enough for a league. The knockout needs four.'
  }
  return 'Add more teams, or generate the fixtures.'
}
