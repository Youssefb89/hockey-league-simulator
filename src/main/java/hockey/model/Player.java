package hockey.model;

import java.util.Objects;

/**
 * Represents a single hockey player.
 */
public class Player {

    private String name;
    private Position position;
    private int number;
    private int rating;   // 1 – 99

    public Player(String name, Position position, int number, int rating) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name must not be blank.");
        }
        if (number < 0 || number > 99) {
            throw new IllegalArgumentException("Jersey number must be between 0 and 99.");
        }
        if (rating < 1 || rating > 99) {
            throw new IllegalArgumentException("Rating must be between 1 and 99.");
        }
        this.name = name.trim();
        this.position = Objects.requireNonNull(position, "Position must not be null.");
        this.number = number;
        this.rating = rating;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String getName()       { return name; }
    public Position getPosition() { return position; }
    public int getNumber()        { return number; }
    public int getRating()        { return rating; }

    // ── Setters ──────────────────────────────────────────────────────────────

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name must not be blank.");
        }
        this.name = name.trim();
    }

    public void setPosition(Position position) {
        this.position = Objects.requireNonNull(position, "Position must not be null.");
    }

    public void setNumber(int number) {
        if (number < 0 || number > 99) {
            throw new IllegalArgumentException("Jersey number must be between 0 and 99.");
        }
        this.number = number;
    }

    public void setRating(int rating) {
        if (rating < 1 || rating > 99) {
            throw new IllegalArgumentException("Rating must be between 1 and 99.");
        }
        this.rating = rating;
    }

    // ── Object overrides ─────────────────────────────────────────────────────

    @Override
    public String toString() {
        return String.format("#%02d %-22s %-12s rating=%d",
                number, name, position.getDisplayName(), rating);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Player other)) return false;
        return number == other.number && name.equals(other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, number);
    }
}
