package model;

import exceptions.InvalidScoreException;

/**
 * A match between two teams.
 * The class is abstract because a match is always a league match or a knockout match.
 */
public abstract class Match {

    // Only this class needs the limit, so it is private.
    private static final int MAX_SCORE = 999;

    // Protected: LeagueMatch and KnockoutMatch use these fields directly.
    protected final int number;
    protected final Team home;
    protected final Team away;
    protected int homeGoals;
    protected int awayGoals;
    protected boolean played;

    public Match(int number, Team home, Team away) {
        this.number = number;
        this.home = home;
        this.away = away;
    }

    /** Text like "Round 1" or "Final". Every kind of match has its own answer. */
    public abstract String getStage();

    /** True if this match is not allowed to end in a draw. */
    public abstract boolean needsWinner();

    /** Saves the result of a normal match. */
    public void recordResult(int homeScore, int awayScore) throws InvalidScoreException {
        checkScore(homeScore, awayScore);
        homeGoals = homeScore;
        awayGoals = awayScore;
        played = true;
    }

    /**
     * Overloaded version with penalties.
     * Most matches have no penalties, so the base class refuses them.
     * KnockoutMatch overrides this method.
     */
    public void recordResult(int homeScore, int awayScore, int homePens, int awayPens)
            throws InvalidScoreException {
        throw new InvalidScoreException("Penalties are only used in knockout matches");
    }

    /** Protected, because the subclasses need the same check. */
    protected void checkScore(int homeScore, int awayScore) throws InvalidScoreException {
        if (homeScore < 0 || awayScore < 0) {
            throw new InvalidScoreException("Score cannot be negative");
        }
        if (homeScore > MAX_SCORE || awayScore > MAX_SCORE) {
            throw new InvalidScoreException("Score cannot be higher than " + MAX_SCORE);
        }
    }

    /** Returns the winner, or null if the match is a draw or not played yet. */
    public Team getWinner() {
        if (homeGoals > awayGoals) {
            return home;
        }
        if (awayGoals > homeGoals) {
            return away;
        }
        return null;
    }

    /** Text for the console: "2 - 1", or "vs" before the match is played. */
    public String getScoreText() {
        if (!played) {
            return "vs";
        }
        return homeGoals + " - " + awayGoals;
    }

    public int getNumber() {
        return number;
    }

    public Team getHome() {
        return home;
    }

    public Team getAway() {
        return away;
    }

    public int getHomeGoals() {
        return homeGoals;
    }

    public int getAwayGoals() {
        return awayGoals;
    }

    public boolean isPlayed() {
        return played;
    }
}
