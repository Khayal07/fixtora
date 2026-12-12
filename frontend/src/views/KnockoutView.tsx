import { motion } from 'motion/react'
import { Button } from '../components/Button'
import { Crest } from '../components/Crest'
import { MatchCard } from '../components/MatchCard'
import { leagueMatches, plural } from '../lib/format'
import type { Match, TournamentState } from '../types'

interface Props {
  state: TournamentState
  onOpenMatch: (match: Match) => void
  onStart: () => void
}

export function KnockoutView({ state, onOpenMatch, onStart }: Props) {
  const [firstSemi, secondSemi, final] = state.knockout
  // Before the knockout starts, show who would play now.
  const places = canPreview(state)
    ? state.standings.map((team) => team.name)
    : ['1st place', '2nd place', '3rd place', '4th place']
  const isPreview = canPreview(state)
  const shared = { state, onOpen: onOpenMatch }

  return (
    <div>
      {state.champion ? <Champion name={state.champion} /> : <Intro state={state} onStart={onStart} />}

      <div className="grid grid-cols-1 gap-6 md:grid-cols-[minmax(0,1fr)_4rem_minmax(0,1fr)] md:gap-0">
        <div className="grid grid-cols-1 gap-6 md:gap-0">
          <Slot title="Semi-final 1" match={firstSemi} home={places[0]} away={places[3]} isPreview={isPreview} {...shared} />
          <Slot title="Semi-final 2" match={secondSemi} home={places[1]} away={places[2]} isPreview={isPreview} {...shared} />
        </div>

        {/* Lines from both semi-finals to the final. Phones show one column, so no lines there. */}
        <div aria-hidden="true" className="relative hidden md:block">
          <div className="absolute inset-y-1/4 left-0 w-1/2 rounded-r-md border-2 border-l-0 border-haze/40" />
          <div className="absolute top-1/2 right-0 w-1/2 border-t-2 border-haze/40" />
        </div>

        <div className="self-center">
          <Slot
            title="Final"
            match={final}
            home={firstSemi?.winner ?? 'Winner of semi-final 1'}
            away={secondSemi?.winner ?? 'Winner of semi-final 2'}
            {...shared}
          />
        </div>
      </div>
    </div>
  )
}

function canPreview(state: TournamentState) {
  return state.hasResults && state.teams.length >= 4
}

function describe(state: TournamentState) {
  if (state.knockoutStarted) {
    return `No draws from here. A level match is decided by ${state.rule.tieBreakName.toLowerCase()}.`
  }
  const left = leagueMatches(state).filter((match) => !match.played).length
  const intro = 'The top 4 of the league play two semi-finals and a final.'
  if (left === 0) {
    return intro
  }
  const toGo = `${intro} ${plural(left, 'league match', 'league matches')} to go.`
  return canPreview(state) ? `${toGo} This is how it looks if the league ended now.` : toGo
}

function Intro({ state, onStart }: { state: TournamentState; onStart: () => void }) {
  return (
    <div className="mb-8 flex flex-wrap items-end justify-between gap-4">
      <div>
        <h1 className="text-5xl font-black sm:text-6xl">Knockout</h1>
        <p className="mt-3 max-w-xl text-haze">{describe(state)}</p>
      </div>
      {!state.knockoutStarted && (
        <Button look={state.leagueFinished ? 'primary' : 'quiet'} onClick={onStart}>
          Start knockout
        </Button>
      )}
    </div>
  )
}

function Champion({ name }: { name: string }) {
  return (
    <motion.section
      initial={{ opacity: 0, scale: 0.92 }}
      animate={{ opacity: 1, scale: 1 }}
      transition={{ type: 'spring', stiffness: 120, damping: 16 }}
      className="mb-12 flex flex-col items-center pt-2 text-center sm:pt-6"
    >
      <Crest name={name} className="size-28 sm:size-36" />
      <p className="mt-5 text-lg font-semibold text-haze">Champion</p>
      <h1 className="mt-1 max-w-full text-6xl font-black wrap-anywhere text-flood sm:text-8xl lg:text-9xl">
        {name}
      </h1>
    </motion.section>
  )
}

interface SlotProps {
  title: string
  match: Match | undefined
  state: TournamentState
  home: string
  away: string
  /** True if home and away are teams and not texts like "1st place". */
  isPreview?: boolean
  onOpen: (match: Match) => void
}

/** One place in the bracket: a real match, or who could play here. */
function Slot({ title, match, state, home, away, isPreview = false, onOpen }: SlotProps) {
  return (
    // The space below is as high as the title, so the bracket lines meet the middle of the card.
    <section className="md:pb-7">
      <h2 className="mb-2 text-xl font-bold text-haze">{title}</h2>
      {match ? (
        <MatchCard
          match={match}
          isNext={match.number === state.nextMatch}
          locked={match.played}
          onOpen={onOpen}
        />
      ) : (
        <div className="rounded-lg border border-dashed border-haze/40 px-3 text-haze">
          {[home, away].map((name) => (
            <p key={name} className="flex h-12 items-center gap-3 border-rail last:border-t">
              {isPreview && <Crest name={name} className="size-8 opacity-60" />}
              <span className="truncate">{name}</span>
            </p>
          ))}
        </div>
      )}
    </section>
  )
}
