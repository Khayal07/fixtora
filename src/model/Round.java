package model;

import java.util.ArrayList;
import java.util.List;

/** One round of the league: its matches and the team that rests, if there is one. */
public class Round {

    private final int number;
    private final List<LeagueMatch> matches = new ArrayList<>();
    private Team restingTeam;

    public Round(int number) {
        this.number = number;
    }

    public void addMatch(LeagueMatch match) {
        matches.add(match);
    }

    public void setRestingTeam(Team team) {
        restingTeam = team;
    }

    public int getNumber() {
        return number;
    }

    public List<LeagueMatch> getMatches() {
        return matches;
    }

    /** Returns the team with a BYE, or null if every team plays in this round. */
    public Team getRestingTeam() {
        return restingTeam;
    }
}
