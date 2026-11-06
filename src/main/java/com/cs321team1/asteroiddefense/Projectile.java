package com.cs321team1.asteroiddefense;

import java.util.ArrayList;

/**
 * A projectile fired by a spaceship. It moves vertically and can detect
 * circular overlap with asteroids, while the game manages its lifetime and hits.
 */
public class Projectile extends Entity {

    /**
     * Creates a projectile with the given position, speed, and collision radius.
     *
     * @param x initial horizontal position
     * @param y initial vertical position
     * @param velocity amount subtracted from the vertical position per move
     * @param input_radius collision radius
     */
    public Projectile(
        final int x,
        final int y,
        final int velocity,
        final int input_radius
    ) {
        xPosition = x;
        yPosition = y;
        speed = velocity;
        radius = input_radius;
    }

    /**
     * Finds the first asteroid whose collision circle overlaps or touches this
     * projectile's circle. Exploded asteroids are not excluded from this check.
     *
     * @param AsteroidArray asteroids to check in list order
     * @return index of the first collision, or {@code -1} if none is found
     */
    public int findCollidingAsteroidIndex(
        final ArrayList<Asteroid> AsteroidArray
    ) {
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

    /** @return the collision radius */
    public int getRadius() {
        return radius;
    }

    /** @return the amount subtracted from the vertical position per move */
    public int getSpeed() {
        return speed;
    }

    /** @return the horizontal position */
    public int getXPosition() {
        return xPosition;
    }

    /** @return the vertical position */
    public int getYPosition() {
        return yPosition;
    }

    /**
     * Subtracts the speed from the vertical position.
     *
     * @return the updated vertical position
     */
    public int move() {
        yPosition -= speed;
        return yPosition;
    }

    /** @param r new collision radius */
    public void setRadius(final int r) {
        radius = r;
    }

    /** @param vel new amount subtracted from the vertical position per move */
    public void setSpeed(final int vel) {
        speed = vel;
    }

    /** @param x new horizontal position */
    public void setXPosition(final int x) {
        xPosition = x;
    }

    /** @param y new vertical position */
    public void setYPosition(final int y) {
        yPosition = y;
    }
}
