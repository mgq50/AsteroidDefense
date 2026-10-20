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
public class Spaceship extends Entity {

    private long timeSinceLastShot;
    private int RightXBound;
    private int LeftXBound;
    private int fireRate;
    private int projectileSpeed;
    private int projectileRadius;

    //constructor
    public Spaceship(
        int x,
        int y,
        int velocity,
        int RightXBoundVal,
        int LeftXBoundVal,
        int projectileVelocity
    ) {
        xPosition = x;
        yPosition = y;
        speed = velocity;
        radius = 0; // the spaceship doesn't need a radius
        LeftXBound = LeftXBoundVal;
        RightXBound = RightXBoundVal;
        fireRate = 5; //this many can be shot per second
        projectileSpeed = projectileVelocity;
        projectileRadius = 5; //pixels - probably change later
        timeSinceLastShot = 0;
    }

    // getters and setters
    public void setprojectileRadius(int radius) {
        projectileRadius = radius;
    }

    public int getprojectileRadius() {
        return projectileRadius;
    }

    public void setprojectileSpeed(int speed) {
        projectileSpeed = speed;
    }

    public int getprojectileSpeed() {
        return projectileSpeed;
    }

    public void setFireRate(int rate) {
        fireRate = rate;
    }

    public int getFireRate() {
        return fireRate;
    }

    public void setLeftXBound(int bound) {
        LeftXBound = bound;
    }

    public int getLeftXBound() {
        return LeftXBound;
    }

    public void setRightXBound(int bound) {
        RightXBound = bound;
    }

    public int getRightXBound() {
        return RightXBound;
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

    /* don't need for Spaceship class
    public void setRadius(int r){
        radius = r;
    }
    public int getRadius(){
        return radius;
    }
    */
    public int move(boolean LeftRightBool) {
        if (
            LeftRightBool == true //going right is true
        ) {
            xPosition += speed;
            if (xPosition >= RightXBound) {
                //ensure it is not going off the right edge of the game
                xPosition = RightXBound;
            }
        } else if (LeftRightBool == false) {
            //left is false
            xPosition -= speed;
            if (xPosition <= LeftXBound) {
                //ensure it is not going off the left edge of the game
                xPosition = LeftXBound;
            }
        }
        return xPosition;
    }

    public Projectile shootProjectile() {
        long currentRunTime = System.nanoTime();
        if (currentRunTime - timeSinceLastShot >= (1 / fireRate) * 1e8) {
            //check to make certain the cooldown is over (e.g. 200 ms for a fireRate of 5)
            Projectile newProjectile = new Projectile(
                xPosition,
                yPosition,
                projectileSpeed,
                projectileRadius
            );
            timeSinceLastShot = currentRunTime;
            return newProjectile;
        }
        return null; //on cooldown
    }
}
