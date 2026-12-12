package web;

import service.Tournament;

/** POST /api/demo: replaces everything with the demo teams. */
class LoadDemoHandler extends ApiHandler {

    LoadDemoHandler(Tournament tournament) {
        super(tournament, "POST");
    }

    @Override
    protected void change(FormReader form) {
        tournament.loadDemo();
    }
}
