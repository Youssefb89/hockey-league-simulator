package hockey.model;

/**
 * Represents the position a player can play.
 * The Original-Six roster requires:
 *   4 Centres (C), 4 Right Wingers (RW), 4 Left Wingers (LW),
 *   6 Defencemen (D), 2 Goaltenders (G).
 */
public enum Position {
    C("Centre"),
    RW("Right Winger"),
    LW("Left Winger"),
    D("Defenceman"),
    G("Goaltender");

    private final String displayName;

    Position(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Parse a position from the abbreviation used in CSV files.
     *
     * @param abbr  abbreviation string (case-insensitive)
     * @return      matching Position
     * @throws IllegalArgumentException if abbreviation is unrecognised
     */
    public static Position fromAbbreviation(String abbr) {
        for (Position p : values()) {
            if (p.name().equalsIgnoreCase(abbr.trim())) {
                return p;
            }
        }
        throw new IllegalArgumentException("Unknown position abbreviation: " + abbr);
    }

    @Override
    public String toString() {
        return name();
    }
}
