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
    private String username = "Player";
    private LeaderboardPanel leaderboardPanel;
    private boolean scoreSavedForCurrentGame = false;

    /**
     * Starts the game by creating a new GamePanel and GameFrame, and making the frame visible.
     */
    public void launchGame() {
        gameFrame = new GameFrame();
        cardLayout = new CardLayout();
        containerPanel = new JPanel(cardLayout);
        containerPanel.setPreferredSize(new Dimension(900, 600));
        leaderboardPanel = new LeaderboardPanel(
            () -> setState(GameState.GAME_OVER)
        );

        // Make new panels with call
        menuPanel = new MenuPanel(() -> {
            String enteredUsername = menuPanel.getUsername();
            
            if (!enteredUsername.isEmpty()) {
                username = enteredUsername;
            }
            
            setState(GameState.PLAYING);
        });
        
        gamePanel = new GamePanel(
            () -> setState(GameState.PAUSED),
            () -> setState(GameState.GAME_OVER)
        );
        
        gameFrame.addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowLostFocus(WindowEvent event) {
                gamePanel.resetInput();
            }
        });
        gameOverPanel = new GameOverPanel(() -> setState(GameState.MENU), () -> setState(GameState.LEADERBOARD));

        // Add panels to main panel
        containerPanel.add(menuPanel, "MENU");
        containerPanel.add(gamePanel, "PLAYING");
        containerPanel.add(gameOverPanel, "GAME_OVER");
        containerPanel.add(leaderboardPanel, "LEADERBOARD");

        // Add main panel to frame
        gameFrame.setContentPane(containerPanel);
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
        return gameState;
    }

    /**
     * Updates the game state and display. A PAUSED request toggles pause during gameplay.
     * @param requestedState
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

        GameState previousState = this.gameState;
        if (requestedState == GameState.PLAYING
            && previousState != GameState.PLAYING && previousState != GameState.PAUSED) {
            scoreSavedForCurrentGame = false;
            gamePanel.startNewGame();
        }
        this.gameState = requestedState;
        gamePanel.setPaused(requestedState == GameState.PAUSED);
        gamePanel.setActive(requestedState == GameState.PLAYING || requestedState == GameState.PAUSED);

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
                if (previousState != GameState.GAME_OVER) {
                    appendScoreToFile(gamePanel.getScore());
                    scoreSavedForCurrentGame = true;
                }
                
                gameOverPanel.setScore(gamePanel.getScore());
                cardLayout.show(containerPanel, "GAME_OVER");
                break;
            case LEADERBOARD:
                leaderboardPanel.refreshLeaderboard();
                cardLayout.show(containerPanel, "LEADERBOARD");
                break;
        }
    }

    /**
     * Compares the current score to the highest score in the leaderboard.

     *
     * @param score score to append
     */
    public boolean compareScore(int score) {

        int highestScore = 0;
        String line;
        
        try (BufferedReader reader = new BufferedReader(
                new FileReader("leaderboard.txt"))) {
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", 2);
                
                String scoreText = parts.length == 2 ? parts[1].trim() : parts[0].trim();
                int savedScore = Integer.parseInt(scoreText);
                
                highestScore = Math.max(highestScore, savedScore);
            }
            
            return score > highestScore;
        } catch (FileNotFoundException e) {
            return true;
        } catch (IOException | NumberFormatException e) {

            e.printStackTrace();
            return false;
        }
    }

    /**
     * Returns the current game state.
     *
     * @return current state, or {@code null} before the first state is set
     */
    public void appendScoreToFile(int score) {
        try (FileWriter leaderboard = new FileWriter("leaderboard.txt", true)) {
            leaderboard.write(username + "," + score + "\n");
        } catch (IOException e) {
            e.printStackTrace();
    }
    }
    public String getUsername() {
        return username;
    }
    }

