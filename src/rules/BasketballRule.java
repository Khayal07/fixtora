package rules;

import exceptions.InvalidScoreException;

/** Basketball: 2 points for a win, 0 for a loss, no draws. */
public class BasketballRule implements ScoringRule {

    @Override
    public String getName() {
        return "Basketball";
    }

    @Override
    public int getPoints(int scored, int conceded) {
        if (scored > conceded) {
            return 2;
        }
        return 0;
    }

    @Override
    public void checkScore(int homeScore, int awayScore) throws InvalidScoreException {
        if (homeScore == awayScore) {
            throw new InvalidScoreException("Draws are not allowed in basketball");
        }
    }

    @Override
    public String getTieBreakName() {
        return "Overtime";
    }
}
