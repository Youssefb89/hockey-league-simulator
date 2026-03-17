package hockey.io;

import hockey.model.Player;
import hockey.model.Position;
import hockey.model.Team;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads team rosters from CSV files.
 *
 * <p>Expected CSV format (first row is a header):
 * <pre>
 *   name,position,number,rating
 *   Auston Matthews,C,34,97
 * </pre>
 */
public class RosterLoader {

    /**
     * Loads a {@link Team} from a CSV file on the file system.
     *
     * @param teamName  display name for the team
     * @param filePath  path to the CSV file
     * @return populated Team
     * @throws IOException if the file cannot be read
     */
    public Team loadFromFile(String teamName, String filePath) throws IOException {
        Path path = Paths.get(filePath);
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return parse(teamName, reader);
        }
    }

    /**
     * Loads a {@link Team} from a CSV file on the classpath (used in tests).
     *
     * @param teamName    display name for the team
     * @param resourcePath  classpath resource path e.g. "/boston_bruins.csv"
     * @return populated Team
     * @throws IOException if the resource cannot be found or read
     */
    public Team loadFromResource(String teamName, String resourcePath) throws IOException {
        InputStream is = RosterLoader.class.getResourceAsStream(resourcePath);
        if (is == null) {
            throw new FileNotFoundException("Classpath resource not found: " + resourcePath);
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(is, StandardCharsets.UTF_8))) {
            return parse(teamName, reader);
        }
    }

    /**
     * Loads a {@link Team} from a CSV string (useful for testing without files).
     *
     * @param teamName  display name for the team
     * @param csvContent  CSV text
     * @return populated Team
     * @throws IOException if parsing fails
     */
    public Team loadFromString(String teamName, String csvContent) throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new StringReader(csvContent))) {
            return parse(teamName, reader);
        }
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private Team parse(String teamName, BufferedReader reader) throws IOException {
        Team team = new Team(teamName);
        List<String> errors = new ArrayList<>();
        String line = reader.readLine(); // skip header

        if (line == null) {
            throw new IOException("CSV file is empty.");
        }

        int lineNum = 1;
        while ((line = reader.readLine()) != null) {
            lineNum++;
            line = line.trim();
            if (line.isEmpty()) continue;

            String[] parts = line.split(",", -1);
            if (parts.length < 4) {
                errors.add("Line " + lineNum + ": expected 4 columns, got " + parts.length);
                continue;
            }
            try {
                String name     = parts[0].trim();
                Position pos    = Position.fromAbbreviation(parts[1].trim());
                int number      = Integer.parseInt(parts[2].trim());
                int rating      = Integer.parseInt(parts[3].trim());
                team.addPlayer(new Player(name, pos, number, rating));
            } catch (Exception e) {
                errors.add("Line " + lineNum + ": " + e.getMessage());
            }
        }

        if (!errors.isEmpty()) {
            throw new IOException("CSV parse errors in '" + teamName + "':\n"
                    + String.join("\n", errors));
        }
        return team;
    }
}
