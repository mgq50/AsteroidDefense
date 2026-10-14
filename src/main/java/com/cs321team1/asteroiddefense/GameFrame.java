/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cs321team1.asteroiddefense;

import javax.swing.JFrame;

/**
 *
 * @author mboyer
 */
public class GameFrame extends JFrame {
    protected int width;
    protected int height;
    
    //Constructor
    public GameFrame() {
        
        setTitle("Asteroid Defense");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setResizable(false);
        setLocationRelativeTo(null);
        
        GamePanel gamePanel = new GamePanel();
        setContentPane(gamePanel);
        setVisible(true);
        
    }
    
    
    public void update() {
        
    }
}
