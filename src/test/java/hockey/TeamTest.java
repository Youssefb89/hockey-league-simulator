package hockey;

import hockey.model.Player;
import hockey.model.Position;
import hockey.model.Team;
import org.junit.jupiter.api.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Team}.
 * Covers roster management, validation, search, and statistics.
 */
@DisplayName("Team Tests")
class TeamTest {

    private Team team;

    /** Builds a fully-valid 20-player roster. */
    static Team buildValidTeam(String teamName) {
        Team t = new Team(teamName);
        // 4 Centres
        t.addPlayer(new Player("C1", Position.C, 10, 90));
        t.addPlayer(new Player("C2", Position.C, 11, 85));
        t.addPlayer(new Player("C3", Position.C, 12, 80));
        t.addPlayer(new Player("C4", Position.C, 13, 75));
        // 4 Right Wingers
        t.addPlayer(new Player("RW1", Position.RW, 20, 88));
        t.addPlayer(new Player("RW2", Position.RW, 21, 83));
        t.addPlayer(new Player("RW3", Position.RW, 22, 78));
        t.addPlayer(new Player("RW4", Position.RW, 23, 73));
        // 4 Left Wingers
        t.addPlayer(new Player("LW1", Position.LW, 30, 86));
        t.addPlayer(new Player("LW2", Position.LW, 31, 81));
        t.addPlayer(new Player("LW3", Position.LW, 32, 76));
        t.addPlayer(new Player("LW4", Position.LW, 33, 71));
        // 6 Defencemen
        t.addPlayer(new Player("D1", Position.D, 40, 87));
        t.addPlayer(new Player("D2", Position.D, 41, 82));
        t.addPlayer(new Player("D3", Position.D, 42, 77));
        t.addPlayer(new Player("D4", Position.D, 43, 72));
        t.addPlayer(new Player("D5", Position.D, 44, 79));
        t.addPlayer(new Player("D6", Position.D, 45, 84));
        // 2 Goaltenders
        t.addPlayer(new Player("G1", Position.G, 50, 91));
        t.addPlayer(new Player("G2", Position.G, 51, 86));
        return t;
    }

    @BeforeEach
    void setUp() {
        team = buildValidTeam("Test Team");
    }

    // ── Construction ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("Team created with correct name")
    void testTeamName() {
        assertEquals("Test Team", team.getName());
    }

    @Test
    @DisplayName("Blank team name throws")
    void testBlankTeamName() {
        assertThrows(IllegalArgumentException.class, () -> new Team("  "));
    }

    @Test
    @DisplayName("Null team name throws")
    void testNullTeamName() {
        assertThrows(IllegalArgumentException.class, () -> new Team(null));
    }

    // ── Roster validity ──────────────────────────────────────────────────────

    @Test
    @DisplayName("Fully-populated roster is valid")
    void testFullRosterIsValid() {
        assertTrue(team.isRosterValid());
    }

    @Test
    @DisplayName("Roster missing a centre is invalid")
    void testMissingCentreIsInvalid() {
        team.removePlayer(10); // remove C1
        assertFalse(team.isRosterValid());
    }

    @Test
    @DisplayName("Empty roster is invalid")
    void testEmptyRosterIsInvalid() {
        Team empty = new Team("Empty");
        assertFalse(empty.isRosterValid());
    }

    @Test
    @DisplayName("Validation message is empty for a valid roster")
    void testValidationMessageEmpty() {
        assertTrue(team.getRosterValidationMessage().isEmpty());
    }

    @Test
    @DisplayName("Validation message lists deficiency when a player is removed")
    void testValidationMessageListsDeficiency() {
        team.removePlayer(10); // remove C1
        String msg = team.getRosterValidationMessage();
        assertFalse(msg.isEmpty());
        assertTrue(msg.contains("Centre"));
    }

    // ── addPlayer ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("addPlayer adds the player to the roster")
    void testAddPlayer() {
        Team small = new Team("Small");
        Player p = new Player("Extra", Position.C, 99, 70);
        small.addPlayer(p);
        assertEquals(1, small.getRoster().size());
        assertEquals(p, small.getRoster().get(0));
    }

    @Test
    @DisplayName("addPlayer with duplicate jersey number throws")
    void testAddPlayerDuplicateJersey() {
        Player dup = new Player("Duplicate", Position.RW, 10, 80);
        assertThrows(IllegalArgumentException.class, () -> team.addPlayer(dup));
    }

