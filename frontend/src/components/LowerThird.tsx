import { AnimatePresence, motion } from 'motion/react'
import { findNextMatch } from '../lib/format'
import type { Match, TournamentState } from '../types'
import { Button } from './Button'
import { Crest } from './Crest'

interface Props {
  state: TournamentState
  onOpen: (match: Match) => void
  onStartKnockout: () => void
}

/** The bar at the bottom, like in a TV broadcast. It shows the first match of the Java queue. */
export function LowerThird({ state, onOpen, onStartKnockout }: Props) {
  const next = findNextMatch(state)
  const readyForKnockout = state.leagueFinished && !state.knockoutStarted && state.teams.length >= 4
  if (!next && !readyForKnockout) {
    return null
  }

  return (
    <aside
      aria-label="Up next"
      className="fixed inset-x-0 bottom-0 z-20 border-t-2 border-flood bg-stand/95 backdrop-blur"
    >
      <div className="mx-auto flex max-w-7xl items-center gap-3 overflow-hidden px-4 py-3 sm:px-6">
        <AnimatePresence mode="wait" initial={false}>
          <motion.div
            key={next ? next.number : 'finished'}
            initial={{ x: -40, opacity: 0 }}
            animate={{ x: 0, opacity: 1 }}
            exit={{ x: 24, opacity: 0 }}
            transition={{ duration: 0.22 }}
            className="flex min-w-0 flex-1 flex-col gap-1 sm:flex-row sm:items-center sm:gap-6"
          >
            {next ? (
              <>
                <p className="shrink-0 text-sm font-semibold text-flood">Up next: {next.stage}</p>
                <p className="flex min-w-0 items-center gap-1.5 font-display text-lg leading-tight font-extrabold tracking-normal sm:gap-2 sm:text-3xl">
                  <Crest name={next.home} className="hidden size-9 sm:block" />
                  <span className="truncate">{next.home}</span>
                  <span className="font-sans text-sm font-normal text-haze">v</span>
                  <span className="truncate">{next.away}</span>
                  <Crest name={next.away} className="hidden size-9 sm:block" />
                </p>
              </>
            ) : (
              <p className="font-display text-xl leading-tight font-extrabold sm:text-3xl">
                League finished. The top 4 are ready.
              </p>
            )}
          </motion.div>
        </AnimatePresence>
        {next ? (
          <Button look="primary" onClick={() => onOpen(next)} className="shrink-0">
            Enter result
          </Button>
        ) : (
          <Button look="primary" onClick={onStartKnockout} className="shrink-0">
            Start knockout
          </Button>
        )}
      </div>
    </aside>
  )
}
