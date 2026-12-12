import type { Match } from '../types'
import { CountUp } from './CountUp'
import { Crest } from './Crest'

interface Props {
  match: Match
  isNext: boolean
  locked: boolean
  onOpen: (match: Match) => void
}

/** Click opens the result dialog. A locked card is only text. */
export function MatchCard({ match, isNext, locked, onOpen }: Props) {
  const look = `block w-full rounded-lg border bg-stand text-left ${isNext ? 'border-flood' : 'border-rail'}`
  const content = (
    <>
      <Row match={match} side="home" />
      <div className="mx-3 border-t border-rail" />
      <Row match={match} side="away" />
    </>
  )

  if (locked) {
    return <div className={look}>{content}</div>
  }
  return (
    <button
      type="button"
      onClick={() => onOpen(match)}
      aria-label={`${match.home} against ${match.away}: ${match.played ? 'correct the result' : 'enter the result'}`}
      className={`${look} transition-colors hover:bg-stand-up`}
    >
      {content}
    </button>
  )
}

function Row({ match, side }: { match: Match; side: 'home' | 'away' }) {
  const name = match[side]
  const goals = side === 'home' ? match.homeGoals : match.awayGoals
  const penalties = side === 'home' ? match.homePenalties : match.awayPenalties
  const lost = match.winner !== null && match.winner !== name

  return (
    <div className="flex items-center gap-3 px-3 py-2">
      <Crest name={name} className="size-8" />
      <span className={`min-w-0 flex-1 truncate font-semibold ${lost ? 'text-haze' : ''}`}>{name}</span>
      {match.hasPenalties && <span className="font-display text-xl font-bold text-haze">({penalties})</span>}
      <span
        className={`min-w-8 text-right font-display text-3xl leading-none font-extrabold ${match.played && !lost ? '' : 'text-haze'}`}
      >
        {match.played ? <CountUp value={goals} /> : '–'}
      </span>
    </div>
  )
}
