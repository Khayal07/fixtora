package web;

import exceptions.DuplicateTeamException;
import service.Tournament;

/** POST /api/teams/add with "name". */
class AddTeamHandler extends ApiHandler {

    AddTeamHandler(Tournament tournament) {
        super(tournament, "POST");
    }

    @Override
    protected void change(FormReader form) throws DuplicateTeamException {
        tournament.addTeam(form.getText("name"));
    }
}
