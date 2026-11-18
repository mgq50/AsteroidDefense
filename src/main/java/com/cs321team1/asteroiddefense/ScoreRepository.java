package com.cs321team1.asteroiddefense;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Reads and writes local leaderboard entries. */
final class ScoreRepository {

    /**
     * A record to hold a score entry.
     * @param username the username
     * @param score the score
     */
    record ScoreEntry(String username, int score) {}

    private final Path path;

    /**
     * Creates a new score repository with the given file path
     * @param path given file path for the new score repository
     */
    ScoreRepository(final Path path) {
        this.path = Objects.requireNonNull(path);
    }

    /**
     *
     * @param username player's username
     * @param score final score
     * @throws IOException error exception if file not found
     */
    void append(final String username, final int score) throws IOException {
        // Remove any chars in the username that might give us issues with parsing
        String name = username
            .replace(',', ' ')
            .replace('\n', ' ')
            .replace('\r', ' ')
            .trim();

        // Didn't get a name from the player, so use a default
        if (name.isEmpty()) name = "Player";

        // Write the score to the file
        Files.writeString(
            path,
            name + "," + score + System.lineSeparator(),
            StandardOpenOption.CREATE,
            StandardOpenOption.APPEND
        );
    }

    /**
     * Clears the leaderboard.
     * @throws IOException if an I/O error occurs
     */
    void clear() throws IOException {
        Files.writeString(
            path,
            "",
            StandardOpenOption.CREATE,
            StandardOpenOption.TRUNCATE_EXISTING
        );
    }

    /**
     * Checks if the given score is a high score.
     * @param score the score to check
     * @return true if the score is a high score, false otherwise
     * @throws IOException if an I/O error occurs
     */
    boolean isHighScore(final int score) throws IOException {
        final List<ScoreEntry> entries = load();
        return (
            entries.isEmpty() ||
            entries.stream().allMatch(entry -> score > entry.score())
        );
    }

    /**
     * Reads the leaderboard entries from the file and adds them to a
     * {@link java.util.List} of {@link ScoreEntry} objects.
     * Malformed entries are skipped.
     * @return a list of score entries
     * @throws IOException if an I/O error occurs
     */
    List<ScoreEntry> load() throws IOException {
        final List<ScoreEntry> entries = new ArrayList<>();

        // empty
        if (Files.notExists(path)) return entries;

        // for each line, parse the score and add to the List
        for (final String line : Files.readAllLines(path)) {
            final int separator = line.lastIndexOf(',');

            // if the index is -1, then the line is just a score
            // we will give it a default name and use the score alone
            final String name =
                separator < 0 ? "Player" : line.substring(0, separator).trim();

            // find int for score after separator and add to the list
            try {
                final int score = Integer.parseInt(
                    line.substring(separator + 1).trim()
                );
                entries.add(
                    new ScoreEntry(name.isEmpty() ? "Player" : name, score)
                );
            } catch (final NumberFormatException ignored) {
                // Skip malformed entries
            }
        }
        return entries;
    }
}
