/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cs321team1.asteroiddefense;

import javax.swing.SwingUtilities;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 *
 * @author mboyer
 */
public class PlayGame {

    private GamePanel gamePanel;
    private GameFrame gameFrame;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            PlayGame game = new PlayGame();
            game.startGame();
        });
    }

    /**
     * Starts the game by creating a new GamePanel and GameFrame, and making the frame visible.
     */
    public void startGame() {
        gamePanel = new GamePanel();
        gameFrame = new GameFrame(gamePanel);
        gameFrame.setVisible(true);
    }

    public void updateGame() {
    }

    public void checkCollisions() {

    }

    public void endGame() {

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

        // Set up reader to coun
        try (BufferedReader reader = new BufferedReader(new FileReader("leaderboard.txt"))) {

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
