import { Button } from '../components/Button'
import { Crest } from '../components/Crest'
import { EmptyState } from '../components/EmptyState'
import { MatchCard } from '../components/MatchCard'
import { StandingsTable } from '../components/StandingsTable'
import type { Act } from '../hooks/useTournament'
import { openView } from '../hooks/useView'
import { leagueMatches, plural } from '../lib/format'
import type { Match, TournamentState } from '../types'

interface Props {
  state: TournamentState
  act: Act
  onOpenMatch: (match: Match) => void
}

export function LeagueView({ state, act, onOpenMatch }: Props) {
  if (state.rounds.length === 0) {
    return <NoFixtures teamCount={state.teams.length} act={act} />
  }

  const matches = leagueMatches(state)
  const played = matches.filter((match) => match.played).length

  return (
    <div className="grid grid-cols-1 gap-10 lg:grid-cols-[minmax(0,7fr)_minmax(0,5fr)] lg:gap-8">
      <section aria-labelledby="table-title" className="lg:sticky lg:top-6 lg:self-start">
        <div className="mb-3 flex items-baseline justify-between gap-4">
          <h1 id="table-title" className="text-5xl font-black">
            Table
          </h1>
          <p className="text-haze">
            {played} of {matches.length} played
          </p>
        </div>
        <StandingsTable standings={state.standings} ruleName={state.rule.name} />
        {state.teams.length > 4 && (
          <p className="mt-3 flex items-center gap-2 text-sm text-haze">
            <span className="h-4 w-1 rounded-full bg-flood" aria-hidden="true" />
            The top 4 go to the knockout
          </p>
        )}
      </section>

      <section aria-labelledby="fixtures-title">
        <h2 id="fixtures-title" className="mb-4 text-5xl font-black">
          Fixtures
        </h2>
        <div className="space-y-6">
          {state.rounds.map((round) => (
            <div key={round.number}>
              <h3 className="mb-2 text-xl font-bold text-haze">Round {round.number}</h3>
              <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
                {round.matches.map((match) => (
                  <MatchCard
                    key={match.number}
                    match={match}
                    isNext={match.number === state.nextMatch}
                    locked={state.knockoutStarted}
                    onOpen={onOpenMatch}
                  />
                ))}
                {round.restingTeam && (
                  <div className="flex items-center gap-3 rounded-lg border border-dashed border-haze/40 px-3 py-3 text-haze">
                    <Crest name={round.restingTeam} className="size-8 opacity-60" />
                    <span className="min-w-0 truncate">{round.restingTeam}</span>
                    <span className="ml-auto font-display text-xl font-extrabold">BYE</span>
                  </div>
                )}
              </div>
            </div>
          ))}
        </div>
      </section>
    </div>
  )
}

function NoFixtures({ teamCount, act }: { teamCount: number; act: Act }) {
  if (teamCount < 2) {
    return (
      <EmptyState title="No fixtures yet" text="A league needs at least 2 teams. Add them first.">
        <Button look="primary" onClick={() => openView('teams')}>
          Add teams
        </Button>
      </EmptyState>
    )
  }
  return (
    <EmptyState
      title="No fixtures yet"
      text={`${plural(teamCount, 'team')} are waiting. Generate the fixtures to start the league.`}
    >
      <Button look="primary" onClick={() => act('/api/fixtures')}>
        Generate fixtures
      </Button>
    </EmptyState>
  )
}
