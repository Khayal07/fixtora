package service;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import exceptions.DuplicateTeamException;
import exceptions.InvalidScoreException;
import exceptions.TeamNotFoundException;
import model.KnockoutMatch;
import model.LeagueMatch;
import model.Match;
import model.Round;
import model.Team;
import rules.FootballRule;
import rules.ScoringRule;

/**
 * The whole tournament: teams, fixtures, results and the scoring rule.
 * The console menu and the web server use only this class to change anything.
 */
public class Tournament {

    private static final String[] DEMO_TEAMS = {
        "North Falcons", "River Wolves", "Harbor Sharks", "Iron Titans"
    };

    private final FixtureGenerator fixtureGenerator = new FixtureGenerator();
    private final StandingsSorter standingsSorter = new StandingsSorter();

    private final List<Team> teams = new ArrayList<>();
    private List<Round> rounds = new ArrayList<>();

    // A queue: new matches go to the end, the next match is always the first one.
    private final LinkedList<Match> upcoming = new LinkedList<>();

    private HeadToHeadTable headToHead = new HeadToHeadTable(0);
    private ScoringRule rule = new FootballRule();

    // Null until the knockout starts.
    private KnockoutStage knockout;

    // ---------- Teams ----------

    public void addTeam(String name) throws DuplicateTeamException {
        checkNoResults();
        String cleanName = name.trim();
        if (cleanName.isEmpty()) {
            throw new IllegalArgumentException("Team name cannot be empty");
        }
        if (findTeam(cleanName) != null) {
            throw new DuplicateTeamException(cleanName);
        }
        teams.add(new Team(cleanName));
        clearFixtures();
    }

    public void removeTeam(String name) throws TeamNotFoundException {
        checkNoResults();
        Team team = findTeam(name.trim());
        if (team == null) {
            throw new TeamNotFoundException(name.trim());
        }
        teams.remove(team);
        clearFixtures();
    }

    /** Replaces everything with 4 sample teams. */
    public void loadDemo() {
        reset();
        for (String name : DEMO_TEAMS) {
            teams.add(new Team(name));
        }
        // reset made a head-to-head table for 0 teams, now we need one for 4.
        clearFixtures();
    }

    /** Back to an empty tournament with the football rule. */
    public void reset() {
        teams.clear();
        rule = new FootballRule();
        clearFixtures();
    }

    // ---------- Fixtures ----------

    public void generateFixtures() {
        checkNoResults();
        if (teams.size() < 2) {
            throw new IllegalStateException("Add at least 2 teams first");
        }
        clearFixtures();
        rounds = fixtureGenerator.generate(teams);
        for (Round round : rounds) {
            for (LeagueMatch match : round.getMatches()) {
                upcoming.addLast(match);
            }
        }
    }

    /** WHY: fixtures are made for an exact list of teams. If the list changes, they are wrong. */
    private void clearFixtures() {
        rounds = new ArrayList<>();
        upcoming.clear();
        headToHead = new HeadToHeadTable(teams.size());
        knockout = null;
    }

    /**
     * WHY: results belong to the current teams and fixtures.
     * Changing these after the first result would silently delete results.
     */
    private void checkNoResults() {
        if (hasResults()) {
            throw new IllegalStateException(
                    "Teams and fixtures cannot change after the first result. Reset first");
        }
    }

    // ---------- Results ----------

    /** Plays the first match of the queue. */
    public void playNextMatch(int homeScore, int awayScore) throws InvalidScoreException {
        Match match = getNextMatch();
        saveResult(match, homeScore, awayScore);
        // WHY: we remove the match only after saving. If the score is wrong,
        // saveResult throws an exception and the match stays first in the queue.
        upcoming.removeFirst();
        updateAfterResult();
    }

