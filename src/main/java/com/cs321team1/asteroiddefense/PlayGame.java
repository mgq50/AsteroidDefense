/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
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

public class PlayGame {

    private GameFrame gameFrame;
    private JPanel containerPanel;
    private CardLayout cardLayout;
    private GamePanel gamePanel;
    private MenuPanel menuPanel;
    private GameOverPanel gameOverPanel;
    public GameState gameState;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            PlayGame game = new PlayGame();
            game.launchGame();
        });
    }

    /**
     * Starts the game by creating a new GamePanel and GameFrame, and making the frame visible.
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
        
        gameFrame.addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowLostFocus(WindowEvent event) {
                gamePanel.resetInput();
            }
        });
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
                gameOverPanel.setScore(gamePanel.getScore());
                cardLayout.show(containerPanel, "GAME_OVER");
                break;
        }
    }

    /**
     * Compares the current score to the highest score in the leaderboard.
     *
     * @param score The current score to compare.
     * @return true if the current score is higher than the highest score, false
     *         otherwise.
     */
    public boolean compareScore(int score) {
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
                int savedScore = Integer.parseInt(line);
                highestScore = Math.max(highestScore, savedScore);
            }

            // Return true if there is no other score to beat, or if we did beat a high
            // score.
            return count == 0 || score > highestScore;

            // Contingency plan...!
        } catch (FileNotFoundException e) {
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Appends a game score to the leaderboard file.
     *
     * @param score
     */
    public void appendScoreToFile(int score) {
        try (FileWriter leaderboard = new FileWriter("leaderboard.txt", true)) {
            leaderboard.write(Integer.toString(score) + System.lineSeparator());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
