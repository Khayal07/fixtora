import { type FormEvent, useState } from 'react'
import type { Match, Rule, ScoreInput, Toast } from '../types'
import { Button } from './Button'
import { Crest } from './Crest'
import { Modal } from './Modal'
import { ScoreStepper } from './ScoreStepper'
import { ToastMessage } from './ToastMessage'

interface Props {
  match: Match
  rule: Rule
  busy: boolean
  toast: Toast | null
  onSave: (score: ScoreInput) => void
  onClose: () => void
}

export function ResultDialog({ match, rule, busy, toast, onSave, onClose }: Props) {
  const [home, setHome] = useState(String(match.homeGoals))
  const [away, setAway] = useState(String(match.awayGoals))
  const [homePens, setHomePens] = useState('0')
  const [awayPens, setAwayPens] = useState('0')

  const isLevel = home.trim() !== '' && Number(home) === Number(away)
  const needsTieBreak = match.needsWinner && isLevel

  const save = (event: FormEvent) => {
    event.preventDefault()
    onSave(needsTieBreak ? { home, away, homePens, awayPens } : { home, away })
  }

  return (
    <Modal title={`Result: ${match.home} against ${match.away}`} onClose={onClose}>
      {/* A modal dialog covers the page, so the message must be inside it. */}
      <ToastMessage toast={toast} />
      <form onSubmit={save} className="p-4 sm:p-6">
        <p className="text-center text-sm font-semibold text-haze">{match.stage}</p>

        <div className="mt-4 grid grid-cols-2 items-end gap-4 sm:gap-8">
          <Side name={match.home} value={home} onChange={setHome} />
          <Side name={match.away} value={away} onChange={setAway} />
        </div>

        {needsTieBreak && (
          <fieldset className="mt-5 rounded-lg border border-flood/50 p-4 pt-2">
            <legend className="px-2 font-semibold text-flood">{rule.tieBreakName}</legend>
            <p className="mb-3 text-center text-sm text-haze">
              The score is level. A knockout match needs a winner.
            </p>
            <div className="grid grid-cols-2 gap-4 sm:gap-8">
              <ScoreStepper small label={`${rule.tieBreakName} ${match.home}`} value={homePens} onChange={setHomePens} />
              <ScoreStepper small label={`${rule.tieBreakName} ${match.away}`} value={awayPens} onChange={setAwayPens} />
            </div>
          </fieldset>
        )}

        <div className="mt-6 flex justify-end gap-3">
          <Button onClick={onClose}>Cancel</Button>
          <Button look="primary" type="submit" disabled={busy} className="flex-1 sm:flex-none">
            Save result
          </Button>
        </div>
      </form>
    </Modal>
  )
}

interface SideProps {
  name: string
  value: string
  onChange: (value: string) => void
}

function Side({ name, value, onChange }: SideProps) {
  return (
    <div className="min-w-0">
      <div className="mb-4 flex flex-col items-center gap-2">
        <Crest name={name} className="size-16" />
        <p className="line-clamp-2 text-center font-semibold wrap-anywhere">{name}</p>
      </div>
      <ScoreStepper label={`Score ${name}`} value={value} onChange={onChange} />
    </div>
  )
}
