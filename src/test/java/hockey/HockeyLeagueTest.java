package hockey;

import hockey.model.GameResult;
import hockey.model.Player;
import hockey.model.Position;
import hockey.model.Team;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for {@link HockeyLeague}.
 * Exercises the complete stack: load → manage → play.
 */
@DisplayName("HockeyLeague Integration Tests")
class HockeyLeagueTest {

    /** Minimal valid CSV shared across tests. */
    static final String BRUINS_CSV =
            "name,position,number,rating\n" +
            "Patrice Bergeron,C,37,95\nDavid Krejci,C,46,87\n" +
            "Charlie Coyle,C,13,82\nTrent Frederic,C,11,78\n" +
            "David Pastrnak,RW,88,96\nCraig Smith,RW,9,80\n" +
            "Chris Wagner,RW,14,72\nJakub Lauko,RW,94,70\n" +
            "Brad Marchand,LW,63,93\nTaylor Hall,LW,71,85\n" +
            "Nick Foligno,LW,17,79\nTomas Nosek,LW,92,73\n" +
            "Charlie McAvoy,D,73,92\nMatt Grzelcyk,D,48,83\n" +
            "Mike Reilly,D,6,79\nDerek Forbort,D,28,80\n" +
            "Connor Clifton,D,75,74\nBrandon Carlo,D,25,82\n" +
            "Linus Ullmark,G,35,91\nJeremy Swayman,G,1,87\n";

    static final String LEAFS_CSV =
            "name,position,number,rating\n" +
            "Auston Matthews,C,34,97\nJohn Tavares,C,91,91\n" +
            "David Kampf,C,64,77\nPierre Engvall,C,47,78\n" +
            "Mitch Marner,RW,16,96\nWilliam Nylander,RW,88,90\n" +
            "Wayne Simmonds,RW,24,74\nJason Spezza,RW,19,75\n" +
            "Michael Bunting,LW,58,83\nOndrej Kase,LW,25,80\n" +
            "Ilya Mikheyev,LW,65,79\nNick Ritchie,LW,18,77\n" +
            "Morgan Rielly,D,44,88\nJake Muzzin,D,8,83\n" +
            "Justin Holl,D,3,79\nRasmus Sandin,D,38,80\n" +
            "T.J. Brodie,D,78,83\nTravis Dermott,D,23,78\n" +
            "Jack Campbell,G,36,90\nPetr Mrazek,G,35,82\n";

    private HockeyLeague league;

    @BeforeEach
    void setUp() throws IOException {
        league = new HockeyLeague(42L); // seeded for determinism
        league.loadTeamFromString("Boston Bruins", BRUINS_CSV);
        league.loadTeamFromString("Toronto Maple Leafs", LEAFS_CSV);
    }

    // ── Loading ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("loadTeamFromString registers teams in the league")
    void testTeamCount() {
        assertEquals(2, league.getTeamCount());
    }

    @Test
    @DisplayName("getTeam returns a known team")
    void testGetTeam() {
        assertTrue(league.getTeam("Boston Bruins").isPresent());
        assertTrue(league.getTeam("Toronto Maple Leafs").isPresent());
    }

    @Test
    @DisplayName("getAllTeams returns all loaded teams")
    void testGetAllTeams() {
        List<Team> teams = league.getAllTeams();
        assertEquals(2, teams.size());
    }

    @Test
    @DisplayName("Loaded teams have valid rosters")
    void testLoadedRostersAreValid() {
        league.getAllTeams().forEach(t ->
                assertTrue(t.isRosterValid(), t.getName() + " roster is invalid"));
    }

    @Test
    @DisplayName("loadTeamFromString with bad CSV throws IOException")
    void testLoadBadCsvThrows() {
        assertThrows(IOException.class,
                () -> league.loadTeamFromString("Bad", "name,pos,num,rat\nX,BADPOS,1,80\n"));
    }

