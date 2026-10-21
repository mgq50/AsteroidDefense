/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cs321team1.asteroiddefense;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
/**
 * last editor: Micah
 * edit date: 10.14.26
 * edit reason: added a starting place for shoot()
 * @author mboyer
 */
public class Player implements KeyListener {
    
    
    public int lives;
    public int score;
    public char input;
    
    private Spaceship playerShip;
    /*
    Constructor
    */
    public Player(int numLives, int totalScore) {
        lives = numLives;
        score = totalScore;
        
        playerShip = new Spaceship(400, 512, 5, 762, 37, 8);
    }

    //set ship position
    public void setShipPosition(int x, int y) {
        playerShip.setXPosition(x);
        playerShip.setYPosition(y);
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
        playerShip.shootProjectile();
    }
    
    //get player ship
    public Spaceship getPlayerShip() {
        return playerShip;
    }
   
    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
           playerShip.shootProjectile();
        }
    }
    
    public Projectile shootProjectile() {
        return playerShip.shootProjectile();
    }
    
    @Override
    public void keyReleased(KeyEvent e) {
        //Not needed here
    }
    
    @Override
    public void keyTyped(KeyEvent e) {
        //Not needed here
    }
}
