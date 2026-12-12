import { Button } from '../components/Button'
import { Crest } from '../components/Crest'
import { EmptyState } from '../components/EmptyState'
import { openView } from '../hooks/useView'
import type { TournamentState } from '../types'

const RESULTS = {
  win: { label: 'Win', color: 'var(--color-win)', verb: 'beat' },
  draw: { label: 'Draw', color: 'var(--color-draw)', verb: 'drew with' },
  loss: { label: 'Loss', color: 'var(--color-loss)', verb: 'lost to' },
}

export function HeadToHeadView({ state }: { state: TournamentState }) {
  if (!state.hasResults) {
    return (
      <EmptyState
        title="Nobody has met yet"
        text="After the first result, this page shows who beat who, for every pair of teams."
      >
        <Button look="primary" onClick={() => openView('league')}>
          Open the league
        </Button>
      </EmptyState>
    )
  }

  const { teams, headToHead } = state
  const margins = teams.flatMap((_, row) =>
    teams.map((_, col) => Math.abs(headToHead[row][col] - headToHead[col][row])),
  )
  const biggestMargin = Math.max(1, ...margins)

  return (
    <section aria-labelledby="h2h-title">
      <div className="mb-6 flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 id="h2h-title" className="text-5xl font-black sm:text-6xl">
            Head to head
          </h1>
          <p className="mt-3 max-w-xl text-haze">
            Each row shows the scores of one team. A stronger colour means a bigger margin.
          </p>
        </div>
        <ul className="flex gap-4 text-sm font-semibold">
          {Object.values(RESULTS).map((result) => (
            <li key={result.label} className="flex items-center gap-2">
              <span className="size-4 rounded-sm" style={{ background: result.color }} />
              {result.label}
            </li>
          ))}
        </ul>
      </div>

      <div className="relative overflow-x-auto pb-2">
        <table className="w-full border-separate border-spacing-1">
          <thead>
            <tr>
              <td />
              {teams.map((team) => (
                <th key={team} scope="col" className="pb-1">
                  <Crest name={team} className="mx-auto size-9" />
                  <span className="sr-only">{team}</span>
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {teams.map((team, row) => (
              <tr key={team}>
                <th scope="row" className="sticky left-0 z-10 w-px rounded-md bg-stand px-1.5 text-left font-semibold whitespace-nowrap sm:px-4">
                  <span className="flex items-center gap-3">
                    <Crest name={team} className="size-9" />
                    <span className="sr-only sm:hidden">{team}</span>
                    <span className="hidden max-w-52 truncate sm:block">{team}</span>
                  </span>
                </th>
                {teams.map((opponent, col) => (
                  <Cell
                    key={opponent}
                    team={team}
                    opponent={opponent}
                    scored={headToHead[row][col]}
                    conceded={headToHead[col][row]}
                    biggestMargin={biggestMargin}
                  />
                ))}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  )
}

interface CellProps {
  team: string
  opponent: string
  scored: number
  conceded: number
  biggestMargin: number
}

function Cell({ team, opponent, scored, conceded, biggestMargin }: CellProps) {
  const size = 'h-16 min-w-16 rounded-md text-center sm:h-24 sm:min-w-24'

  if (team === opponent) {
    return <td className={`${size} diagonal-none`} />
  }
  if (scored < 0) {
    return (
      <td className={`${size} bg-stand text-haze`} title={`${team} and ${opponent} have not met yet`}>
        {'–'}
      </td>
    )
  }

  const result = scored > conceded ? RESULTS.win : scored < conceded ? RESULTS.loss : RESULTS.draw
  // 55% for the smallest margin, 100% for the biggest one.
  const strength = scored === conceded ? 60 : 55 + (45 * Math.abs(scored - conceded)) / biggestMargin

  return (
    <td
      className={`${size} font-display text-2xl font-extrabold tracking-normal transition-colors duration-500 sm:text-4xl`}
      style={{ background: `color-mix(in oklab, ${result.color} ${strength}%, var(--color-stand))` }}
      title={`${team} ${result.verb} ${opponent}`}
    >
      {scored}
      {'–'}
      {conceded}
    </td>
  )
}