    /** Overloaded version for a knockout match that is decided by penalties. */
    public void playNextMatch(int homeScore, int awayScore, int homePens, int awayPens)
            throws InvalidScoreException {
        Match match = getNextMatch();
        saveResult(match, homeScore, awayScore, homePens, awayPens);
        upcoming.removeFirst();
        updateAfterResult();
    }

    /** Enters or corrects the result of any match, not only the next one. */
    public void recordResult(int matchNumber, int homeScore, int awayScore)
            throws InvalidScoreException {
        Match match = findMatch(matchNumber);
        saveResult(match, homeScore, awayScore);
        // For a correction the match is not in the queue any more, then remove does nothing.
        upcoming.remove(match);
        updateAfterResult();
    }

    public void recordResult(int matchNumber, int homeScore, int awayScore,
            int homePens, int awayPens) throws InvalidScoreException {
        Match match = findMatch(matchNumber);
        saveResult(match, homeScore, awayScore, homePens, awayPens);
        upcoming.remove(match);
        updateAfterResult();
    }

    private void saveResult(Match match, int homeScore, int awayScore)
            throws InvalidScoreException {
        checkNotLocked(match);
        // WHY: the scoring rule is about league points. A knockout match gives no points
        // and checks by itself that there is a winner.
        if (!match.needsWinner()) {
            rule.checkScore(homeScore, awayScore);
        }
        match.recordResult(homeScore, awayScore);
    }

    private void saveResult(Match match, int homeScore, int awayScore, int homePens, int awayPens)
            throws InvalidScoreException {
        checkNotLocked(match);
        match.recordResult(homeScore, awayScore, homePens, awayPens);
    }

    /**
     * WHY: the league table decides who plays in the semi-finals, and the semi-finals
     * decide who plays in the final. If an old result changed after the knockout started,
     * the wrong teams could be in these matches. So saved results are locked from then on.
     */
    private void checkNotLocked(Match match) {
        if (isKnockoutStarted() && match.isPlayed()) {
            throw new IllegalStateException("Saved results are locked after the knockout starts");
        }
    }

    private void updateAfterResult() {
        recalculateStandings();
        if (isKnockoutStarted() && knockout.isReadyForFinal()) {
            upcoming.addLast(knockout.createFinal());
        }
    }

    /**
     * WHY: we start from zero and count all played matches again, instead of adding
     * only the new result. A corrected result or a new scoring rule then needs no special
     * "undo" code, and the table can never disagree with the results.
     */
    private void recalculateStandings() {
        for (Team team : teams) {
            team.resetStats();
        }
        headToHead.clear();

        for (Round round : rounds) {
            for (LeagueMatch match : round.getMatches()) {
                if (match.isPlayed()) {
                    addToStandings(match);
                }
            }
        }
    }

    private void addToStandings(LeagueMatch match) {
        Team home = match.getHome();
        Team away = match.getAway();
        int homeGoals = match.getHomeGoals();
        int awayGoals = match.getAwayGoals();

        // Polymorphism: we do not know here which sport it is, the rule object knows.
        home.addResult(homeGoals, awayGoals, rule.getPoints(homeGoals, awayGoals));
        away.addResult(awayGoals, homeGoals, rule.getPoints(awayGoals, homeGoals));
        headToHead.save(teams.indexOf(home), teams.indexOf(away), homeGoals, awayGoals);
    }

    // ---------- Scoring rule ----------

    public void changeRule(ScoringRule newRule) throws InvalidScoreException {
        // WHY locked: another rule can change the order of the table,
        // but the semi-finals were already made from the old order.
        if (isKnockoutStarted()) {
            throw new IllegalStateException("The scoring rule is locked after the knockout starts");
        }

        // WHY refused: a saved draw has no meaning in basketball. We check all results
        // before we change anything, so a refused switch leaves the tournament as it was.
        for (Round round : rounds) {
            for (LeagueMatch match : round.getMatches()) {
                if (match.isPlayed()) {
                    newRule.checkScore(match.getHomeGoals(), match.getAwayGoals());
                }
            }
        }

        rule = newRule;
        // WHY: old results are worth different points now (a win is 3 or 2).
        recalculateStandings();
    }

