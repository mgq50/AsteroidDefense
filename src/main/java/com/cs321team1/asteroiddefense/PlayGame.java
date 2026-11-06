package com.cs321team1.asteroiddefense;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Coordinates the game window, screen navigation, and gameplay state. Also
 * provides methods for storing and comparing scores in a local leaderboard file.
 */
public class PlayGame {

    private final GameFrame gameFrame = new GameFrame();
    private final CardLayout cards = new CardLayout();
    private final JPanel container = new JPanel(cards);
    private final GamePanel gamePanel = new GamePanel(this::togglePause, () ->
        setState(GameState.GAME_OVER)
    );
    private final MenuPanel menuPanel = new MenuPanel(this::startFromMenu);
    private final GameOverPanel gameOverPanel = new GameOverPanel(
        () -> setState(GameState.MENU),
        () -> setState(GameState.LEADERBOARD)
    );
    private final LeaderboardPanel leaderboardPanel = new LeaderboardPanel(() ->
        setState(GameState.GAME_OVER)
    );
    private GameState state = GameState.MENU;
    private String username = "Player";
    private boolean scoreSavedForCurrentGame = false;
    private final ScoreRepository scores = new ScoreRepository(
        Path.of("leaderboard.txt")
    );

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

    /**
     * Starts the game by creating a new GamePanel and GameFrame, and making the frame visible.
     */
    public void launchGame() {
        container.setPreferredSize(
            new Dimension(GameRules.WIDTH, GameRules.HEIGHT)
        );
        // Clear held keys when the window loses focus.
        gameFrame.addWindowFocusListener(
            new WindowAdapter() {
                @Override
                public void windowLostFocus(WindowEvent event) {
                    gamePanel.resetInput();
                }
            }
        );

        // Add panels to main panel
        container.add(menuPanel, "MENU");
        container.add(gamePanel, "PLAYING");
        container.add(gameOverPanel, "GAME_OVER");
        container.add(leaderboardPanel, "LEADERBOARD");

        // Add main panel to frame
        gameFrame.setContentPane(container);
        gameFrame.pack();
        gameFrame.setLocationRelativeTo(null);
        setState(GameState.MENU);
        gameFrame.setVisible(true);
    }

    /**
     * Getter for current game state.
     * @return GameState enum (MENU, PLAYING, PAUSED, GAME_OVER)
     */
    public GameState getState() {
        return this.state;
    }

    /**
     * Updates the game state and display.
     * @param requested the new state
     */
    public void setState(GameState requested) {
        Objects.requireNonNull(requested, "state");
        if (requested == GameState.PAUSED && !state.isGameplay()) {
            return;
        }
        if (requested == GameState.PLAYING && !state.isGameplay()) {
            scoreSavedForCurrentGame = false;
            gamePanel.startNewGame();
        }
        state = requested;
        gamePanel.setPaused(state == GameState.PAUSED);
        gamePanel.setActive(state.isGameplay());
        if (state == GameState.GAME_OVER) {
            if (!scoreSavedForCurrentGame) {
                appendScoreToFile(gamePanel.getScore());
                scoreSavedForCurrentGame = true;
            }
            gameOverPanel.setScore(gamePanel.getScore());
        } else if (state == GameState.LEADERBOARD) {
            leaderboardPanel.refreshLeaderboard();
        }
        cards.show(container, state.card());
    }

    private void startFromMenu() {
        String enteredUsername = menuPanel.getUsername();
        username = enteredUsername.isEmpty() ? "Player" : enteredUsername;
        setState(GameState.PLAYING);
    }

    public boolean compareScore(int score) {
        try {
            return scores.isHighScore(score);
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void appendScoreToFile(int score) {
        try {
            scores.append(username, score);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void togglePause() {
        if (state.isGameplay()) {
            setState(
                state == GameState.PLAYING
                    ? GameState.PAUSED
                    : GameState.PLAYING
            );
        }
    }

    public String getUsername() {
        return username;
    }
}
