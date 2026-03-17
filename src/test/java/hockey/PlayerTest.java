package hockey;

import hockey.model.Player;
import hockey.model.Position;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Player}.
 * Covers construction validation, setters, equality, and toString.
 */
@DisplayName("Player Tests")
class PlayerTest {

    private Player player;

    @BeforeEach
    void setUp() {
        player = new Player("Auston Matthews", Position.C, 34, 97);
    }

    // ── Construction ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("Valid player is created with correct field values")
    void testValidConstruction() {
        assertEquals("Auston Matthews", player.getName());
        assertEquals(Position.C, player.getPosition());
        assertEquals(34, player.getNumber());
        assertEquals(97, player.getRating());
    }

    @Test
    @DisplayName("Blank name throws IllegalArgumentException")
    void testBlankNameThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> new Player("  ", Position.C, 10, 80));
    }

    @Test
    @DisplayName("Null name throws IllegalArgumentException")
    void testNullNameThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> new Player(null, Position.C, 10, 80));
    }

    @Test
    @DisplayName("Null position throws NullPointerException")
    void testNullPositionThrows() {
        assertThrows(NullPointerException.class,
                () -> new Player("John", null, 10, 80));
    }

    @ParameterizedTest(name = "Jersey number {0} is invalid")
    @ValueSource(ints = {-1, 100, 200})
    @DisplayName("Invalid jersey numbers throw IllegalArgumentException")
    void testInvalidJerseyNumber(int number) {
        assertThrows(IllegalArgumentException.class,
                () -> new Player("John", Position.C, number, 80));
    }

    @ParameterizedTest(name = "Rating {0} is invalid")
    @ValueSource(ints = {0, 100, -5})
    @DisplayName("Invalid ratings throw IllegalArgumentException")
    void testInvalidRating(int rating) {
        assertThrows(IllegalArgumentException.class,
                () -> new Player("John", Position.C, 10, rating));
    }

    @Test
    @DisplayName("Jersey number 0 is valid (edge case)")
    void testJerseyZeroIsValid() {
        assertDoesNotThrow(() -> new Player("John", Position.G, 0, 80));
    }

    @Test
    @DisplayName("Jersey number 99 is valid (edge case)")
    void testJerseyNinetyNineIsValid() {
        assertDoesNotThrow(() -> new Player("Wayne", Position.C, 99, 99));
    }

    // ── Setters ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("setRating updates the rating")
    void testSetRating() {
        player.setRating(85);
        assertEquals(85, player.getRating());
    }

    @Test
    @DisplayName("setRating with invalid value throws")
    void testSetRatingInvalid() {
        assertThrows(IllegalArgumentException.class, () -> player.setRating(0));
        assertThrows(IllegalArgumentException.class, () -> player.setRating(100));
    }

    @Test
    @DisplayName("setName updates the name and trims whitespace")
    void testSetName() {
        player.setName("  Mitch Marner  ");
        assertEquals("Mitch Marner", player.getName());
    }

    @Test
    @DisplayName("setName with blank value throws")
    void testSetNameBlank() {
        assertThrows(IllegalArgumentException.class, () -> player.setName(""));
    }

    @Test
    @DisplayName("setPosition updates the position")
    void testSetPosition() {
        player.setPosition(Position.RW);
        assertEquals(Position.RW, player.getPosition());
    }

    @Test
    @DisplayName("setPosition with null throws")
    void testSetPositionNull() {
        assertThrows(NullPointerException.class, () -> player.setPosition(null));
    }

    @Test
    @DisplayName("setNumber updates the jersey number")
    void testSetNumber() {
        player.setNumber(16);
        assertEquals(16, player.getNumber());
    }

    @Test
    @DisplayName("setNumber with invalid value throws")
    void testSetNumberInvalid() {
        assertThrows(IllegalArgumentException.class, () -> player.setNumber(-1));
        assertThrows(IllegalArgumentException.class, () -> player.setNumber(100));
    }

    // ── Equality ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Players with same name and number are equal")
    void testEquality() {
        Player same = new Player("Auston Matthews", Position.C, 34, 90);
        assertEquals(player, same);
    }

    @Test
    @DisplayName("Players with different numbers are not equal")
    void testInequalityByNumber() {
        Player diff = new Player("Auston Matthews", Position.C, 16, 97);
        assertNotEquals(player, diff);
    }

    @Test
    @DisplayName("Player equals itself (reflexive)")
    void testSelfEquality() {
        assertEquals(player, player);
    }

    @Test
    @DisplayName("Player is not equal to null")
    void testNotEqualToNull() {
        assertNotEquals(null, player);
    }

    @Test
    @DisplayName("Player is not equal to a different type")
    void testNotEqualToDifferentType() {
        assertNotEquals("string", player);
    }

    @Test
    @DisplayName("Equal players have the same hashCode")
    void testHashCode() {
        Player same = new Player("Auston Matthews", Position.C, 34, 90);
        assertEquals(player.hashCode(), same.hashCode());
    }

    // ── toString ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("toString contains name, number, and rating")
    void testToString() {
        String s = player.toString();
        assertTrue(s.contains("Auston Matthews"));
        assertTrue(s.contains("34"));
        assertTrue(s.contains("97"));
    }
}