    // ---------- Knockout ----------

    public void startKnockout() {
        if (isKnockoutStarted()) {
            throw new IllegalStateException("The knockout has already started");
        }
        if (teams.size() < KnockoutStage.TEAM_COUNT) {
            throw new IllegalStateException("The knockout needs at least 4 teams");
        }
        // WHY: before the last league match we do not know who the top 4 teams are.
        if (!isLeagueFinished()) {
            throw new IllegalStateException("Play all league matches first");
        }
        knockout = new KnockoutStage(getStandings(), countLeagueMatches() + 1);
        for (KnockoutMatch match : knockout.getMatches()) {
            upcoming.addLast(match);
        }
    }

    public boolean isKnockoutStarted() {
        return knockout != null;
    }

    /** Returns an empty list before the knockout starts. */
    public List<KnockoutMatch> getKnockoutMatches() {
        if (!isKnockoutStarted()) {
            return new ArrayList<>();
        }
        return knockout.getMatches();
    }

    /** Returns null until the final is played. */
    public Team getChampion() {
        if (!isKnockoutStarted()) {
            return null;
        }
        return knockout.getChampion();
    }

    // ---------- Questions about the tournament ----------

    public boolean hasUpcomingMatch() {
        return !upcoming.isEmpty();
    }

    public Match getNextMatch() {
        if (upcoming.isEmpty()) {
            throw new IllegalStateException("There is no match to play");
        }
        return upcoming.getFirst();
    }

    public Match findMatch(int matchNumber) {
        for (Round round : rounds) {
            for (LeagueMatch match : round.getMatches()) {
                if (match.getNumber() == matchNumber) {
                    return match;
                }
            }
        }
        for (KnockoutMatch match : getKnockoutMatches()) {
            if (match.getNumber() == matchNumber) {
                return match;
            }
        }
        throw new IllegalArgumentException("There is no match number " + matchNumber);
    }

    public boolean hasResults() {
        for (Round round : rounds) {
            for (LeagueMatch match : round.getMatches()) {
                if (match.isPlayed()) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isLeagueFinished() {
        for (Round round : rounds) {
            for (LeagueMatch match : round.getMatches()) {
                if (!match.isPlayed()) {
                    return false;
                }
            }
        }
        // Without fixtures there is no league that could be finished.
        return !rounds.isEmpty();
    }

    /** Teams sorted for the table, best team first. */
    public Team[] getStandings() {
        return standingsSorter.sort(teams);
    }

    /** True if these two teams have already played their league match. */
    public boolean haveMet(int teamIndex, int opponentIndex) {
        return getHeadToHeadGoals(teamIndex, opponentIndex) != HeadToHeadTable.NOT_PLAYED;
    }

    /** Goals that one team scored against the other, or -1 if they have not met. */
    public int getHeadToHeadGoals(int teamIndex, int opponentIndex) {
        return headToHead.getGoals(teamIndex, opponentIndex);
    }

    /** Returns a copy, so other classes must use addTeam and removeTeam to change the list. */
    public List<Team> getTeams() {
        return new ArrayList<>(teams);
    }

    /** Returns a copy for the same reason as getTeams. */
    public List<Round> getRounds() {
        return new ArrayList<>(rounds);
    }

    public ScoringRule getRule() {
        return rule;
    }

    // ---------- Small private helpers ----------

    /** Returns null if there is no such team. "wolves" and "Wolves" are the same team. */
    private Team findTeam(String name) {
        for (Team team : teams) {
            if (team.getName().equalsIgnoreCase(name)) {
                return team;
            }
        }
        return null;
    }

    private int countLeagueMatches() {
        int count = 0;
        for (Round round : rounds) {
            count += round.getMatches().size();
        }
        return count;
    }
}
