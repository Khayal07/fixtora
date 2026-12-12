package web;

import service.Tournament;

/** GET /api/state: changes nothing, ApiHandler sends the current state. */
class StateHandler extends ApiHandler {

    StateHandler(Tournament tournament) {
        super(tournament, "GET");
    }

    @Override
    protected void change(FormReader form) {
        // Nothing to change.
    }
}
