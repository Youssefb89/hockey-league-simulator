package hockey.model;

/**
 * Immutable record of a completed game result.
 */
public class GameResult {

    private final Team homeTeam;
    private final Team awayTeam;
    private final int homeScore;
    private final int awayScore;

    public GameResult(Team homeTeam, Team awayTeam, int homeScore, int awayScore) {
        this.homeTeam  = homeTeam;
        this.awayTeam  = awayTeam;
        this.homeScore = homeScore;
        this.awayScore = awayScore;
    }

    public Team getHomeTeam()  { return homeTeam; }
    public Team getAwayTeam()  { return awayTeam; }
    public int  getHomeScore() { return homeScore; }
    public int  getAwayScore() { return awayScore; }

    /** Returns the winning team, or null if tied. */
    public Team getWinner() {
        if (homeScore > awayScore) return homeTeam;
        if (awayScore > homeScore) return awayTeam;
        return null; // tie
    }

    /** Returns true if the game ended in a tie. */
    public boolean isTie() {
        return homeScore == awayScore;
    }

    @Override
    public String toString() {
        String winner = isTie() ? "TIE" : "Winner: " + getWinner().getName();
        return String.format("%s %d – %d %s  [%s]",
                homeTeam.getName(), homeScore, awayScore,
                awayTeam.getName(), winner);
    }
}
