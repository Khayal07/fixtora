package web;

import exceptions.InvalidScoreException;
import service.Tournament;

/** POST /api/result with "match", "home", "away" and, for penalties, "homePens", "awayPens". */
class RecordResultHandler extends ApiHandler {

    RecordResultHandler(Tournament tournament) {
        super(tournament, "POST");
    }

    @Override
    protected void change(FormReader form) throws InvalidScoreException {
        int match = form.getNumber("match");
        int home = form.getNumber("home");
        int away = form.getNumber("away");

        if (form.has("homePens") || form.has("awayPens")) {
            tournament.recordResult(match, home, away,
                    form.getNumber("homePens"), form.getNumber("awayPens"));
        } else {
            tournament.recordResult(match, home, away);
        }
    }
}
