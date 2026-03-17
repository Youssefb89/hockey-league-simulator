# ENSE 375 Lab 4 – Hockey League Simulator

## Overview
A Java application that simulates games between the **Original Six NHL teams**.
It demonstrates CSV loading, in-memory data storage, CRUD operations on player
rosters, game simulation based on player ratings, and comprehensive JUnit 5
testing with JaCoCo coverage reporting.

---

## Project Structure

```
hockey-league-simulator/
├── pom.xml                             ← Maven build file (JUnit 5 + JaCoCo)
├── res/                                ← Six CSV roster files
│   ├── boston_bruins.csv
│   ├── chicago_blackhawks.csv
│   ├── detroit_red_wings.csv
│   ├── montreal_canadiens.csv
│   ├── new_york_rangers.csv
│   └── toronto_maple_leafs.csv
└── src/
    ├── main/java/hockey/
    │   ├── Main.java                   ← Entry point / CLI demo
    │   ├── HockeyLeague.java           ← Top-level façade
    │   ├── model/
    │   │   ├── Position.java           ← C, RW, LW, D, G enum
    │   │   ├── Player.java             ← Single player (name, #, rating)
    │   │   ├── Team.java               ← Roster management + validation
    │   │   └── GameResult.java         ← Immutable game result
    │   ├── db/
    │   │   └── LeagueDatabase.java     ← In-memory data store
    │   ├── io/
    │   │   └── RosterLoader.java       ← CSV parser
    │   └── game/
    │       └── GameEngine.java         ← Game simulation algorithm
    └── test/java/hockey/
        ├── PlayerTest.java             ← 20 tests
        ├── PositionTest.java           ← 7 tests
        ├── TeamTest.java               ← 27 tests
        ├── RosterLoaderTest.java       ← 14 tests
        ├── LeagueDatabaseTest.java     ← 18 tests
        ├── GameEngineTest.java         ← 14 tests
        └── HockeyLeagueTest.java       ← 21 tests  (integration)
```

---

## Roster Requirements

| Position      | Count |
|---------------|-------|
| Centre (C)    | 4     |
| Right Wing (RW)| 4    |
| Left Wing (LW) | 4    |
| Defenceman (D) | 6    |
| Goaltender (G) | 2    |
| **Total**     | **20**|

---

## CSV Format

```csv
name,position,number,rating
Auston Matthews,C,34,97
Mitch Marner,RW,16,96
...
```

- `position` must be one of: `C`, `RW`, `LW`, `D`, `G`
- `number` must be 0–99
- `rating` must be 1–99

---

## Build & Run

### Prerequisites
- Java 17+ JDK
- Apache Maven 3.8+

### Compile & run tests
```bash
mvn test
```

### Run with JaCoCo coverage report
```bash
mvn verify
# Report generated at: target/site/jacoco/index.html
```

### Run the demo application
```bash
mvn package
java -jar target/hockey-league-simulator-1.0-SNAPSHOT.jar
```

*(Run from the project root so the `res/` CSV files are on the relative path.)*

---

## Game Simulation Algorithm

1. Both teams must pass roster validation.
2. Each team's **attack strength** = average rating of forwards (C + RW + LW).
3. Each team's **defence strength** = average rating of defencemen (D).
4. Each team's **goaltender strength** = average rating of goaltenders (G).
5. Base shots = random integer in [5, 14] scaled by the attacker's forward rating
   vs. the defender's defence rating.
6. Goals = shots × (100 − opposing goaltender strength) / 100, with a small
   random noise term (±0.75).
7. The process is repeated independently for both teams; the team with more goals
   wins (ties are possible).

---

## Code Coverage

JaCoCo is configured to enforce **≥ 80 % instruction coverage** on the logic
classes (`db`, `game`, `io`, `HockeyLeague`). Getters/setters in the `model`
package are excluded from the threshold check.

Run `mvn verify` to see coverage output in the console and a detailed HTML
report at `target/site/jacoco/index.html`.

---

## Key Design Decisions

| Decision | Rationale |
|----------|-----------|
| `Team.REQUIRED_ROSTER` is a static constant | Single source of truth for roster rules |
| `LeagueDatabase` uses a `LinkedHashMap` | Preserves insertion order for `getAllTeams()` |
| `GameEngine` accepts an optional seed | Enables deterministic tests without mocking |
| `RosterLoader.loadFromString()` | Lets tests avoid file I/O entirely |
| `HockeyLeague` façade | Isolates the UI/tests from internal subsystems |
