import { motion } from 'motion/react'
import { scoreLabels, signed } from '../lib/format'
import type { Standing } from '../types'
import { CountUp } from './CountUp'
import { Crest } from './Crest'

const NUMBER = 'px-1.5 text-right tabular-nums'
const WIDE_ONLY = 'hidden sm:table-cell'

interface Props {
  standings: Standing[]
  ruleName: string
}

/** The order comes from the Java bubble sort. Rows slide when that order changes. */
export function StandingsTable({ standings, ruleName }: Props) {
  const labels = scoreLabels(ruleName)
  const showCut = standings.length > 4

  return (
    <table className="w-full border-separate border-spacing-x-0 border-spacing-y-1">
      <thead>
        <tr className="text-sm text-haze">
          <th scope="col">
            <span className="sr-only">Place</span>
          </th>
          <th className="pl-1 text-left font-semibold" scope="col">
            Team
          </th>
          <Head short="P" long="Played" />
          <Head short="W" long="Won" wide />
          <Head short="D" long="Drawn" wide />
          <Head short="L" long="Lost" wide />
          <Head short={labels.scored} long={labels.scoredLong} wide />
          <Head short={labels.conceded} long={labels.concededLong} wide />
          <Head short={labels.difference} long={labels.differenceLong} />
          <th className="pr-4 text-right font-semibold" scope="col">
            <abbr title="Points" className="no-underline">
              Pts
            </abbr>
          </th>
        </tr>
      </thead>
      <tbody>
        {standings.map((team, index) => (
          <motion.tr
            key={team.name}
            layout="position"
            transition={{ type: 'spring', stiffness: 170, damping: 24 }}
            className="h-16 *:bg-stand"
          >
            <td
              className={`min-w-11 rounded-l-lg border-l-4 text-center font-display text-2xl font-extrabold text-haze ${showCut && index < 4 ? 'border-flood' : 'border-transparent'}`}
            >
              {index + 1}
            </td>
            <td className="w-full max-w-0 pl-1">
              <div className="flex items-center gap-3">
                <Crest name={team.name} className="size-9" />
                <div className="min-w-0">
                  <div className="truncate font-semibold">{team.name}</div>
                  <div className="text-sm text-haze sm:hidden">
                    {team.won}W {team.drawn}D {team.lost}L
                  </div>
                </div>
              </div>
            </td>
            <td className={NUMBER}>
              <CountUp value={team.played} />
            </td>
            <td className={`${NUMBER} ${WIDE_ONLY}`}>
              <CountUp value={team.won} />
            </td>
            <td className={`${NUMBER} ${WIDE_ONLY}`}>
              <CountUp value={team.drawn} />
            </td>
            <td className={`${NUMBER} ${WIDE_ONLY}`}>
              <CountUp value={team.lost} />
            </td>
            <td className={`${NUMBER} ${WIDE_ONLY}`}>
              <CountUp value={team.goalsFor} />
            </td>
            <td className={`${NUMBER} ${WIDE_ONLY}`}>
              <CountUp value={team.goalsAgainst} />
            </td>
            <td className={NUMBER}>
              <CountUp value={team.goalDifference} format={signed} />
            </td>
            <td className="min-w-14 rounded-r-lg pr-4 text-right font-display text-4xl leading-none font-black text-flood">
              <CountUp value={team.points} />
            </td>
          </motion.tr>
        ))}
      </tbody>
    </table>
  )
}

function Head({ short, long, wide = false }: { short: string; long: string; wide?: boolean }) {
  return (
    <th scope="col" className={`min-w-9 px-1.5 text-right font-semibold ${wide ? WIDE_ONLY : ''}`}>
      <abbr title={long} className="no-underline">
        {short}
      </abbr>
    </th>
  )
}
