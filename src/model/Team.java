package model;

/**
 * One team and its league statistics.
 * All fields are private. Other classes can read them with getters,
 * but they can change the statistics only with addResult and resetStats.
 */
public class Team {

    private final String name;
    private int won;
    private int drawn;
    private int lost;
    private int goalsFor;
    private int goalsAgainst;
    private int points;

    public Team(String name) {
        this.name = name;
    }

    /** Adds one league match to the statistics of this team. */
    public void addResult(int scored, int conceded, int earnedPoints) {
        if (scored > conceded) {
            won++;
        } else if (scored == conceded) {
            drawn++;
        } else {
            lost++;
        }
        goalsFor += scored;
        goalsAgainst += conceded;
        points += earnedPoints;
    }

    /** Sets everything back to zero, so the table can be calculated again. */
    public void resetStats() {
        won = 0;
        drawn = 0;
        lost = 0;
        goalsFor = 0;
        goalsAgainst = 0;
        points = 0;
    }

    public String getName() {
        return name;
    }

    // Played and goal difference are calculated, not stored,
    // so they can never disagree with the other numbers.
    public int getPlayed() {
        return won + drawn + lost;
    }

    public int getGoalDifference() {
        return goalsFor - goalsAgainst;
    }

    public int getWon() {
        return won;
    }

    public int getDrawn() {
        return drawn;
    }

    public int getLost() {
        return lost;
    }

    public int getGoalsFor() {
        return goalsFor;
    }

    public int getGoalsAgainst() {
        return goalsAgainst;
    }

    public int getPoints() {
        return points;
    }

    @Override
    public String toString() {
        return name;
    }
}
