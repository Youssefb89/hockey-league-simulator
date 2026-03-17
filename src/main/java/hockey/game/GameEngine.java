package hockey.game;

import hockey.model.*;

import java.util.Random;

/**
 * Simulates a hockey game between two teams.
 *
 * <h2>Simulation algorithm</h2>
 * <ol>
 *   <li>Both teams must have a valid roster (correct positional counts).</li>
 *   <li>Each team's "attack strength" = average rating of forwards (C, RW, LW).</li>
 *   <li>Each team's "defence strength" = average rating of defencemen (D).</li>
 *   <li>Each team's "goaltender strength" = average rating of goaltenders (G).</li>
 *   <li>Shots on goal for a team = random(5,15) scaled by its attack vs. opponent's
 *       defence ratio.</li>
 *   <li>Goals scored = shots on goal scaled by (100 − opponent goaltender strength) / 100,
 *       rounded.</li>
 *   <li>A small random variance is added to keep results non-deterministic.</li>
 * </ol>
 */
public class GameEngine {

    private final Random random;

    /** Creates a GameEngine with a default (non-seeded) random. */
    public GameEngine() {
        this.random = new Random();
    }

    /**
     * Creates a GameEngine with a fixed seed – useful for deterministic tests.
     *
     * @param seed  random seed
     */
    public GameEngine(long seed) {
        this.random = new Random(seed);
    }

    /**
     * Plays a game between two teams.
     *
     * @param home  home team
     * @param away  away team
     * @return game result
     * @throws IllegalStateException if either team has an invalid roster
     */
    public GameResult playGame(Team home, Team away) {
        validateTeam(home);
        validateTeam(away);

        int homeGoals = simulateGoals(home, away);
        int awayGoals = simulateGoals(away, home);

        // Guarantee no 0-0 ties – re-simulate if needed (rare edge case)
        while (homeGoals == 0 && awayGoals == 0) {
            homeGoals = simulateGoals(home, away);
            awayGoals = simulateGoals(away, home);
        }

        return new GameResult(home, away, homeGoals, awayGoals);
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private void validateTeam(Team team) {
        if (!team.isRosterValid()) {
            throw new IllegalStateException(
                    team.getName() + " does not have a valid roster:\n"
                            + team.getRosterValidationMessage());
        }
    }

    /**
     * Simulates how many goals the attacking team scores against the defending team.
     */
    private int simulateGoals(Team attacking, Team defending) {
        double atkForward = averageForwards(attacking);
        double defDefence = averageDefence(defending);
        double defGoalie  = averageGoalie(defending);

        // Base shots: 5–14
        int baseShotsMin = 5;
        int baseShotsMax = 15;
        double shots = baseShotsMin + random.nextInt(baseShotsMax - baseShotsMin);

        // Scale shots by forward-vs-defence ratio
        double attackDefenceRatio = atkForward / Math.max(1.0, defDefence);
        shots *= attackDefenceRatio;

        // Conversion rate decreases as goaltender strength increases
        double conversionRate = (100.0 - defGoalie) / 100.0;
        conversionRate = Math.max(0.05, conversionRate); // floor at 5%

        // Goals = shots * conversion rate + small noise
        double goals = shots * conversionRate;
        goals += (random.nextDouble() - 0.5) * 1.5; // ±0.75 noise
        goals = Math.max(0, goals);

        return (int) Math.round(goals);
    }

    private double averageForwards(Team team) {
        double c  = team.getAverageRatingByPosition(Position.C);
        double rw = team.getAverageRatingByPosition(Position.RW);
        double lw = team.getAverageRatingByPosition(Position.LW);
        return (c + rw + lw) / 3.0;
    }

    private double averageDefence(Team team) {
        return team.getAverageRatingByPosition(Position.D);
    }

    private double averageGoalie(Team team) {
        return team.getAverageRatingByPosition(Position.G);
    }
}
