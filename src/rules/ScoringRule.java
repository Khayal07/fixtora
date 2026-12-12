package rules;

import exceptions.InvalidScoreException;

/**
 * How a sport gives points for a league match.
 * Tournament only knows this interface, so a new sport needs one new class
 * and no change in Tournament.
 */
public interface ScoringRule {

    String getName();

    /** Points for a team that scored and conceded this many goals. */
    int getPoints(int scored, int conceded);

    /** Throws an exception if this sport does not allow the score. */
    void checkScore(int homeScore, int awayScore) throws InvalidScoreException;

    /** What decides a level knockout match in this sport. */
    String getTieBreakName();
}
