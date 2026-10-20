/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cs321team1.asteroiddefense;

import java.util.ArrayList;

/**
 *
 * @author mboyer
 */
//last editor: Micah Alhorn
//last edit date: 10.14.26
//edit reason: build out class and made detectCollsion()
public class Projectile extends Entity {

    //constructor
    public Projectile(int x, int y, int velocity, int input_radius) {
        xPosition = x;
        yPosition = y;
        speed = velocity;
        radius = input_radius;
    }

    // getters and setters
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

    public int move() {
        yPosition += speed;
        return yPosition;
    }

    public int detectCollision(ArrayList<Asteroid> AsteroidArray) {
        int dx;
        int dy;
        double totalD;
        for (
            int AsteroidIdx = 0;
            AsteroidIdx < AsteroidArray.size();
            AsteroidIdx++
        ) {
            dx = xPosition - AsteroidArray.get(AsteroidIdx).getXPosition();
            dy = yPosition - AsteroidArray.get(AsteroidIdx).getYPosition();
            totalD = Math.sqrt(dx * dx + dy * dy);

            if (totalD <= radius + AsteroidArray.get(AsteroidIdx).getRadius()) {
                //if the total distance between the projectile and any asteroid is less than the sum of their radii, it is a collision
                return AsteroidIdx; //return the index
            }
        }
        return -1; //no collisions found
    }
}
