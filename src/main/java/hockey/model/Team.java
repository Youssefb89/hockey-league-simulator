package hockey.model;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Represents an NHL team with a managed roster.
 *
 * <p>A valid roster for game-play requires exactly:
 * <ul>
 *   <li>4 Centres (C)</li>
 *   <li>4 Right Wingers (RW)</li>
 *   <li>4 Left Wingers (LW)</li>
 *   <li>6 Defencemen (D)</li>
 *   <li>2 Goaltenders (G)</li>
 * </ul>
 * Total = 20 players.
 */
public class Team {

    // Required counts per position for a valid roster
    public static final Map<Position, Integer> REQUIRED_ROSTER;

    static {
        Map<Position, Integer> m = new EnumMap<>(Position.class);
        m.put(Position.C,  4);
        m.put(Position.RW, 4);
        m.put(Position.LW, 4);
        m.put(Position.D,  6);
        m.put(Position.G,  2);
        REQUIRED_ROSTER = Collections.unmodifiableMap(m);
    }

    private final String name;
    private final List<Player> roster;

    public Team(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Team name must not be blank.");
        }
        this.name   = name.trim();
        this.roster = new ArrayList<>();
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String getName() { return name; }

    /** Returns an unmodifiable view of the roster. */
    public List<Player> getRoster() { return Collections.unmodifiableList(roster); }

    // ── Roster operations ────────────────────────────────────────────────────

    /**
     * Adds a player to the roster.
     *
     * @param player  player to add
     * @throws IllegalArgumentException if a player with the same jersey number already exists
     */
    public void addPlayer(Player player) {
        Objects.requireNonNull(player, "Player must not be null.");
        boolean duplicate = roster.stream()
                .anyMatch(p -> p.getNumber() == player.getNumber());
        if (duplicate) {
            throw new IllegalArgumentException(
                    "Jersey #" + player.getNumber() + " is already taken on " + name + ".");
        }
        roster.add(player);
    }

    /**
     * Removes a player by jersey number.
     *
     * @param jerseyNumber  the jersey number to remove
     * @return true if a player was removed, false if not found
     */
    public boolean removePlayer(int jerseyNumber) {
        return roster.removeIf(p -> p.getNumber() == jerseyNumber);
    }

    /**
     * Removes a player by name (case-insensitive, first match).
     *
     * @param name  player name to remove
     * @return true if a player was removed, false if not found
     */
    public boolean removePlayerByName(String name) {
        return roster.removeIf(p -> p.getName().equalsIgnoreCase(name));
    }

    /**
     * Finds a player by jersey number.
     *
     * @param jerseyNumber jersey number
     * @return Optional containing the player if found
     */
    public Optional<Player> findByNumber(int jerseyNumber) {
        return roster.stream().filter(p -> p.getNumber() == jerseyNumber).findFirst();
    }

    /**
     * Finds a player by name (case-insensitive).
     *
     * @param name player name
     * @return Optional containing the player if found
     */
    public Optional<Player> findByName(String name) {
        return roster.stream()
                .filter(p -> p.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    /**
     * Updates the rating of a player identified by jersey number.
     *
     * @param jerseyNumber  jersey number
     * @param newRating     new rating (1–99)
     * @return true if the player was found and updated
     */
    public boolean updatePlayerRating(int jerseyNumber, int newRating) {
        Optional<Player> opt = findByNumber(jerseyNumber);
        opt.ifPresent(p -> p.setRating(newRating));
        return opt.isPresent();
    }

    /**
     * Returns the players for a specific position.
     *
     * @param position  the position to filter by
     * @return list of players at that position
     */
    public List<Player> getPlayersByPosition(Position position) {
        return roster.stream()
                .filter(p -> p.getPosition() == position)
                .collect(Collectors.toList());
    }

    /**
     * Validates whether the roster meets the requirements to play a game.
     *
     * @return true if the roster is valid
     */
    public boolean isRosterValid() {
        for (Map.Entry<Position, Integer> entry : REQUIRED_ROSTER.entrySet()) {
            long count = roster.stream()
                    .filter(p -> p.getPosition() == entry.getKey())
                    .count();
            if (count != entry.getValue()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns a human-readable validation message listing any roster deficiencies.
     *
     * @return empty string if valid, otherwise a description of problems
     */
    public String getRosterValidationMessage() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Position, Integer> entry : REQUIRED_ROSTER.entrySet()) {
            long count = roster.stream()
                    .filter(p -> p.getPosition() == entry.getKey())
                    .count();
            if (count != entry.getValue()) {
                sb.append(String.format("  %s: has %d, needs %d%n",
                        entry.getKey().getDisplayName(), count, entry.getValue()));
            }
        }
        return sb.toString();
    }

    /**
     * Calculates the average rating of all players on the roster.
     *
     * @return average rating, or 0 if roster is empty
     */
    public double getAverageRating() {
        if (roster.isEmpty()) return 0.0;
        return roster.stream()
                .mapToInt(Player::getRating)
                .average()
                .orElse(0.0);
    }

    /**
     * Calculates the average rating for a specific position group.
     *
     * @param position  position to average
     * @return average rating for that position, or 0 if no players
     */
    public double getAverageRatingByPosition(Position position) {
        List<Player> group = getPlayersByPosition(position);
        if (group.isEmpty()) return 0.0;
        return group.stream()
                .mapToInt(Player::getRating)
                .average()
                .orElse(0.0);
    }

    // ── Object overrides ─────────────────────────────────────────────────────

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(name).append(" ===\n");
        for (Position pos : Position.values()) {
            List<Player> group = getPlayersByPosition(pos);
            if (!group.isEmpty()) {
                sb.append("-- ").append(pos.getDisplayName()).append("s --\n");
                group.forEach(p -> sb.append("  ").append(p).append("\n"));
            }
        }
        sb.append(String.format("Avg Rating: %.1f%n", getAverageRating()));
        return sb.toString();
    }
}
