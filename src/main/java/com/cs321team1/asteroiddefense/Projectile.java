package com.cs321team1.asteroiddefense;

import java.util.ArrayList;

/**
 * A projectile fired by a {@link Spaceship}. It moves vertically and can detect
 * circular overlap with {@link Asteroid asteroids}, while the game manages its
 * lifetime and hits.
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
     * @param asteroids asteroids to check in list order
     * @return index of the first collision, or {@code -1} if none is found
     */
    public int findCollidingAsteroidIndex(final ArrayList<Asteroid> asteroids) {
        int dx;
        int dy;
        double distance;
        Asteroid asteroid;

        for (int index = 0; index < asteroids.size(); index++) {
            asteroid = asteroids.get(index);
            dx = xPosition - asteroid.getXPosition();
            dy = yPosition - asteroid.getYPosition();
            distance = Math.sqrt(dx * dx + dy * dy);

            if (distance <= radius + asteroid.getRadius()) {
                //if the total distance between the projectile and any asteroid
                // is less than the sum of their radii, it is a collision
                return index;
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
