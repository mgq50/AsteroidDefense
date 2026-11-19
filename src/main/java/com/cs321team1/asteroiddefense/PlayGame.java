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

    /**
     * Schedules creation of the game window on Swing's event dispatch thread
     * using {@link SwingUtilities#invokeLater(Runnable)}.
     * @param args command-line arguments, currently unused
     */
    public static void main(final String[] args) {
        SwingUtilities.invokeLater(() -> new PlayGame().launchGame());
    }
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
     * Gets the current game state.
     * @return the current {@link GameState}
     */
    public GameState getState() {
        return this.state;
    }

    /**
     * Gets username of current player.
     * @return username of player
     */
    public String getUsername() {
        return username;
    }

    /**
     * Starts the game by registering the screens, including the
     * {@link GamePanel}, and making the {@link GameFrame} visible.
     */
    public void launchGame() {
        container.setPreferredSize(
            new Dimension(GameRules.WIDTH, GameRules.HEIGHT)
        );
        // Clear held keys when the window loses focus.
        gameFrame.addWindowFocusListener(
            new WindowAdapter() {
                @Override
                public void windowLostFocus(final WindowEvent event) {
                    gamePanel.resetInput();
                }
            }
        );

        // Add panels to main panel
        container.add(menuPanel, GameState.MENU.card());
        container.add(gamePanel, GameState.PLAYING.card());
        container.add(gameOverPanel, GameState.GAME_OVER.card());
        container.add(leaderboardPanel, GameState.LEADERBOARD.card());

        // Add main panel to frame
        gameFrame.setContentPane(container);
        gameFrame.pack();
        gameFrame.setLocationRelativeTo(null);
        setState(GameState.MENU);
        gameFrame.setVisible(true);
    }

    /**
     * Updates the game state and display. If the new state is
     * {@link GameState#GAME_OVER}, the current score is saved to the leaderboard
     * if it has not already been saved for the round.
     * @param requested the new state to set
     */
    public void setState(final GameState requested) {
        Objects.requireNonNull(requested, "state");

        if (!state.isGameplay()) {
            if (requested == GameState.PAUSED)
                return;
            if (requested == GameState.PLAYING) {
                scoreSavedForCurrentGame = false;
                gamePanel.startNewGame();
            }
        }

        // Update the state and adjust the game panel accordingly
        state = requested;
        gamePanel.setPaused(state == GameState.PAUSED);
        gamePanel.setActive(state.isGameplay());

        if (state == GameState.GAME_OVER) {
            if (!scoreSavedForCurrentGame) {
                try {
                    scores.append(username, gamePanel.getScore());
                    scoreSavedForCurrentGame = true;
                } catch (final IOException e) {
                    e.printStackTrace();
                }
            }
            gameOverPanel.setScore(gamePanel.getScore());
        } else if (state == GameState.LEADERBOARD) {
            leaderboardPanel.refreshLeaderboard();
        }
        cards.show(container, state.card());
    }

    /**
     * Toggles between {@link GameState#PLAYING} and {@link GameState#PAUSED}.
     * Does nothing in other states.
     */
    public void togglePause() {
        if (!state.isGameplay()) return;

        setState(
            state == GameState.PLAYING ? GameState.PAUSED : GameState.PLAYING
        );
    }

    private void startFromMenu() {
        final String enteredUsername = menuPanel.getUsername();
        username = enteredUsername.isEmpty() ? "Player" : enteredUsername;
        setState(GameState.PLAYING);
    }
}
