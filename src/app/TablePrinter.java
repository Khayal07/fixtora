package app;

import java.util.List;

import model.KnockoutMatch;
import model.LeagueMatch;
import model.Match;
import model.Round;
import model.Team;
import service.Tournament;

/** Prints the tournament as text. It only reads data and never changes anything. */
public class TablePrinter {

    private static final int MAX_NAME_LENGTH = 20;

    public void printTeams(List<Team> teams) {
        if (teams.isEmpty()) {
            System.out.println("No teams yet.");
            return;
        }
        for (int i = 0; i < teams.size(); i++) {
            System.out.println((i + 1) + ". " + teams.get(i).getName());
        }
    }

    public void printFixtures(List<Round> rounds) {
        if (rounds.isEmpty()) {
            System.out.println("No fixtures yet. Generate them first.");
            return;
        }
        for (Round round : rounds) {
            System.out.println("Round " + round.getNumber());
            for (LeagueMatch match : round.getMatches()) {
                printMatch(match);
            }
            if (round.getRestingTeam() != null) {
                System.out.println("       BYE: " + round.getRestingTeam().getName());
            }
        }
    }

    /** Works for every kind of match, because getScoreText is overridden in KnockoutMatch. */
    public void printMatch(Match match) {
        System.out.println("  [" + match.getNumber() + "]  " + match.getHome().getName()
                + "  " + match.getScoreText() + "  " + match.getAway().getName());
    }

    public void printStandings(Team[] table) {
        if (table.length == 0) {
            System.out.println("No teams yet.");
            return;
        }
        System.out.printf("%-3s %-20s %3s %3s %3s %3s %5s %5s %5s %4s%n",
                "#", "Team", "P", "W", "D", "L", "GF", "GA", "GD", "Pts");
        for (int i = 0; i < table.length; i++) {
            Team team = table[i];
            System.out.printf("%-3d %-20s %3d %3d %3d %3d %5d %5d %5d %4d%n",
                    i + 1, shorten(team.getName()), team.getPlayed(), team.getWon(),
                    team.getDrawn(), team.getLost(), team.getGoalsFor(),
                    team.getGoalsAgainst(), team.getGoalDifference(), team.getPoints());
        }
    }

    /** Rows and columns are the team numbers. A row shows the score from the view of its team. */
    public void printHeadToHead(Tournament tournament) {
        List<Team> teams = tournament.getTeams();
        if (teams.isEmpty()) {
            System.out.println("No teams yet.");
            return;
        }

        System.out.printf("%-24s", "");
        for (int col = 0; col < teams.size(); col++) {
            System.out.printf("%-9s", col + 1);
        }
        System.out.println();

        for (int row = 0; row < teams.size(); row++) {
            System.out.printf("%-3d %-20s", row + 1, shorten(teams.get(row).getName()));
            for (int col = 0; col < teams.size(); col++) {
                System.out.printf("%-9s", getCellText(tournament, row, col));
            }
            System.out.println();
        }
    }

    private String getCellText(Tournament tournament, int row, int col) {
        if (row == col) {
            return "x";
        }
        if (!tournament.haveMet(row, col)) {
            return ".";
        }
        return tournament.getHeadToHeadGoals(row, col) + "-" + tournament.getHeadToHeadGoals(col, row);
    }

    public void printKnockout(Tournament tournament) {
        if (!tournament.isKnockoutStarted()) {
            System.out.println("The knockout has not started yet.");
            return;
        }
        for (KnockoutMatch match : tournament.getKnockoutMatches()) {
            System.out.println(match.getStage());
            printMatch(match);
        }
        if (tournament.getChampion() != null) {
            System.out.println("*** CHAMPION: " + tournament.getChampion().getName() + " ***");
        }
    }

    /** Long names would break the columns. */
    private String shorten(String name) {
        if (name.length() <= MAX_NAME_LENGTH) {
            return name;
        }
        return name.substring(0, MAX_NAME_LENGTH - 3) + "...";
    }
}
