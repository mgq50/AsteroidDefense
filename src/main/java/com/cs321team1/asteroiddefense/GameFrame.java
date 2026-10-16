/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cs321team1.asteroiddefense;

import javax.swing.JFrame;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 *
 * @author mboyer
 */
public class GameFrame extends JFrame {

    public GameFrame(GamePanel gamePanel) {
        // Set the title of the window
        super("Asteroid Defense");

        // Set the default close operation to exit when closed
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Set size and add the game panel to the frame
        gamePanel.setPreferredSize(new Dimension(800, 600));
        setResizable(false);
        setContentPane(gamePanel);
        pack();
        setLocationRelativeTo(null); // Center the window on the screen

        
        addWindowFocusListener(new WindowAdapter() { // Reset input when the window loses focus
            @Override
            public void windowLostFocus(WindowEvent e) {
                gamePanel.resetInput();
            }
        });
    }
}
