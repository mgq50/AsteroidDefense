/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cs321team1.asteroiddefense;

/**
 *
 * @author mboyer
 */
public class Player {
    
    
    public int lives;
    public int score;
    public char input;
    private Spaceship playerShip;
    //Constructor
    public Player(int numLives, int totalScore) {
        lives = numLives;
        score = totalScore;
        playerShip = new Spaceship(1, 1, 1, 1, 1, 1);
    }
    
    // getters and setters
    public void setLives(int numLives){
        lives = numLives;
    }
    public int getLives(){
        return lives;
    }
    public void setScore(int totalScore){
        score = totalScore;
    }
    public int getScore(){
        return score;
    }
    public void shoot() {
        //MySpaceship.shootProjectile();
    }
}