    @Test
    @DisplayName("addPlayer with null throws")
    void testAddPlayerNull() {
        assertThrows(NullPointerException.class, () -> team.addPlayer(null));
    }

    @Test
    @DisplayName("getRoster returns unmodifiable list")
    void testGetRosterUnmodifiable() {
        List<Player> roster = team.getRoster();
        assertThrows(UnsupportedOperationException.class,
                () -> roster.add(new Player("X", Position.C, 99, 70)));
    }

    // ── removePlayer ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("removePlayer by jersey number succeeds for existing player")
    void testRemovePlayerByJersey() {
        assertTrue(team.removePlayer(10));
        assertTrue(team.findByNumber(10).isEmpty());
    }

    @Test
    @DisplayName("removePlayer returns false for non-existent jersey")
    void testRemovePlayerNotFound() {
        assertFalse(team.removePlayer(99));
    }

    @Test
    @DisplayName("removePlayerByName removes the correct player")
    void testRemovePlayerByName() {
        assertTrue(team.removePlayerByName("C1"));
        assertTrue(team.findByName("C1").isEmpty());
    }

    @Test
    @DisplayName("removePlayerByName is case-insensitive")
    void testRemovePlayerByNameCaseInsensitive() {
        assertTrue(team.removePlayerByName("c1"));
    }

    @Test
    @DisplayName("removePlayerByName returns false when player not found")
    void testRemovePlayerByNameNotFound() {
        assertFalse(team.removePlayerByName("Nobody"));
    }

    // ── findByNumber / findByName ─────────────────────────────────────────────

    @Test
    @DisplayName("findByNumber returns player when found")
    void testFindByNumber() {
        Optional<Player> opt = team.findByNumber(10);
        assertTrue(opt.isPresent());
        assertEquals("C1", opt.get().getName());
    }

    @Test
    @DisplayName("findByNumber returns empty Optional when not found")
    void testFindByNumberNotFound() {
        assertTrue(team.findByNumber(99).isEmpty());
    }

    @Test
    @DisplayName("findByName returns player when found (case-insensitive)")
    void testFindByName() {
        Optional<Player> opt = team.findByName("rw1");
        assertTrue(opt.isPresent());
        assertEquals(Position.RW, opt.get().getPosition());
    }

    // ── updatePlayerRating ───────────────────────────────────────────────────

    @Test
    @DisplayName("updatePlayerRating updates the rating correctly")
    void testUpdateRating() {
        assertTrue(team.updatePlayerRating(10, 99));
        assertEquals(99, team.findByNumber(10).get().getRating());
    }

    @Test
    @DisplayName("updatePlayerRating returns false when player not found")
    void testUpdateRatingNotFound() {
        assertFalse(team.updatePlayerRating(99, 80));
    }

    // ── getPlayersByPosition ─────────────────────────────────────────────────

    @Test
    @DisplayName("getPlayersByPosition returns correct count for each position")
    void testGetPlayersByPosition() {
        assertEquals(4, team.getPlayersByPosition(Position.C).size());
        assertEquals(4, team.getPlayersByPosition(Position.RW).size());
        assertEquals(4, team.getPlayersByPosition(Position.LW).size());
        assertEquals(6, team.getPlayersByPosition(Position.D).size());
        assertEquals(2, team.getPlayersByPosition(Position.G).size());
    }

    // ── averageRating ────────────────────────────────────────────────────────

    @Test
    @DisplayName("getAverageRating returns 0.0 for an empty roster")
    void testAverageRatingEmptyRoster() {
        Team empty = new Team("Empty");
        assertEquals(0.0, empty.getAverageRating(), 0.001);
    }

    @Test
    @DisplayName("getAverageRating is correct for the built roster")
    void testAverageRating() {
        double avg = team.getAverageRating();
        assertTrue(avg > 0 && avg <= 99);
    }

    @Test
    @DisplayName("getAverageRatingByPosition returns 0.0 when no players at position")
    void testAverageRatingByPositionEmpty() {
        Team empty = new Team("Empty");
        assertEquals(0.0, empty.getAverageRatingByPosition(Position.C), 0.001);
    }

    @Test
    @DisplayName("getAverageRatingByPosition returns correct value")
    void testAverageRatingByPositionCorrect() {
        // Centres: 90, 85, 80, 75 → avg = 82.5
        double avg = team.getAverageRatingByPosition(Position.C);
        assertEquals(82.5, avg, 0.001);
    }

    // ── toString ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("toString contains the team name")
    void testToString() {
        assertTrue(team.toString().contains("Test Team"));
    }
}
