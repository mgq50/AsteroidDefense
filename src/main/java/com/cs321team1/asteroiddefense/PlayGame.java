/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cs321team1.asteroiddefense;

import javax.swing.SwingUtilities;

/**
 *
 * @author mboyer
 */
public class PlayGame {
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            PlayGame game = new PlayGame();
            game.startGame();
        });
    }
    
    public void startGame() {
        
    }
    
    public void updateGame() {
    }
    
    public void checkCollisions() {
        
    }
    
    public void endGame() {
        
    }
    
    public boolean compareScore(int score) {
        
        // TODO: Score comparison logic
        
        return false;
        
    }
    
    public void appendScoreToFile(int score) {
        
    }
}