    // ── Player CRUD ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("addPlayer adds player to the correct team")
    void testAddPlayer() {
        Player extra = new Player("Extra Skater", Position.C, 99, 70);
        league.addPlayer("Boston Bruins", extra);
        assertTrue(league.getTeam("Boston Bruins")
                .flatMap(t -> t.findByNumber(99)).isPresent());
    }

    @Test
    @DisplayName("addPlayer to unknown team throws NoSuchElementException")
    void testAddPlayerUnknownTeam() {
        Player p = new Player("X", Position.C, 99, 80);
        assertThrows(NoSuchElementException.class,
                () -> league.addPlayer("Unknown Team", p));
    }

    @Test
    @DisplayName("removePlayer returns true when player exists")
    void testRemovePlayerExists() {
        assertTrue(league.removePlayer("Boston Bruins", 37)); // Bergeron
    }

    @Test
    @DisplayName("removePlayer returns false when player does not exist")
    void testRemovePlayerNotExists() {
        assertFalse(league.removePlayer("Boston Bruins", 98));
    }

    @Test
    @DisplayName("removePlayer from unknown team throws NoSuchElementException")
    void testRemovePlayerUnknownTeam() {
        assertThrows(NoSuchElementException.class,
                () -> league.removePlayer("Unknown", 37));
    }

    @Test
    @DisplayName("updatePlayerRating returns true and updates rating")
    void testUpdatePlayerRating() {
        assertTrue(league.updatePlayerRating("Boston Bruins", 37, 99));
        int rating = league.getTeam("Boston Bruins")
                .flatMap(t -> t.findByNumber(37))
                .map(Player::getRating)
                .orElse(-1);
        assertEquals(99, rating);
    }

    @Test
    @DisplayName("updatePlayerRating returns false when player not found")
    void testUpdatePlayerRatingNotFound() {
        assertFalse(league.updatePlayerRating("Boston Bruins", 98, 80));
    }

    @Test
    @DisplayName("updatePlayerRating on unknown team throws NoSuchElementException")
    void testUpdateRatingUnknownTeam() {
        assertThrows(NoSuchElementException.class,
                () -> league.updatePlayerRating("Unknown", 37, 80));
    }

    // ── playGame ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("playGame returns a valid result between two loaded teams")
    void testPlayGame() {
        GameResult result = league.playGame("Boston Bruins", "Toronto Maple Leafs");
        assertNotNull(result);
        assertNotNull(result.getHomeTeam());
        assertNotNull(result.getAwayTeam());
        assertTrue(result.getHomeScore() >= 0);
        assertTrue(result.getAwayScore() >= 0);
    }

    @Test
    @DisplayName("playGame throws when home team name not found")
    void testPlayGameHomeNotFound() {
        assertThrows(NoSuchElementException.class,
                () -> league.playGame("Unknown", "Toronto Maple Leafs"));
    }

    @Test
    @DisplayName("playGame throws when away team name not found")
    void testPlayGameAwayNotFound() {
        assertThrows(NoSuchElementException.class,
                () -> league.playGame("Boston Bruins", "Unknown"));
    }

    @Test
    @DisplayName("playGame throws when roster is invalid (player removed)")
    void testPlayGameInvalidRoster() {
        // Remove Bergeron to break Boston's centre count
        league.removePlayer("Boston Bruins", 37);
        league.removePlayer("Boston Bruins", 46);

        assertThrows(IllegalStateException.class,
                () -> league.playGame("Boston Bruins", "Toronto Maple Leafs"));
    }

    @Test
    @DisplayName("Play 10 games – all produce non-negative scores")
    void testPlayManyGames() {
        for (int i = 0; i < 10; i++) {
            HockeyLeague g = new HockeyLeague(i);
            try {
                g.loadTeamFromString("Boston Bruins", BRUINS_CSV);
                g.loadTeamFromString("Toronto Maple Leafs", LEAFS_CSV);
                GameResult r = g.playGame("Boston Bruins", "Toronto Maple Leafs");
                assertTrue(r.getHomeScore() >= 0);
                assertTrue(r.getAwayScore() >= 0);
            } catch (IOException e) {
                fail("Unexpected IOException: " + e.getMessage());
            }
        }
    }
}
