package hockey;

import hockey.model.*;

import java.io.IOException;
import java.nio.file.Paths;

/**
 * Entry point for the Hockey League Simulator.
 *
 * Loads all six original NHL team rosters from the res/ directory,
 * prints each roster, then plays a demonstration game.
 */
public class Main {

    // Relative paths to CSV files (from project root)
    private static final String[][] TEAMS = {
        {"Boston Bruins",           "res/boston_bruins.csv"},
        {"Chicago Blackhawks",      "res/chicago_blackhawks.csv"},
        {"Detroit Red Wings",       "res/detroit_red_wings.csv"},
        {"Montreal Canadiens",      "res/montreal_canadiens.csv"},
        {"New York Rangers",        "res/new_york_rangers.csv"},
        {"Toronto Maple Leafs",     "res/toronto_maple_leafs.csv"},
    };

    public static void main(String[] args) {
        HockeyLeague league = new HockeyLeague();

        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║       HOCKEY LEAGUE SIMULATOR – Original Six     ║");
        System.out.println("╚══════════════════════════════════════════════════╝\n");

        // ── Load all rosters ──────────────────────────────────────────────────
        for (String[] entry : TEAMS) {
            String teamName = entry[0];
            String csvPath  = entry[1];
            try {
                league.loadTeamFromFile(teamName, csvPath);
                System.out.println("✔  Loaded: " + teamName);
            } catch (IOException e) {
                System.err.println("✘  Failed to load " + teamName + ": " + e.getMessage());
            }
        }

        System.out.println("\n── Roster Summary ───────────────────────────────────");
        for (Team team : league.getAllTeams()) {
            System.out.printf("  %-28s  avg rating = %.1f  valid = %s%n",
                    team.getName(),
                    team.getAverageRating(),
                    team.isRosterValid() ? "YES" : "NO");
        }

        // ── Demo: print full Boston roster ───────────────────────────────────
        league.getTeam("Boston Bruins").ifPresent(t -> {
            System.out.println("\n" + t);
        });

        // ── Demo: add / remove / edit a player ───────────────────────────────
        System.out.println("── Player Operations Demo ───────────────────────────");
        try {
            Player newPlayer = new Player("Demo Player", Position.C, 99, 75);
            league.addPlayer("Boston Bruins", newPlayer);
            System.out.println("Added #99 Demo Player to Boston Bruins.");

            league.updatePlayerRating("Boston Bruins", 99, 80);
            System.out.println("Updated #99 Demo Player rating to 80.");

            boolean removed = league.removePlayer("Boston Bruins", 99);
            System.out.println("Removed #99 Demo Player: " + removed);
        } catch (Exception e) {
            System.err.println("Operation failed: " + e.getMessage());
        }

        // ── Play all match-ups ────────────────────────────────────────────────
        System.out.println("\n── Game Simulation ──────────────────────────────────");
        java.util.List<Team> teams = league.getAllTeams();
        for (int i = 0; i < teams.size(); i++) {
            for (int j = i + 1; j < teams.size(); j++) {
                try {
                    GameResult result = league.playGame(
                            teams.get(i).getName(), teams.get(j).getName());
                    System.out.println("  " + result);
                } catch (IllegalStateException e) {
                    System.err.println("  Cannot play: " + e.getMessage());
                }
            }
        }

        System.out.println("\nDone.");
    }
}
