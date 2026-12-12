import { MotionConfig } from 'motion/react'
import { useEffect, useRef, useState } from 'react'
import { ConfirmDialog } from './components/ConfirmDialog'
import { Header } from './components/Header'
import { LowerThird } from './components/LowerThird'
import { ResultDialog } from './components/ResultDialog'
import { ToastMessage } from './components/ToastMessage'
import { WakingUp } from './components/WakingUp'
import { useTournament } from './hooks/useTournament'
import { openView, useView } from './hooks/useView'
import { celebrate } from './lib/celebrate'
import type { Match, ScoreInput, TournamentState } from './types'
import { HeadToHeadView } from './views/HeadToHeadView'
import { KnockoutView } from './views/KnockoutView'
import { LeagueView } from './views/LeagueView'
import { TeamsView } from './views/TeamsView'

const DANGER = {
  reset: { title: 'Reset the tournament?', action: 'Reset tournament', path: '/api/reset' },
  demo: { title: 'Load the demo teams?', action: 'Load demo teams', path: '/api/demo' },
}

type DangerId = keyof typeof DANGER

export function App() {
  const { state, waking, busy, toast, act } = useTournament()
  const view = useView()
  const [openMatch, setOpenMatch] = useState<Match | null>(null)
  const [danger, setDanger] = useState<DangerId | null>(null)
  const previous = useRef<TournamentState | null>(null)

  // Confetti only at the moment somebody wins, not after every reload.
  useEffect(() => {
    if (state?.champion && previous.current && !previous.current.champion) {
      openView('knockout')
      celebrate(state.champion)
    }
    previous.current = state
  }, [state])

  if (!state || waking) {
    return (
      <>
        <div className="floodlights" />
        <WakingUp visible={waking} />
      </>
    )
  }

  const runDanger = async (id: DangerId) => {
    setDanger(null)
    if (await act(DANGER[id].path)) {
      openView('teams')
    }
  }

  // Ask only when there are results to lose.
  const askDanger = (id: DangerId) => (state.hasResults ? setDanger(id) : runDanger(id))

  const saveResult = async (score: ScoreInput) => {
    if (openMatch && (await act('/api/result', { match: String(openMatch.number), ...score }))) {
      setOpenMatch(null)
    }
  }

  const startKnockout = async () => {
    if (await act('/api/knockout')) {
      openView('knockout')
    }
  }

  return (
    <MotionConfig reducedMotion="user">
      <div className="floodlights" data-bright={state.champion !== null} />
      <Header
        view={view}
        ruleName={state.rule.name}
        onRule={(rule) => act('/api/rule', { rule })}
        onReset={() => askDanger('reset')}
      />

      <main className="mx-auto max-w-7xl px-4 pt-8 pb-36 sm:px-6 sm:pt-10">
        {view === 'teams' && (
          <TeamsView state={state} busy={busy} act={act} onLoadDemo={() => askDanger('demo')} />
        )}
        {view === 'league' && <LeagueView state={state} act={act} onOpenMatch={setOpenMatch} />}
        {view === 'head-to-head' && <HeadToHeadView state={state} />}
        {view === 'knockout' && (
          <KnockoutView state={state} onOpenMatch={setOpenMatch} onStart={startKnockout} />
        )}
      </main>

      <LowerThird state={state} onOpen={setOpenMatch} onStartKnockout={startKnockout} />

      {openMatch && (
        <ResultDialog
          key={openMatch.number}
          match={openMatch}
          rule={state.rule}
          busy={busy}
          toast={toast}
          onSave={saveResult}
          onClose={() => setOpenMatch(null)}
        />
      )}
      {danger && (
        <ConfirmDialog
          title={DANGER[danger].title}
          text="All teams, results and the knockout will be deleted. You cannot undo this."
          action={DANGER[danger].action}
          onConfirm={() => runDanger(danger)}
          onClose={() => setDanger(null)}
        />
      )}
      {!openMatch && <ToastMessage toast={toast} />}
    </MotionConfig>
  )
}
