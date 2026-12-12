package rules;

/** Football: 3 points for a win, 1 for a draw, 0 for a loss. */
public class FootballRule implements ScoringRule {

    @Override
    public String getName() {
        return "Football";
    }

    @Override
    public int getPoints(int scored, int conceded) {
        if (scored > conceded) {
            return 3;
        }
        if (scored == conceded) {
            return 1;
        }
        return 0;
    }

    @Override
    public void checkScore(int homeScore, int awayScore) {
        // Draws are fine in football, so there is nothing to refuse here.
    }

    @Override
    public String getTieBreakName() {
        return "Penalties";
    }
}
