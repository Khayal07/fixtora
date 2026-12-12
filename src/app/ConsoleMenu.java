package app;

import exceptions.DuplicateTeamException;
import exceptions.InvalidScoreException;
import exceptions.TeamNotFoundException;
import model.Match;
import rules.BasketballRule;
import rules.FootballRule;
import service.Tournament;

/** The text menu. It asks the user, calls Tournament and shows the answer. */
public class ConsoleMenu {

    private final Tournament tournament = new Tournament();
    private final TablePrinter printer = new TablePrinter();
    private final InputReader input;

    public ConsoleMenu(InputReader input) {
        this.input = input;
    }

    public void run() {
        int choice = -1;
        while (choice != 0) {
            printMenu();
            choice = input.readNumber("Choose: ");
            System.out.println();
            try {
                runChoice(choice);
            } catch (IllegalStateException e) {
                // Right action at the wrong time, for example "play" before there are fixtures.
                printError(e);
            } catch (IllegalArgumentException e) {
                // Wrong value, for example an empty team name.
                printError(e);
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("===== FIXTORA (" + tournament.getRule().getName() + ") =====");
        System.out.println(" 1. Add team              8. Enter or correct a result");
        System.out.println(" 2. Remove team           9. Standings");
        System.out.println(" 3. List teams           10. Head-to-head");
        System.out.println(" 4. Load demo teams      11. Change scoring rule");
        System.out.println(" 5. Generate fixtures    12. Start knockout");
        System.out.println(" 6. Show fixtures        13. Show knockout");
        System.out.println(" 7. Play next match      14. Reset");
        System.out.println(" 0. Exit");
    }

    private void runChoice(int choice) {
        switch (choice) {
            case 1:
                addTeam();
                break;
            case 2:
                removeTeam();
                break;
            case 3:
                printer.printTeams(tournament.getTeams());
                break;
            case 4:
                loadDemo();
                break;
            case 5:
                tournament.generateFixtures();
                printer.printFixtures(tournament.getRounds());
                break;
            case 6:
                printer.printFixtures(tournament.getRounds());
                break;
            case 7:
                playNextMatch();
                break;
            case 8:
                enterResult();
                break;
            case 9:
                printer.printStandings(tournament.getStandings());
                break;
            case 10:
                printer.printHeadToHead(tournament);
                break;
            case 11:
                changeRule();
                break;
            case 12:
                tournament.startKnockout();
                printer.printKnockout(tournament);
                break;
            case 13:
                printer.printKnockout(tournament);
                break;
            case 14:
                reset();
                break;
            case 0:
                System.out.println("Goodbye!");
                break;
            default:
                System.out.println("There is no option " + choice + ".");
        }
    }

    private void addTeam() {
        String name = input.readText("Team name: ");
        try {
            tournament.addTeam(name);
            System.out.println("Added " + name + ".");
        } catch (DuplicateTeamException e) {
            printError(e);
        }
    }

    private void removeTeam() {
        printer.printTeams(tournament.getTeams());
        String name = input.readText("Name of the team to remove: ");
        try {
            tournament.removeTeam(name);
            System.out.println("Removed " + name + ".");
        } catch (TeamNotFoundException e) {
            printError(e);
        }
    }

    private void loadDemo() {
        if (canDeleteResults()) {
            tournament.loadDemo();
            printer.printTeams(tournament.getTeams());
        }
    }

    private void reset() {
        if (canDeleteResults()) {
            tournament.reset();
            System.out.println("The tournament is empty now.");
        }
    }

    /** Asks only if there is something to lose. */
    private boolean canDeleteResults() {
        if (!tournament.hasResults()) {
            return true;
        }
        int answer = input.readNumber("All results will be deleted. 1 = continue, 0 = cancel: ");
        return answer == 1;
    }

    private void playNextMatch() {
        Match match = tournament.getNextMatch();
        int[] score = readScore(match);
        try {
            if (score.length == 4) {
                tournament.playNextMatch(score[0], score[1], score[2], score[3]);
            } else {
                tournament.playNextMatch(score[0], score[1]);
            }
            printSaved(match);
        } catch (InvalidScoreException e) {
            printError(e);
        }
    }

    private void enterResult() {
        printer.printFixtures(tournament.getRounds());
        if (tournament.getRounds().isEmpty()) {
            return;
        }
        if (tournament.isKnockoutStarted()) {
            printer.printKnockout(tournament);
        }
        int number = input.readNumber("Match number: ");
        Match match = tournament.findMatch(number);
        int[] score = readScore(match);
        try {
            if (score.length == 4) {
                tournament.recordResult(number, score[0], score[1], score[2], score[3]);
            } else {
                tournament.recordResult(number, score[0], score[1]);
            }
            printSaved(match);
        } catch (InvalidScoreException e) {
            printError(e);
        }
    }

    /**
     * Returns {home, away}. If a knockout match is level,
     * it returns {home, away, home penalties, away penalties}.
     */
    private int[] readScore(Match match) {
        String homeName = match.getHome().getName();
        String awayName = match.getAway().getName();

        System.out.println(match.getStage() + ": " + homeName + " vs " + awayName);
        int home = input.readNumber("Score of " + homeName + ": ");
        int away = input.readNumber("Score of " + awayName + ": ");

        if (match.needsWinner() && home == away) {
            String tieBreak = tournament.getRule().getTieBreakName();
            int homePens = input.readNumber(tieBreak + " of " + homeName + ": ");
            int awayPens = input.readNumber(tieBreak + " of " + awayName + ": ");
            return new int[] {home, away, homePens, awayPens};
        }
        return new int[] {home, away};
    }

    private void printSaved(Match match) {
        System.out.println("Saved:");
        printer.printMatch(match);
        if (tournament.getChampion() != null) {
            System.out.println("*** CHAMPION: " + tournament.getChampion().getName() + " ***");
        }
    }

    private void changeRule() {
        int number = input.readNumber("1 = Football (3-1-0), 2 = Basketball (2-0, no draws): ");
        try {
            switch (number) {
                case 1:
                    tournament.changeRule(new FootballRule());
                    break;
                case 2:
                    tournament.changeRule(new BasketballRule());
                    break;
                default:
                    System.out.println("There is no rule " + number + ".");
            }
            System.out.println("Scoring rule: " + tournament.getRule().getName());
        } catch (InvalidScoreException e) {
            printError(e);
        }
    }

    private void printError(Exception e) {
        System.out.println("Error: " + e.getMessage());
    }
}
