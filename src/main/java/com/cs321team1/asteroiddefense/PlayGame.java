package com.cs321team1.asteroiddefense;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Coordinates the game window, screen navigation, and gameplay state. Also
 * provides methods for storing and comparing scores in a local leaderboard file.
 */
public class PlayGame {

    /**
     * Schedules creation of the game window on Swing's event dispatch thread.
     *
     * @param args command-line arguments, currently unused
     */
    public static void main(final String[] args) {
        SwingUtilities.invokeLater(() -> {
            final PlayGame game = new PlayGame();
            game.launchGame();
        });
    }

    private GameFrame gameFrame;
    private JPanel containerPanel;
    private CardLayout cardLayout;
    private GamePanel gamePanel;
    private MenuPanel menuPanel;
    private GameOverPanel gameOverPanel;

    public GameState gameState;

    /**
     * Appends a score and a line separator to {@code leaderboard.txt} in the
     * working directory. Logs an I/O failure without propagating it.
     *
     * @param score score to append
     */
    public void appendScoreToFile(final int score) {
        try (FileWriter leaderboard = new FileWriter("leaderboard.txt", true)) {
            leaderboard.write(Integer.toString(score) + System.lineSeparator());
        } catch (final IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Checks the score against the leaderboard in {@code leaderboard.txt} in
     * the working directory. An empty or missing file accepts any score. For
     * a nonempty file, the score must exceed both zero and every saved score.
     * Returns true if opening the file throws {@link FileNotFoundException},
     * including when the file exists but cannot be opened. Other I/O failures
     * are logged and return false.
     *
     * @param score score to compare
     * @return whether the score qualifies under these rules
     * @throws NumberFormatException if a saved line is not a valid integer
     */
    public boolean isHighScore(final int score) {
        // Count for how many lines there are
        int count = 0;
        int highestScore = 0;
        String line;

        // Set up reader to count
        try (
            BufferedReader reader = new BufferedReader(
                new FileReader("leaderboard.txt")
            )
        ) {
            // While the next line is not empty, continue reading and counting lines
            while ((line = reader.readLine()) != null) {
                count++;

                // Parse the score from the line and update the highest score
                final int savedScore = Integer.parseInt(line);
                highestScore = Math.max(highestScore, savedScore);
            }

            // Return true if there is no other score to beat, or if we did beat a high
            // score.
            return count == 0 || score > highestScore;

            // Contingency plan...!
        } catch (final FileNotFoundException e) {
            return true;
        } catch (final IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Returns the current game state.
     *
     * @return current state, or {@code null} before the first state is set
     */
    public GameState getState() {
        return gameState;
    }

    /**
     * Creates the window and screens, connects navigation callbacks, and
     * displays the main menu. Call on Swing's event dispatch thread.
     */
    public void launchGame() {
        gameFrame = new GameFrame();
        cardLayout = new CardLayout();
        containerPanel = new JPanel(cardLayout);
        containerPanel.setPreferredSize(new Dimension(900, 600));

        // Make new panels with call
        menuPanel = new MenuPanel(() -> setState(GameState.PLAYING));

        gamePanel = new GamePanel(
            () -> setState(GameState.PAUSED),
            () -> setState(GameState.GAME_OVER)
        );

        gameFrame.addWindowFocusListener(
            new WindowAdapter() {
                @Override
                public void windowLostFocus(final WindowEvent event) {
                    gamePanel.resetInput();
                }
            }
        );
        gameOverPanel = new GameOverPanel(() -> setState(GameState.MENU));

        // Add panels to main panel
        containerPanel.add(menuPanel, "MENU");
        containerPanel.add(gamePanel, "PLAYING");
        containerPanel.add(gameOverPanel, "GAME_OVER");

        // Add main panel to frame
        gameFrame.setContentPane(containerPanel);
        gameFrame.pack();
        gameFrame.setLocationRelativeTo(null);
        setState(GameState.MENU);
        gameFrame.setVisible(true);
    }

    /**
     * Updates the game state and displayed screen. A {@link GameState#PAUSED}
     * request toggles between playing and paused, and is ignored in other
     * states. Entering playing from outside gameplay starts a new round, and
     * entering game over displays the current score. The screens must already
     * have been created by {@link #launchGame()}.
     *
     * @param requestedState state to enter, or {@code PAUSED} to toggle pause
     */
    public void setState(GameState requestedState) {
        // Toggle logic for pause and play
        if (requestedState == GameState.PAUSED) {
            if (gameState == GameState.PLAYING) {
                requestedState = GameState.PAUSED;
            } else if (gameState == GameState.PAUSED) {
                requestedState = GameState.PLAYING;
            } else {
                return;
            }
        }

        final GameState previousState = this.gameState;
        if (
            requestedState == GameState.PLAYING &&
            previousState != GameState.PLAYING &&
            previousState != GameState.PAUSED
        ) {
            gamePanel.startNewGame();
        }
        this.gameState = requestedState;
        gamePanel.setPaused(requestedState == GameState.PAUSED);
        gamePanel.setActive(
            requestedState == GameState.PLAYING ||
                requestedState == GameState.PAUSED
        );

        // Update the display based on the new state
        switch (requestedState) {
            case MENU:
                cardLayout.show(containerPanel, "MENU");
                break;
            case PLAYING:
            case PAUSED:
                cardLayout.show(containerPanel, "PLAYING");
                break;
            case GAME_OVER:
                gameOverPanel.setScore(gamePanel.getScore());
                cardLayout.show(containerPanel, "GAME_OVER");
                break;
        }
    }
}
