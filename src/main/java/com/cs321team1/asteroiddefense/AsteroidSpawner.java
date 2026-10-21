package com.cs321team1.asteroiddefense;

import java.util.Random;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 * this class, once instantiated, should calculate where an asteroid should be spawned and with what speed
 * last edit 10.14.26
 * @author Micah
 */
public class AsteroidSpawner {

    int minSpeed;
    int maxSpeed;
    int LeftXBound;
    int RightXBound;
    int minRadius;
    int maxRadius;
    int YTopOfScreen;

    public AsteroidSpawner(
        int minVelocity,
        int maxVelocity,
        int LXBND,
        int RXBND,
        int minR,
        int maxR,
        int topScreenY
    ) {
        minSpeed = minVelocity;
        maxSpeed = maxVelocity;
        LeftXBound = LXBND;
        RightXBound = RXBND;
        minRadius = minR;
        maxRadius = maxR;
        YTopOfScreen = topScreenY;
    }

    public Asteroid spawnAsteroid() {
        int randomRadius = getRandomBtwnVals(minRadius, maxRadius);
        int randomXPosition = 0;
        while (true) {
            randomXPosition = getRandomBtwnVals(LeftXBound, RightXBound);
            if (
                randomXPosition - randomRadius > LeftXBound &&
                randomXPosition + randomRadius < RightXBound
            ) {
                break;
            } //if the asteroid is clipping the outside of the screen, re-roll for a new X position
        }
        int randomSpeed = getRandomBtwnVals(minSpeed, maxSpeed);
        Asteroid myAsteroid = new Asteroid(
            randomXPosition,
            YTopOfScreen,
            randomSpeed,
            randomRadius
        );
        return myAsteroid;
    }

    private int getRandomBtwnVals(int lower, int higher) {
        Random randHandle = new Random();
        int randomValue = randHandle.nextInt(higher - lower + 1) + lower;
        return randomValue;
    }
}
