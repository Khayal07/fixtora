package web;

import service.Tournament;

/** POST /api/reset: back to an empty tournament. */
class ResetHandler extends ApiHandler {

    ResetHandler(Tournament tournament) {
        super(tournament, "POST");
    }

    @Override
    protected void change(FormReader form) {
        tournament.reset();
    }
}
