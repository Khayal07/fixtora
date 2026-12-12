package web;

import exceptions.InvalidScoreException;
import rules.BasketballRule;
import rules.FootballRule;
import service.Tournament;

/** POST /api/rule with "rule": football or basketball. */
class ChangeRuleHandler extends ApiHandler {

    ChangeRuleHandler(Tournament tournament) {
        super(tournament, "POST");
    }

    @Override
    protected void change(FormReader form) throws InvalidScoreException {
        String rule = form.getText("rule");
        switch (rule) {
            case "football":
                tournament.changeRule(new FootballRule());
                break;
            case "basketball":
                tournament.changeRule(new BasketballRule());
                break;
            default:
                throw new IllegalArgumentException("Unknown scoring rule: " + rule);
        }
    }
}
