package service;

import java.util.List;

import model.Team;

/** Sorts teams for the league table with a hand-written bubble sort. */
public class StandingsSorter {

    /**
     * Returns a sorted copy, best team first.
     * The original list keeps its order, because the head-to-head table uses its indexes.
     */
    public Team[] sort(List<Team> teams) {
        Team[] table = new Team[teams.size()];
        for (int i = 0; i < table.length; i++) {
            table[i] = teams.get(i);
        }

        // After each pass the weakest remaining team is at the end,
        // so the next pass can stop one place earlier.
        for (int pass = 0; pass < table.length - 1; pass++) {
            for (int i = 0; i < table.length - 1 - pass; i++) {
                if (isBetter(table[i + 1], table[i])) {
                    Team temp = table[i];
                    table[i] = table[i + 1];
                    table[i + 1] = temp;
                }
            }
        }
        return table;
    }

    /** Compares points first, then goal difference, then goals scored. */
    private boolean isBetter(Team a, Team b) {
        if (a.getPoints() != b.getPoints()) {
            return a.getPoints() > b.getPoints();
        }
        if (a.getGoalDifference() != b.getGoalDifference()) {
            return a.getGoalDifference() > b.getGoalDifference();
        }
        return a.getGoalsFor() > b.getGoalsFor();
    }
}
