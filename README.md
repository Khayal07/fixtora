# Fixtora

**Requires Java 17 or newer.** Check your version first:

```
java -version
```

The first line must show 17 or a higher number, for example `openjdk version "17.0.12"`.
If it shows `1.8`, that is Java 8 and Fixtora will not start. Install a newer JDK first.

## What it does

Fixtora is a tournament manager written in plain Java, without frameworks or external libraries.

- Add, list and remove teams. Two teams cannot have the same name.
- Create round-robin fixtures: every team plays every other team once. With an odd number of teams, one team has a BYE in each round.
- Play the next match from a queue, or enter and correct the result of any match.
- See the standings, sorted by points, then goal difference, then goals scored.
- See a head-to-head grid with the score between every two teams.
- Play a knockout with the top 4 teams: two semi-finals and a final. Penalties decide a level match.
- Change between football rules (3-1-0) and basketball rules (2-0, no draws).
- Load 4 demo teams for a quick start.

There are two ways to use it: a **console menu** and a **website**. Both use the same Java classes.

## How to run in Eclipse

1. Open Eclipse and choose **File > Import... > General > Existing Projects into Workspace**.
2. In **Select root directory**, choose the `fixtora` folder (the one with the `.project` file).
3. Click **Finish**.
4. Open `src/app/Main.java`, right-click it and choose **Run As > Java Application**.
5. Click into the **Console** view and choose 1 (console mode) or 2 (web mode).

For web mode, open http://localhost:8080 in a browser. Stop the server with the red button in the Console view.

To skip the first question, open **Run > Run Configurations... > Arguments** and write `--console` or `--web` in **Program arguments**.

If Eclipse shows an error about the JRE or "JavaSE-17", open **Window > Preferences > Java > Installed JREs** and add a JDK 17 or newer.

## How to run without Eclipse

Run these commands in the `fixtora` folder.

Windows (PowerShell):

```
javac -encoding UTF-8 -d bin (Get-ChildItem src -Recurse -Filter *.java).FullName
java -cp bin app.Main
```

Linux or macOS:

```
javac -encoding UTF-8 -d bin $(find src -name "*.java")
java -cp bin app.Main
```

| Command | What starts |
|---|---|
| `java -cp bin app.Main` | a small menu that asks for the mode |
| `java -cp bin app.Main --console` | console mode |
| `java -cp bin app.Main --web` | web mode on http://localhost:8080 |

Web mode must be started from the `fixtora` folder, because it reads the website from `public`.
If port 8080 is busy, set the `PORT` environment variable to another number.

## A quick demo in the console

`4` load demo teams, `5` generate fixtures, `7` play the next match (6 times), `9` standings, `10` head-to-head, `12` start the knockout, `7` play the two semi-finals and the final.

## How the code is organised

| Package | What is inside |
|---|---|
| `model` | `Team`, `Match` and its two subclasses, `Round` |
| `rules` | the `ScoringRule` interface with football and basketball |
| `exceptions` | three custom checked exceptions |
| `service` | `Tournament` (the main class) and its helpers |
| `app` | `Main` and the console menu |
| `web` | the web server and the JSON API |

`Tournament` is the only class that changes anything. The menu and the web server only ask it to do something and show the answer.

## The website

The server uses `com.sun.net.httpserver.HttpServer`, which is part of the JDK. The `web` package is the only Java code that goes beyond the syllabus. Every address has its own handler class, and all of them extend `ApiHandler`.

| Address | Fields | What it does |
|---|---|---|
| `GET /api/state` | | sends the whole tournament |
| `POST /api/teams/add` | `name` | adds a team |
| `POST /api/teams/remove` | `name` | removes a team |
| `POST /api/demo` | | loads 4 demo teams |
| `POST /api/fixtures` | | creates the fixtures |
| `POST /api/result` | `match`, `home`, `away`, optional `homePens`, `awayPens` | saves a result |
| `POST /api/rule` | `rule` = `football` or `basketball` | changes the scoring rule |
| `POST /api/knockout` | | starts the semi-finals |
| `POST /api/reset` | | deletes everything |

