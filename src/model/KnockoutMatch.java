package model;

import exceptions.InvalidScoreException;

/** A semi-final or the final. It always needs a winner, so penalties can decide it. */
public class KnockoutMatch extends Match {

    private final String stage;
    private int homePenalties;
    private int awayPenalties;

    public KnockoutMatch(int number, Team home, Team away, String stage) {
        super(number, home, away);
        this.stage = stage;
    }

    @Override
    public String getStage() {
        return stage;
    }

    @Override
    public boolean needsWinner() {
        return true;
    }

    @Override
    public void recordResult(int homeScore, int awayScore) throws InvalidScoreException {
        checkScore(homeScore, awayScore);
        if (homeScore == awayScore) {
            throw new InvalidScoreException(
                    "A knockout match cannot end level. Enter the tie-break score too");
        }
        super.recordResult(homeScore, awayScore);
    }

    @Override
    public void recordResult(int homeScore, int awayScore, int homePens, int awayPens)
            throws InvalidScoreException {
        checkScore(homeScore, awayScore);
        checkScore(homePens, awayPens);
        if (homeScore != awayScore) {
            throw new InvalidScoreException("The tie-break is only used when the score is level");
        }
        if (homePens == awayPens) {
            throw new InvalidScoreException("The tie-break must have a winner");
        }
        // The other recordResult refuses a level score, so we call the version of Match.
        super.recordResult(homeScore, awayScore);
        homePenalties = homePens;
        awayPenalties = awayPens;
    }

    /** A level score is decided by the penalties instead of being a draw. */
    @Override
    public Team getWinner() {
        if (homePenalties > awayPenalties) {
            return home;
        }
        if (awayPenalties > homePenalties) {
            return away;
        }
        return super.getWinner();
    }

    /** Adds the penalties after the score, for example "1 - 1 (4 - 3)". */
    @Override
    public String getScoreText() {
        if (hasPenalties()) {
            return super.getScoreText() + " (" + homePenalties + " - " + awayPenalties + ")";
        }
        return super.getScoreText();
    }

    public boolean hasPenalties() {
        return homePenalties != awayPenalties;
    }

    public int getHomePenalties() {
        return homePenalties;
    }

    public int getAwayPenalties() {
        return awayPenalties;
    }
}
