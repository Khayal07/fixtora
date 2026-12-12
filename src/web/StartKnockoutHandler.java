package web;

import service.Tournament;

/** POST /api/knockout: starts the semi-finals. */
class StartKnockoutHandler extends ApiHandler {

    StartKnockoutHandler(Tournament tournament) {
        super(tournament, "POST");
    }

    @Override
    protected void change(FormReader form) {
        tournament.startKnockout();
    }
}
