package com.cs321team1.asteroiddefense;

import javax.swing.JFrame;

public class GameFrame extends JFrame {

    public GameFrame() {
        // Window settings
        setTitle("Asteroid Defense");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center the window on the screen
        setResizable(false);
        setVisible(true);
    }
}
