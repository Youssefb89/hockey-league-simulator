package hockey;

import hockey.model.Position;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Position}.
 */
@DisplayName("Position Tests")
class PositionTest {

    @ParameterizedTest(name = "Abbreviation ''{0}'' maps to {1}")
    @CsvSource({"C,C", "RW,RW", "LW,LW", "D,D", "G,G"})
    @DisplayName("fromAbbreviation resolves all valid abbreviations")
    void testFromAbbreviationValid(String abbr, String expected) {
        Position p = Position.fromAbbreviation(abbr);
        assertEquals(expected, p.name());
    }

    @ParameterizedTest(name = "Abbreviation ''{0}'' is case-insensitive")
    @CsvSource({"c,C", "rw,RW", "lw,LW", "d,D", "g,G"})
    @DisplayName("fromAbbreviation is case-insensitive")
    void testFromAbbreviationCaseInsensitive(String abbr, String expected) {
        assertEquals(expected, Position.fromAbbreviation(abbr).name());
    }

    @Test
    @DisplayName("fromAbbreviation with unknown abbreviation throws")
    void testFromAbbreviationUnknown() {
        assertThrows(IllegalArgumentException.class,
                () -> Position.fromAbbreviation("X"));
    }

    @Test
    @DisplayName("fromAbbreviation trims leading/trailing whitespace")
    void testFromAbbreviationTrims() {
        assertDoesNotThrow(() -> Position.fromAbbreviation("  C  "));
        assertEquals(Position.C, Position.fromAbbreviation("  C  "));
    }

    @Test
    @DisplayName("Every position has a non-blank display name")
    void testDisplayNames() {
        for (Position p : Position.values()) {
            assertNotNull(p.getDisplayName());
            assertFalse(p.getDisplayName().isBlank());
        }
    }

    @Test
    @DisplayName("toString returns the abbreviation name")
    void testToString() {
        assertEquals("C",  Position.C.toString());
        assertEquals("RW", Position.RW.toString());
        assertEquals("G",  Position.G.toString());
    }

    @Test
    @DisplayName("There are exactly five positions")
    void testPositionCount() {
        assertEquals(5, Position.values().length);
    }
}
