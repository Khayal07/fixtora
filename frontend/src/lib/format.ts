import type { Match, TournamentState } from '../types'

/** Uses the real minus sign, which is as wide as the plus sign. */
export function signed(value: number) {
  if (value > 0) return `+${value}`
  if (value < 0) return `−${-value}`
  return '0'
}

export function plural(count: number, word: string, many = `${word}s`) {
  return `${count} ${count === 1 ? word : many}`
}

export function leagueMatches(state: TournamentState) {
  return state.rounds.flatMap((round) => round.matches)
}

export function findNextMatch(state: TournamentState): Match | null {
  const all = [...leagueMatches(state), ...state.knockout]
  return all.find((match) => match.number === state.nextMatch) ?? null
}

/** Basketball teams score points, football teams score goals. */
export function scoreLabels(ruleName: string) {
  return ruleName === 'Basketball'
    ? { scored: 'PF', conceded: 'PA', difference: 'PD', scoredLong: 'Points for', concededLong: 'Points against', differenceLong: 'Point difference' }
    : { scored: 'GF', conceded: 'GA', difference: 'GD', scoredLong: 'Goals for', concededLong: 'Goals against', differenceLong: 'Goal difference' }
}
