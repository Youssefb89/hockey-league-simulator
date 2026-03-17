package hockey.db;

import hockey.model.Player;
import hockey.model.Team;

import java.util.*;

/**
 * Simple in-memory "database" that stores all teams in the league.
 *
 * <p>This class acts as the central data store for the Hockey League Simulator.
 * It provides CRUD operations for teams and delegates player-level operations
 * to the appropriate {@link Team} instance.
 */
public class LeagueDatabase {

    private final Map<String, Team> teams;

    public LeagueDatabase() {
        this.teams = new LinkedHashMap<>();
    }

    // ── Team operations ──────────────────────────────────────────────────────

    /**
     * Registers a team in the database.
     *
     * @param team  team to register
     * @throws IllegalArgumentException if a team with the same name already exists
     */
    public void addTeam(Team team) {
        Objects.requireNonNull(team, "Team must not be null.");
        String key = normalise(team.getName());
        if (teams.containsKey(key)) {
            throw new IllegalArgumentException("Team already registered: " + team.getName());
        }
        teams.put(key, team);
    }

    /**
     * Removes a team from the database.
     *
     * @param teamName  team name (case-insensitive)
     * @return true if removed, false if not found
     */
    public boolean removeTeam(String teamName) {
        return teams.remove(normalise(teamName)) != null;
    }

    /**
     * Retrieves a team by name (case-insensitive).
     *
     * @param teamName  team name
     * @return Optional containing the team if found
     */
    public Optional<Team> getTeam(String teamName) {
        return Optional.ofNullable(teams.get(normalise(teamName)));
    }

    /**
     * Returns an unmodifiable list of all teams.
     */
    public List<Team> getAllTeams() {
        return Collections.unmodifiableList(new ArrayList<>(teams.values()));
    }

    /**
     * Returns the number of teams in the database.
     */
    public int getTeamCount() {
        return teams.size();
    }

    // ── Player operations (delegated to Team) ────────────────────────────────

    /**
     * Adds a player to a specific team.
     *
     * @param teamName  team name
     * @param player    player to add
     * @throws NoSuchElementException if the team is not found
     */
    public void addPlayer(String teamName, Player player) {
        Team team = requireTeam(teamName);
        team.addPlayer(player);
    }

    /**
     * Removes a player from a specific team by jersey number.
     *
     * @param teamName      team name
     * @param jerseyNumber  jersey number to remove
     * @return true if removed
     * @throws NoSuchElementException if the team is not found
     */
    public boolean removePlayer(String teamName, int jerseyNumber) {
        return requireTeam(teamName).removePlayer(jerseyNumber);
    }

    /**
     * Updates the rating of a player on a specific team.
     *
     * @param teamName      team name
     * @param jerseyNumber  jersey number
     * @param newRating     new rating (1–99)
     * @return true if the player was found and updated
     * @throws NoSuchElementException if the team is not found
     */
    public boolean updatePlayerRating(String teamName, int jerseyNumber, int newRating) {
        return requireTeam(teamName).updatePlayerRating(jerseyNumber, newRating);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private String normalise(String name) {
        return name == null ? "" : name.trim().toLowerCase();
    }

    private Team requireTeam(String teamName) {
        return getTeam(teamName).orElseThrow(() ->
                new NoSuchElementException("Team not found: " + teamName));
    }
}
