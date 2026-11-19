package com.cs321team1.asteroiddefense;

import java.awt.Dimension;

import javax.swing.JFrame;

/**
 * The main window for the Asteroid Defense game.
 * <p>Holds the screens registered by {@link PlayGame#launchGame()}.
 */
public class GameFrame extends JFrame {

    /**
     * Creates and displays the game window.
     *
     * <p>The window uses {@link GameRules#WIDTH} and {@link GameRules#HEIGHT}
     * for its initial dimensions, is centered on the screen, and cannot be
     * resized. Closing it exits the application.
     */
    public GameFrame() {
        // Window settings
        setTitle("Asteroid Defense");
        setSize(new Dimension(GameRules.WIDTH, GameRules.HEIGHT));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center the window on the screen
        setResizable(false);
    }
}
