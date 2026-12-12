package web;

import java.util.List;

import model.KnockoutMatch;
import model.LeagueMatch;
import model.Match;
import model.Round;
import model.Team;
import rules.ScoringRule;
import service.Tournament;

/** Turns the whole tournament into one JSON object for the browser. */
class StateJson {

    private final Tournament tournament;
    private final JsonWriter json = new JsonWriter();

    StateJson(Tournament tournament) {
        this.tournament = tournament;
    }

    String write() {
        json.beginObject();
        writeRule();
        json.field("hasResults", tournament.hasResults());
        json.field("leagueFinished", tournament.isLeagueFinished());
        json.field("knockoutStarted", tournament.isKnockoutStarted());
        json.field("champion", nameOf(tournament.getChampion()));
        writeNextMatch();
        writeTeams();
        writeRounds();
        writeStandings();
        writeHeadToHead();
        writeKnockout();
        json.endObject();
        return json.toString();
    }

    private void writeRule() {
        ScoringRule rule = tournament.getRule();
        json.name("rule");
        json.beginObject();
        json.field("name", rule.getName());
        json.field("tieBreakName", rule.getTieBreakName());
        json.endObject();
    }

    private void writeNextMatch() {
        if (tournament.hasUpcomingMatch()) {
            json.field("nextMatch", tournament.getNextMatch().getNumber());
        } else {
            json.field("nextMatch", null);
        }
    }

    private void writeTeams() {
        json.name("teams");
        json.beginArray();
        for (Team team : tournament.getTeams()) {
            json.value(team.getName());
        }
        json.endArray();
    }

    private void writeRounds() {
        json.name("rounds");
        json.beginArray();
        for (Round round : tournament.getRounds()) {
            json.beginObject();
            json.field("number", round.getNumber());
            json.field("restingTeam", nameOf(round.getRestingTeam()));
            json.name("matches");
            json.beginArray();
            for (LeagueMatch match : round.getMatches()) {
                json.beginObject();
                writeMatchFields(match);
                json.endObject();
            }
            json.endArray();
            json.endObject();
        }
        json.endArray();
    }

    private void writeKnockout() {
        json.name("knockout");
        json.beginArray();
        for (KnockoutMatch match : tournament.getKnockoutMatches()) {
            json.beginObject();
            writeMatchFields(match);
            json.field("hasPenalties", match.hasPenalties());
            json.field("homePenalties", match.getHomePenalties());
            json.field("awayPenalties", match.getAwayPenalties());
            json.endObject();
        }
        json.endArray();
    }

    private void writeMatchFields(Match match) {
        json.field("number", match.getNumber());
        json.field("stage", match.getStage());
        json.field("needsWinner", match.needsWinner());
        json.field("home", match.getHome().getName());
        json.field("away", match.getAway().getName());
        json.field("played", match.isPlayed());
        json.field("homeGoals", match.getHomeGoals());
        json.field("awayGoals", match.getAwayGoals());
        json.field("winner", nameOf(match.getWinner()));
    }

    private void writeStandings() {
        json.name("standings");
        json.beginArray();
        for (Team team : tournament.getStandings()) {
            json.beginObject();
            json.field("name", team.getName());
            json.field("played", team.getPlayed());
            json.field("won", team.getWon());
            json.field("drawn", team.getDrawn());
            json.field("lost", team.getLost());
            json.field("goalsFor", team.getGoalsFor());
            json.field("goalsAgainst", team.getGoalsAgainst());
            json.field("goalDifference", team.getGoalDifference());
            json.field("points", team.getPoints());
            json.endObject();
        }
        json.endArray();
    }

    /** Rows and columns have the same order as "teams". -1 means not played. */
    private void writeHeadToHead() {
        List<Team> teams = tournament.getTeams();
        json.name("headToHead");
        json.beginArray();
        for (int row = 0; row < teams.size(); row++) {
            json.beginArray();
            for (int col = 0; col < teams.size(); col++) {
                json.value(tournament.getHeadToHeadGoals(row, col));
            }
            json.endArray();
        }
        json.endArray();
    }

    private String nameOf(Team team) {
        if (team == null) {
            return null;
        }
        return team.getName();
    }
}