Every answer contains the new state. If Java throws an exception, the answer is `{"error": "..."}` with the message of the exception, and the website shows it.

The website is written with React, TypeScript and Tailwind in `frontend`. The finished build is in `public` and is part of the project, so **running Fixtora needs only Java**. Node.js is needed only to change the website:

```
cd frontend
npm install
npm run build
```

For development, start the Java server and then run `npm run dev`.

## Syllabus topic -> where it is in the code

| Topic | File | Method or place |
|---|---|---|
| Classes and objects | `model/Team.java` | constructor `Team(String name)`, created in `Tournament.addTeam` |
| Methods | `service/Tournament.java` | `addTeam`, `generateFixtures`, `playNextMatch` |
| Access modifier `public` | `service/Tournament.java` | the class and the methods that the menu calls |
| Access modifier `protected` | `model/Match.java` | the fields `home`, `away`, `homeGoals`, `awayGoals`... and `checkScore`, used directly in `KnockoutMatch` |
| Access modifier default (package-private) | `service/HeadToHeadTable.java`, `service/KnockoutStage.java` | the classes, their constructors and methods: only `Tournament` in the same package uses them |
| Access modifier `private` | `model/Team.java`, `service/Tournament.java` | all fields of `Team`; helper methods like `recalculateStandings` |
| Encapsulation | `model/Team.java` | private fields with getters, changed only by `addResult` and `resetStats` |
| Encapsulation of a list | `service/Tournament.java` | `getTeams` returns a copy |
| Abstract class | `model/Match.java` | abstract methods `getStage` and `needsWinner` |
| Inheritance | `model/LeagueMatch.java`, `model/KnockoutMatch.java` | `extends Match`, `super(...)` in the constructors |
| Overloading | `model/Match.java` | `recordResult(int, int)` and `recordResult(int, int, int, int)` |
| Overriding | `model/KnockoutMatch.java` | `getWinner`, `getScoreText`, both `recordResult` methods |
| Polymorphism with a superclass | `app/TablePrinter.java` | `printMatch(Match match)` works for league and knockout matches |
| Interface | `rules/ScoringRule.java` | implemented by `FootballRule` and `BasketballRule` |
| Polymorphism with an interface | `service/Tournament.java` | `rule.getPoints(...)` in `addToStandings`, `changeRule(ScoringRule newRule)` |
| ArrayList | `service/Tournament.java` | fields `teams` and `rounds` |
| LinkedList as a queue | `service/Tournament.java` | field `upcoming`: `addLast` in `generateFixtures`, `getFirst` in `getNextMatch`, `removeFirst` in `playNextMatch` |
| 1D array | `service/FixtureGenerator.java` | `Team[] circle` in `generate` and `rotate` |
| 2D array | `service/HeadToHeadTable.java` | `int[][] goals` in `save` and `clear` |
| if / else | `model/Team.java` | `addResult` |
| switch | `app/ConsoleMenu.java` | `runChoice`, `changeRule` |
| for loop | `service/StandingsSorter.java` | `sort` (bubble sort with two loops) |
| for-each loop | `service/Tournament.java` | `recalculateStandings` |
| while loop | `app/ConsoleMenu.java`, `app/InputReader.java` | `run`, `readNumber` |
| User-defined exceptions (checked) | `exceptions/` | `InvalidScoreException`, `DuplicateTeamException`, `TeamNotFoundException` |
| Throwing exceptions | `model/Match.java`, `rules/BasketballRule.java` | `checkScore` |
| Catching exceptions | `app/ConsoleMenu.java` | `addTeam`, `removeTeam`, `playNextMatch` |
| Built-in unchecked exceptions | `app/InputReader.java`, `service/Tournament.java` | `NumberFormatException` in `readNumber`, `IllegalStateException` in `startKnockout` |
| Command-line arguments | `app/Main.java` | `main`, `startFromArgument` |
