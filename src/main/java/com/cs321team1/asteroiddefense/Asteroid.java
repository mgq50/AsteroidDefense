/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cs321team1.asteroiddefense;

/**
 *
 * @author mboyer
 */
//last editor: Micah Alhorn
//last edit date: 10.14.26
//edit reason: build out class
public class Asteroid extends Entity {
    private boolean exploded = false;
    private long explosionStartTime;
    private static final long EXPLOSION_DURATION = 1000;
    
    //constructor
    private double scoreValue;

    public Asteroid(int x, int y, int velocity, int input_radius) {
        xPosition = x;
        yPosition = y;
        speed = velocity;
        radius = input_radius;
        calcScore(radius, speed);
        
        
    }
    
    public void explode() {
        if (!exploded) {
            exploded = true;
            explosionStartTime = System.currentTimeMillis();
        }
    }
    
    public boolean isExploded() {
        return exploded;
    }
    
    public boolean shouldBeRemoved() {
        return exploded && System.currentTimeMillis() - explosionStartTime >= EXPLOSION_DURATION;
    }

    private void calcScore(int radius, int speed) {
        //calculate the score for this asteroid
        scoreValue = 1000 / radius;
    }

    // getters and setters
    public double getScore() {
        return scoreValue;
    }

    public void setXPosition(int x) {
        xPosition = x;
    }

    public int getXPosition() {
        return xPosition;
    }

    public void setYPosition(int y) {
        yPosition = y;
    }

    public int getYPosition() {
        return yPosition;
    }

    public void setSpeed(int vel) {
        speed = vel;
    }

    public int getSpeed() {
        return speed;
    }

    public void setRadius(int r) {
        radius = r;
    }

    public int getRadius() {
        return radius;
    }
    
    public int move(){
        if (!exploded) {
            yPosition += speed;
        }
        return yPosition;
    }
}
