package web;

import service.Tournament;

/** POST /api/fixtures: creates the league fixtures. */
class GenerateFixturesHandler extends ApiHandler {

    GenerateFixturesHandler(Tournament tournament) {
        super(tournament, "POST");
    }

    @Override
    protected void change(FormReader form) {
        tournament.generateFixtures();
    }
}
