package service;

import java.util.ArrayList;
import java.util.List;

import model.LeagueMatch;
import model.Round;
import model.Team;

/**
 * Creates round-robin fixtures with the circle method:
 * the first team stays in its place, all other teams move one place each round.
 * The team at the start of the array plays the team at the end, and so on to the middle.
 */
public class FixtureGenerator {

    public List<Round> generate(List<Team> teams) {
        // An empty place in the circle. The team that meets it does not play in that round.
        Team bye = new Team("BYE");
        Team[] circle = createCircle(teams, bye);

        List<Round> rounds = new ArrayList<>();
        int matchNumber = 1;

        for (int roundNumber = 1; roundNumber < circle.length; roundNumber++) {
            Round round = new Round(roundNumber);

            for (int i = 0; i < circle.length / 2; i++) {
                Team home = circle[i];
                Team away = circle[circle.length - 1 - i];

                // The first team never moves, so without this swap it would always play at home.
                if (i == 0 && roundNumber % 2 == 0) {
                    Team temp = home;
                    home = away;
                    away = temp;
                }

                if (home == bye) {
                    round.setRestingTeam(away);
                } else if (away == bye) {
                    round.setRestingTeam(home);
                } else {
                    round.addMatch(new LeagueMatch(matchNumber, home, away, roundNumber));
                    matchNumber++;
                }
            }

            rounds.add(round);
            rotate(circle);
        }
        return rounds;
    }

    /** Copies the teams to an array. The circle method needs an even number of places. */
    private Team[] createCircle(List<Team> teams, Team bye) {
        int size = teams.size();
        if (size % 2 == 1) {
            size++;
        }

        Team[] circle = new Team[size];
        for (int i = 0; i < teams.size(); i++) {
            circle[i] = teams.get(i);
        }
        if (teams.size() < size) {
            circle[size - 1] = bye;
        }
        return circle;
    }

    /** Moves every team one place to the right. The team at index 0 stays. */
    private void rotate(Team[] circle) {
        Team last = circle[circle.length - 1];
        for (int i = circle.length - 1; i > 1; i--) {
            circle[i] = circle[i - 1];
        }
        circle[1] = last;
    }
}
