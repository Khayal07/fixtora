package model;

/** A normal league match. It can end in a draw if the scoring rule allows it. */
public class LeagueMatch extends Match {

    private final int round;

    public LeagueMatch(int number, Team home, Team away, int round) {
        super(number, home, away);
        this.round = round;
    }

    @Override
    public String getStage() {
        return "Round " + round;
    }

    @Override
    public boolean needsWinner() {
        return false;
    }
}
