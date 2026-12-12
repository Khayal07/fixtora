package service;

/**
 * Remembers the score between every two teams in a 2D array.
 * goals[i][j] = goals that team i scored against team j.
 *
 * The class has no access modifier (package-private): only Tournament,
 * which is in the same package, should use it.
 */
class HeadToHeadTable {

    // 0 is a real score, so "not played" needs a number that no score can have.
    static final int NOT_PLAYED = -1;

    private final int[][] goals;

    HeadToHeadTable(int teamCount) {
        goals = new int[teamCount][teamCount];
        clear();
    }

    void clear() {
        for (int row = 0; row < goals.length; row++) {
            for (int col = 0; col < goals[row].length; col++) {
                goals[row][col] = NOT_PLAYED;
            }
        }
    }

    /** One match fills two cells: one from the view of each team. */
    void save(int homeIndex, int awayIndex, int homeGoals, int awayGoals) {
        goals[homeIndex][awayIndex] = homeGoals;
        goals[awayIndex][homeIndex] = awayGoals;
    }

    int getGoals(int teamIndex, int opponentIndex) {
        return goals[teamIndex][opponentIndex];
    }
}
