export interface Rule {
  name: string
  tieBreakName: string
}

export interface Match {
  number: number
  stage: string
  needsWinner: boolean
  home: string
  away: string
  played: boolean
  homeGoals: number
  awayGoals: number
  winner: string | null
  hasPenalties?: boolean
  homePenalties?: number
  awayPenalties?: number
}

export interface Round {
  number: number
  restingTeam: string | null
  matches: Match[]
}

export interface Standing {
  name: string
  played: number
  won: number
  drawn: number
  lost: number
  goalsFor: number
  goalsAgainst: number
  goalDifference: number
  points: number
}

export interface TournamentState {
  rule: Rule
  hasResults: boolean
  leagueFinished: boolean
  knockoutStarted: boolean
  champion: string | null
  nextMatch: number | null
  teams: string[]
  rounds: Round[]
  standings: Standing[]
  /** Same order as teams. -1 means the two teams have not met yet. */
  headToHead: number[][]
  knockout: Match[]
}

export interface Toast {
  id: number
  message: string
}

/** The text of the inputs. Java checks it, so the browser does not. */
export interface ScoreInput {
  home: string
  away: string
  homePens?: string
  awayPens?: string
}
