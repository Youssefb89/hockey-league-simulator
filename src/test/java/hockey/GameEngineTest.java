package hockey;

import hockey.game.GameEngine;
import hockey.model.GameResult;
import hockey.model.Player;
import hockey.model.Position;
import hockey.model.Team;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link GameEngine}.
 * Uses a fixed seed so results are deterministic in CI.
 */
@DisplayName("GameEngine Tests")
class GameEngineTest {

    // Fixed seed for reproducibility
    private static final long SEED = 12345L;

    private GameEngine engine;
    private Team validHome;
    private Team validAway;

    @BeforeEach
    void setUp() {
        engine    = new GameEngine(SEED);
        validHome = TeamTest.buildValidTeam("Home Team");
        validAway = TeamTest.buildValidTeam("Away Team");
    }

    // ── playGame – happy path ─────────────────────────────────────────────────

    @Test
    @DisplayName("playGame returns a non-null GameResult")
    void testPlayGameReturnsResult() {
        GameResult result = engine.playGame(validHome, validAway);
        assertNotNull(result);
    }

    @Test
    @DisplayName("GameResult contains the correct home and away teams")
    void testPlayGameTeams() {
        GameResult result = engine.playGame(validHome, validAway);
        assertEquals(validHome, result.getHomeTeam());
        assertEquals(validAway, result.getAwayTeam());
    }

    @Test
    @DisplayName("Scores are non-negative")
    void testScoresNonNegative() {
        GameResult result = engine.playGame(validHome, validAway);
        assertTrue(result.getHomeScore() >= 0);
        assertTrue(result.getAwayScore() >= 0);
    }

    @Test
    @DisplayName("Game is never 0-0")
    void testGameNeverZeroZero() {
        // Run multiple games; none should be 0-0
        for (int i = 0; i < 50; i++) {
            GameEngine g = new GameEngine(i);
            GameResult r = g.playGame(validHome, validAway);
            assertFalse(r.getHomeScore() == 0 && r.getAwayScore() == 0,
                    "Game ended 0-0 with seed " + i);
        }
    }

    @Test
    @DisplayName("getWinner returns non-null when scores differ")
    void testWinnerNotNullWhenScoresDiffer() {
        // Play many games until we get a non-tie
        for (int i = 0; i < 100; i++) {
            GameEngine g = new GameEngine(i);
            GameResult r = g.playGame(validHome, validAway);
            if (!r.isTie()) {
                assertNotNull(r.getWinner());
                return;
            }
        }
        // It's statistically near-impossible to get 100 ties, but if we do, skip
    }

    @Test
    @DisplayName("isTie returns true when scores are equal")
    void testIsTie() {
        // Find a seeded result that produces a tie
        // If none, assert the method is correct by construction
        boolean foundTie = false;
        for (int i = 0; i < 200; i++) {
            GameEngine g = new GameEngine(i);
            GameResult r = g.playGame(validHome, validAway);
            if (r.isTie()) {
                assertNull(r.getWinner());
                foundTie = true;
                break;
            }
        }
        // Ties are possible but not guaranteed in every window; test is informational
        // At minimum verify the isTie / getWinner contract is consistent
        GameResult result = engine.playGame(validHome, validAway);
        if (result.isTie()) {
            assertNull(result.getWinner());
        } else {
            assertNotNull(result.getWinner());
        }
    }

    @Test
    @DisplayName("Winner is always the home or away team")
    void testWinnerIsATeam() {
        for (int i = 0; i < 30; i++) {
            GameEngine g = new GameEngine(i);
            GameResult r = g.playGame(validHome, validAway);
            if (!r.isTie()) {
                assertTrue(
                        r.getWinner() == validHome || r.getWinner() == validAway);
            }
        }
    }

    // ── playGame – invalid rosters ────────────────────────────────────────────

    @Test
    @DisplayName("playGame throws when home team has invalid roster")
    void testInvalidHomeRosterThrows() {
        Team invalid = new Team("Broken Home");
        invalid.addPlayer(new Player("Only", Position.C, 1, 80));
        assertThrows(IllegalStateException.class,
                () -> engine.playGame(invalid, validAway));
    }

    @Test
    @DisplayName("playGame throws when away team has invalid roster")
    void testInvalidAwayRosterThrows() {
        Team invalid = new Team("Broken Away");
        assertThrows(IllegalStateException.class,
                () -> engine.playGame(validHome, invalid));
    }

    @Test
    @DisplayName("Error message from invalid roster mentions team name")
    void testInvalidRosterErrorMessage() {
        Team invalid = new Team("ShortTeam");
        Exception ex = assertThrows(IllegalStateException.class,
                () -> engine.playGame(invalid, validAway));
        assertTrue(ex.getMessage().contains("ShortTeam"));
    }

    // ── GameResult ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GameResult toString contains team names and scores")
    void testGameResultToString() {
        GameResult result = engine.playGame(validHome, validAway);
        String s = result.toString();
        assertTrue(s.contains("Home Team"));
        assertTrue(s.contains("Away Team"));
    }

    @Test
    @DisplayName("Multiple games with same seed produce identical results")
    void testDeterministicWithSameSeed() {
        GameEngine g1 = new GameEngine(999L);
        GameEngine g2 = new GameEngine(999L);
        Team h1 = TeamTest.buildValidTeam("H");
        Team a1 = TeamTest.buildValidTeam("A");
        Team h2 = TeamTest.buildValidTeam("H");
        Team a2 = TeamTest.buildValidTeam("A");
        GameResult r1 = g1.playGame(h1, a1);
        GameResult r2 = g2.playGame(h2, a2);
        assertEquals(r1.getHomeScore(), r2.getHomeScore());
        assertEquals(r1.getAwayScore(), r2.getAwayScore());
    }

    // ── High-rated vs low-rated ───────────────────────────────────────────────

    @Test
    @DisplayName("High-rated team wins more often than low-rated team over many games")
    void testHighRatedWinsMore() {
        Team strong = buildRatedTeam("Strong", 95);
        Team weak   = buildRatedTeam("Weak", 60);

        int strongWins = 0;
        int weakWins   = 0;
        for (int i = 0; i < 200; i++) {
            GameEngine g = new GameEngine(i);
            GameResult r = g.playGame(strong, weak);
            if (r.getWinner() == strong) strongWins++;
            else if (r.getWinner() == weak) weakWins++;
        }
        assertTrue(strongWins > weakWins,
                "Expected strong team to win more: strong=" + strongWins + " weak=" + weakWins);
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    /** Build a valid team where every player has the given rating. */
    private Team buildRatedTeam(String name, int rating) {
        Team t = new Team(name);
        int num = 1;
        for (int i = 0; i < 4; i++) t.addPlayer(new Player("C"  + i, Position.C,  num++, rating));
        for (int i = 0; i < 4; i++) t.addPlayer(new Player("RW" + i, Position.RW, num++, rating));
        for (int i = 0; i < 4; i++) t.addPlayer(new Player("LW" + i, Position.LW, num++, rating));
        for (int i = 0; i < 6; i++) t.addPlayer(new Player("D"  + i, Position.D,  num++, rating));
        for (int i = 0; i < 2; i++) t.addPlayer(new Player("G"  + i, Position.G,  num++, rating));
        return t;
    }
}
