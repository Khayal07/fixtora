package web;

import exceptions.TeamNotFoundException;
import service.Tournament;

/** POST /api/teams/remove with "name". */
class RemoveTeamHandler extends ApiHandler {

    RemoveTeamHandler(Tournament tournament) {
        super(tournament, "POST");
    }

    @Override
    protected void change(FormReader form) throws TeamNotFoundException {
        tournament.removeTeam(form.getText("name"));
    }
}
