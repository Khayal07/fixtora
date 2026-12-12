package service;

import java.util.ArrayList;
import java.util.List;

import model.KnockoutMatch;
import model.Team;

/**
 * The semi-finals and the final for the top 4 teams.
 * Package-private like HeadToHeadTable: only Tournament should use it.
 */
class KnockoutStage {

    static final int TEAM_COUNT = 4;

    private final KnockoutMatch firstSemi;
    private final KnockoutMatch secondSemi;
    private KnockoutMatch finalMatch;

    /** The table must be sorted, because the places decide who plays who. */
    KnockoutStage(Team[] table, int firstMatchNumber) {
        // 1st meets 4th and 2nd meets 3rd, so a better league place gives an easier opponent.
        firstSemi = new KnockoutMatch(firstMatchNumber, table[0], table[3], "Semi-final 1");
        secondSemi = new KnockoutMatch(firstMatchNumber + 1, table[1], table[2], "Semi-final 2");
    }

    /** True when both semi-finals are played but the final does not exist yet. */
    boolean isReadyForFinal() {
        return finalMatch == null && firstSemi.isPlayed() && secondSemi.isPlayed();
    }

    KnockoutMatch createFinal() {
        finalMatch = new KnockoutMatch(secondSemi.getNumber() + 1,
                firstSemi.getWinner(), secondSemi.getWinner(), "Final");
        return finalMatch;
    }

    List<KnockoutMatch> getMatches() {
        List<KnockoutMatch> matches = new ArrayList<>();
        matches.add(firstSemi);
        matches.add(secondSemi);
        if (finalMatch != null) {
            matches.add(finalMatch);
        }
        return matches;
    }

    /** Returns the winner of the final, or null if it is not played yet. */
    Team getChampion() {
        if (finalMatch == null) {
            return null;
        }
        return finalMatch.getWinner();
    }
}
