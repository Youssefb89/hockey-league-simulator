package hockey;

import hockey.db.LeagueDatabase;
import hockey.game.GameEngine;
import hockey.io.RosterLoader;
import hockey.model.*;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Top-level facade for the Hockey League Simulator.
 *
 * <p>Provides the high-level API used by the UI or tests:
 * <ul>
 *   <li>Load rosters from CSV</li>
 *   <li>Add / remove / edit players</li>
 *   <li>Play a game between two teams</li>
 * </ul>
 */
public class HockeyLeague {

    private final LeagueDatabase db;
    private final RosterLoader   loader;
    private final GameEngine     gameEngine;

    public HockeyLeague() {
        this.db         = new LeagueDatabase();
        this.loader     = new RosterLoader();
        this.gameEngine = new GameEngine();
    }

    /** Constructor that accepts a seeded GameEngine (useful in tests). */
    public HockeyLeague(long gameSeed) {
        this.db         = new LeagueDatabase();
        this.loader     = new RosterLoader();
        this.gameEngine = new GameEngine(gameSeed);
    }

    // ── Loading ──────────────────────────────────────────────────────────────

    /**
     * Loads a team roster from a CSV file on the filesystem and registers it.
     *
     * @param teamName  display name of the team
     * @param csvPath   path to the CSV file
     * @throws IOException on file errors
     */
    public void loadTeamFromFile(String teamName, String csvPath) throws IOException {
        Team team = loader.loadFromFile(teamName, csvPath);
        db.addTeam(team);
    }

    /**
     * Loads a team roster from a CSV string and registers it.
     * Primarily used in tests.
     *
     * @param teamName   display name of the team
     * @param csvContent CSV content as a string
     * @throws IOException on parse errors
     */
    public void loadTeamFromString(String teamName, String csvContent) throws IOException {
        Team team = loader.loadFromString(teamName, csvContent);
        db.addTeam(team);
    }

    // ── Query ────────────────────────────────────────────────────────────────

    public List<Team> getAllTeams()                      { return db.getAllTeams(); }
    public Optional<Team> getTeam(String name)           { return db.getTeam(name); }
    public int getTeamCount()                            { return db.getTeamCount(); }

    // ── Player CRUD ──────────────────────────────────────────────────────────

    /**
     * Adds a player to the specified team.
     */
    public void addPlayer(String teamName, Player player) {
        db.addPlayer(teamName, player);
    }

    /**
     * Removes a player from a team by jersey number.
     *
     * @return true if removed, false if not found
     */
    public boolean removePlayer(String teamName, int jerseyNumber) {
        return db.removePlayer(teamName, jerseyNumber);
    }

    /**
     * Updates a player's rating.
     *
     * @return true if the player was found and updated
     */
    public boolean updatePlayerRating(String teamName, int jerseyNumber, int newRating) {
        return db.updatePlayerRating(teamName, jerseyNumber, newRating);
    }

    // ── Game ─────────────────────────────────────────────────────────────────

    /**
     * Plays a game between two registered teams.
     *
     * @param homeTeamName  name of the home team
     * @param awayTeamName  name of the away team
     * @return game result
     * @throws java.util.NoSuchElementException if either team is not found
     * @throws IllegalStateException if either team has an invalid roster
     */
    public GameResult playGame(String homeTeamName, String awayTeamName) {
        Team home = db.getTeam(homeTeamName)
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Team not found: " + homeTeamName));
        Team away = db.getTeam(awayTeamName)
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Team not found: " + awayTeamName));
        return gameEngine.playGame(home, away);
    }
}
