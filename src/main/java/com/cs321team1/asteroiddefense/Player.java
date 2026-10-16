/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cs321team1.asteroiddefense;

/**
 * last editor: Micah
 * edit date: 10.14.26
 * edit reason: added a starting place for shoot()
 * @author mboyer
 */
public class Player {
    
    
    public int lives;
    public int score;
    public char input;
    Spaceship mySpaceship;
    //constructor
    public Player(int numLives, int totalScore,Spaceship inputSpaceship){
        lives = numLives;
        score = totalScore;
        mySpaceship = inputSpaceship;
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
        mySpaceship.shootProjectile();
    }
}
