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

    private final Path path;

    ScoreRepository(Path path) {
        this.path = Objects.requireNonNull(path);
    }

    void append(String username, int score) throws IOException {
        String name = username
            .replace(',', ' ')
            .replace('\n', ' ')
            .replace('\r', ' ')
            .trim();
        if (name.isEmpty()) name = "Player";
        Files.writeString(
            path,
            name + "," + score + System.lineSeparator(),
            StandardOpenOption.CREATE,
            StandardOpenOption.APPEND
        );
    }

    List<ScoreEntry> load() throws IOException {
        List<ScoreEntry> entries = new ArrayList<>();
        if (Files.notExists(path)) return entries;
        for (String line : Files.readAllLines(path)) {
            int separator = line.lastIndexOf(',');
            String name =
                separator < 0 ? "Player" : line.substring(0, separator).trim();
            try {
                int score = Integer.parseInt(
                    line.substring(separator + 1).trim()
                );
                entries.add(
                    new ScoreEntry(name.isEmpty() ? "Player" : name, score)
                );
            } catch (NumberFormatException ignored) {
                // Skip malformed entries.
            }
        }
        return entries;
    }

    boolean isHighScore(int score) throws IOException {
        List<ScoreEntry> entries = load();
        return (
            entries.isEmpty() ||
            entries.stream().allMatch(entry -> score > entry.score())
        );
    }

    void clear() throws IOException {
        Files.writeString(
            path,
            "",
            StandardOpenOption.CREATE,
            StandardOpenOption.TRUNCATE_EXISTING
        );
    }

    record ScoreEntry(String username, int score) {}
}
