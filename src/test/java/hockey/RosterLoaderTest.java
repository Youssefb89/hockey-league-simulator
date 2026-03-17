package hockey;

import hockey.io.RosterLoader;
import hockey.model.Position;
import hockey.model.Team;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link RosterLoader}.
 */
@DisplayName("RosterLoader Tests")
class RosterLoaderTest {

    private RosterLoader loader;

    /** Minimal valid CSV (header + 20 players). */
    private static final String VALID_CSV =
            "name,position,number,rating\n" +
            "C1,C,10,90\nC2,C,11,85\nC3,C,12,80\nC4,C,13,75\n" +
            "RW1,RW,20,88\nRW2,RW,21,83\nRW3,RW,22,78\nRW4,RW,23,73\n" +
            "LW1,LW,30,86\nLW2,LW,31,81\nLW3,LW,32,76\nLW4,LW,33,71\n" +
            "D1,D,40,87\nD2,D,41,82\nD3,D,42,77\nD4,D,43,72\nD5,D,44,79\nD6,D,45,84\n" +
            "G1,G,50,91\nG2,G,51,86\n";

    @BeforeEach
    void setUp() {
        loader = new RosterLoader();
    }

    // ── loadFromString ───────────────────────────────────────────────────────

    @Test
    @DisplayName("loadFromString creates team with 20 players")
    void testLoadFromStringPlayerCount() throws IOException {
        Team team = loader.loadFromString("Test", VALID_CSV);
        assertEquals(20, team.getRoster().size());
    }

    @Test
    @DisplayName("loadFromString produces a valid roster")
    void testLoadFromStringValidRoster() throws IOException {
        Team team = loader.loadFromString("Test", VALID_CSV);
        assertTrue(team.isRosterValid());
    }

    @Test
    @DisplayName("loadFromString correctly parses positions")
    void testLoadFromStringPositions() throws IOException {
        Team team = loader.loadFromString("Test", VALID_CSV);
        assertEquals(4, team.getPlayersByPosition(Position.C).size());
        assertEquals(4, team.getPlayersByPosition(Position.RW).size());
        assertEquals(4, team.getPlayersByPosition(Position.LW).size());
        assertEquals(6, team.getPlayersByPosition(Position.D).size());
        assertEquals(2, team.getPlayersByPosition(Position.G).size());
    }

    @Test
    @DisplayName("loadFromString correctly parses player name, number, and rating")
    void testLoadFromStringPlayerFields() throws IOException {
        Team team = loader.loadFromString("Test", VALID_CSV);
        var opt = team.findByNumber(10);
        assertTrue(opt.isPresent());
        assertEquals("C1", opt.get().getName());
        assertEquals(Position.C, opt.get().getPosition());
        assertEquals(90, opt.get().getRating());
    }

    @Test
    @DisplayName("loadFromString ignores blank lines")
    void testLoadFromStringIgnoresBlanks() throws IOException {
        String csvWithBlanks = VALID_CSV + "\n\n\n";
        Team team = loader.loadFromString("Test", csvWithBlanks);
        assertEquals(20, team.getRoster().size());
    }

    @Test
    @DisplayName("loadFromString with empty CSV throws IOException")
    void testLoadFromStringEmpty() {
        assertThrows(IOException.class, () -> loader.loadFromString("Test", ""));
    }

    @Test
    @DisplayName("loadFromString with bad position abbreviation throws IOException")
    void testLoadFromStringBadPosition() {
        String badCsv = "name,position,number,rating\nBad Player,X,10,80\n";
        assertThrows(IOException.class, () -> loader.loadFromString("Test", badCsv));
    }

    @Test
    @DisplayName("loadFromString with too few columns throws IOException")
    void testLoadFromStringTooFewColumns() {
        String badCsv = "name,position,number,rating\nBad Player,C\n";
        assertThrows(IOException.class, () -> loader.loadFromString("Test", badCsv));
    }

    @Test
    @DisplayName("loadFromString with non-numeric number throws IOException")
    void testLoadFromStringNonNumericNumber() {
        String badCsv = "name,position,number,rating\nBad Player,C,ABC,80\n";
        assertThrows(IOException.class, () -> loader.loadFromString("Test", badCsv));
    }

    @Test
    @DisplayName("loadFromString with non-numeric rating throws IOException")
    void testLoadFromStringNonNumericRating() {
        String badCsv = "name,position,number,rating\nBad Player,C,10,HIGH\n";
        assertThrows(IOException.class, () -> loader.loadFromString("Test", badCsv));
    }

    // ── loadFromFile ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("loadFromFile reads a real temp file correctly")
    void testLoadFromFile(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("team.csv");
        Files.writeString(file, VALID_CSV);
        Team team = loader.loadFromFile("FileTeam", file.toString());
        assertEquals(20, team.getRoster().size());
        assertTrue(team.isRosterValid());
    }

    @Test
    @DisplayName("loadFromFile throws IOException for missing file")
    void testLoadFromFileMissing() {
        assertThrows(IOException.class,
                () -> loader.loadFromFile("Team", "/nonexistent/path/team.csv"));
    }

    // ── loadFromResource ─────────────────────────────────────────────────────

    @Test
    @DisplayName("loadFromResource throws FileNotFoundException for missing resource")
    void testLoadFromResourceMissing() {
        assertThrows(IOException.class,
                () -> loader.loadFromResource("Team", "/no_such_file.csv"));
    }
}
