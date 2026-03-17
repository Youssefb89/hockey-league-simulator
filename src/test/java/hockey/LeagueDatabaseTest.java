package hockey;

import hockey.db.LeagueDatabase;
import hockey.model.Player;
import hockey.model.Position;
import hockey.model.Team;
import org.junit.jupiter.api.*;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link LeagueDatabase}.
 */
@DisplayName("LeagueDatabase Tests")
class LeagueDatabaseTest {

    private LeagueDatabase db;
    private Team teamA;
    private Team teamB;

    @BeforeEach
    void setUp() {
        db    = new LeagueDatabase();
        teamA = TeamTest.buildValidTeam("Team A");
        teamB = TeamTest.buildValidTeam("Team B");
    }

    // ── addTeam ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("addTeam increases team count")
    void testAddTeamIncreaseCount() {
        db.addTeam(teamA);
        assertEquals(1, db.getTeamCount());
    }

    @Test
    @DisplayName("addTeam with null throws NullPointerException")
    void testAddTeamNull() {
        assertThrows(NullPointerException.class, () -> db.addTeam(null));
    }

    @Test
    @DisplayName("addTeam with duplicate name throws IllegalArgumentException")
    void testAddTeamDuplicate() {
        db.addTeam(teamA);
        Team dup = new Team("Team A");
        assertThrows(IllegalArgumentException.class, () -> db.addTeam(dup));
    }

    @Test
    @DisplayName("addTeam name lookup is case-insensitive")
    void testAddTeamCaseInsensitiveDuplicate() {
        db.addTeam(teamA);
        Team dup = new Team("TEAM A");
        assertThrows(IllegalArgumentException.class, () -> db.addTeam(dup));
    }

    // ── getTeam ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getTeam returns team when found")
    void testGetTeamFound() {
        db.addTeam(teamA);
        assertTrue(db.getTeam("Team A").isPresent());
    }

    @Test
    @DisplayName("getTeam is case-insensitive")
    void testGetTeamCaseInsensitive() {
        db.addTeam(teamA);
        assertTrue(db.getTeam("team a").isPresent());
        assertTrue(db.getTeam("TEAM A").isPresent());
    }

    @Test
    @DisplayName("getTeam returns empty Optional when not found")
    void testGetTeamNotFound() {
        assertTrue(db.getTeam("Nobody").isEmpty());
    }

    // ── removeTeam ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("removeTeam removes the team and decreases count")
    void testRemoveTeam() {
        db.addTeam(teamA);
        assertTrue(db.removeTeam("Team A"));
        assertEquals(0, db.getTeamCount());
    }

    @Test
    @DisplayName("removeTeam returns false when team not found")
    void testRemoveTeamNotFound() {
        assertFalse(db.removeTeam("Nobody"));
    }

    // ── getAllTeams ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("getAllTeams returns all registered teams")
    void testGetAllTeams() {
        db.addTeam(teamA);
        db.addTeam(teamB);
        assertEquals(2, db.getAllTeams().size());
    }

    @Test
    @DisplayName("getAllTeams returns unmodifiable list")
    void testGetAllTeamsUnmodifiable() {
        db.addTeam(teamA);
        assertThrows(UnsupportedOperationException.class,
                () -> db.getAllTeams().add(teamB));
    }

    // ── addPlayer ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("addPlayer delegates to the correct team")
    void testAddPlayerToTeam() {
        db.addTeam(teamA);
        Player extra = new Player("Extra", Position.C, 99, 70);
        db.addPlayer("Team A", extra);
        assertTrue(teamA.findByNumber(99).isPresent());
    }

    @Test
    @DisplayName("addPlayer throws when team not found")
    void testAddPlayerTeamNotFound() {
        assertThrows(NoSuchElementException.class,
                () -> db.addPlayer("Nobody", new Player("P", Position.C, 99, 70)));
    }

    // ── removePlayer ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("removePlayer delegates to the correct team")
    void testRemovePlayer() {
        db.addTeam(teamA);
        assertTrue(db.removePlayer("Team A", 10));
        assertTrue(teamA.findByNumber(10).isEmpty());
    }

    @Test
    @DisplayName("removePlayer throws when team not found")
    void testRemovePlayerTeamNotFound() {
        assertThrows(NoSuchElementException.class,
                () -> db.removePlayer("Nobody", 10));
    }

    // ── updatePlayerRating ────────────────────────────────────────────────────

    @Test
    @DisplayName("updatePlayerRating updates the player on the correct team")
    void testUpdatePlayerRating() {
        db.addTeam(teamA);
        assertTrue(db.updatePlayerRating("Team A", 10, 99));
        assertEquals(99, teamA.findByNumber(10).get().getRating());
    }

    @Test
    @DisplayName("updatePlayerRating throws when team not found")
    void testUpdateRatingTeamNotFound() {
        assertThrows(NoSuchElementException.class,
                () -> db.updatePlayerRating("Nobody", 10, 80));
    }

    @Test
    @DisplayName("updatePlayerRating returns false when player not found on team")
    void testUpdateRatingPlayerNotFound() {
        db.addTeam(teamA);
        assertFalse(db.updatePlayerRating("Team A", 99, 80));
    }
}
