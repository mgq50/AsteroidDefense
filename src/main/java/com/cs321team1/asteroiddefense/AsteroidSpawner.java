package com.cs321team1.asteroiddefense;

import java.util.Random;

/**
 * Creates asteroids at a fixed vertical position with randomized radius, speed,
 * and horizontal position. The asteroid's horizontal edges must lie strictly
 * inside the configured bounds. Overlap with other asteroids is checked by
 * {@link AsteroidContainer}, not by this spawner.
 */
public class AsteroidSpawner {

    int minSpeed;
    int maxSpeed;
    int LeftXBound;
    int RightXBound;
    int minRadius;
    int maxRadius;
    int YTopOfScreen;

    /**
     * Configures the inclusive speed and radius ranges and the spawn area.
     * Ranges must be ordered and their inclusive sizes must fit in a positive
     * {@code int}. Radii must be positive, and every possible radius must fit
     * strictly between the horizontal bounds at an integer position, or
     * spawning may fail or never finish. The position and radius arithmetic
     * must also fit in an {@code int}.
     *
     * @param minVelocity minimum vertical displacement per move, inclusive
     * @param maxVelocity maximum vertical displacement per move, inclusive
     * @param LXBND exclusive left bound for the asteroid's horizontal edge
     * @param RXBND exclusive right bound for the asteroid's horizontal edge
     * @param minR minimum asteroid radius, inclusive
     * @param maxR maximum asteroid radius, inclusive
     * @param topScreenY initial vertical position of the asteroid's center
     */
    public AsteroidSpawner(
        final int minVelocity,
        final int maxVelocity,
        final int LXBND,
        final int RXBND,
        final int minR,
        final int maxR,
        final int topScreenY
    ) {
        minSpeed = minVelocity;
        maxSpeed = maxVelocity;
        LeftXBound = LXBND;
        RightXBound = RXBND;
        minRadius = minR;
        maxRadius = maxR;
        YTopOfScreen = topScreenY;
    }

    /**
     * Creates a candidate asteroid at the configured vertical position. The
     * radius and speed are chosen from their inclusive ranges, and horizontal
     * positions are retried until both edges lie strictly inside the bounds.
     * This method does not check for overlap with other asteroids.
     *
     * @return a newly created asteroid
     */
    public Asteroid spawnAsteroid() {
        final int randomRadius = generateRandomValue(minRadius, maxRadius);
        int randomXPosition = 0;
        final int angle = generateRandomValue(0, 359);
        final double rotationSpeed = new Random().nextDouble() - 0.5;

        while (true) {
            randomXPosition = generateRandomValue(LeftXBound, RightXBound);
            if (
                randomXPosition - randomRadius > LeftXBound &&
                randomXPosition + randomRadius < RightXBound
            ) {
                break;
            } //if the asteroid is clipping the outside of the screen, re-roll for a new X position
        }
        final int randomSpeed = generateRandomValue(minSpeed, maxSpeed);
        final Asteroid myAsteroid = new Asteroid(
            randomXPosition,
            YTopOfScreen,
            randomSpeed,
            randomRadius,
            angle,
            rotationSpeed
        );
        return myAsteroid;
    }

    /**
     * Generates a random integer from an inclusive range.
     *
     * @param lower inclusive lower bound
     * @param higher inclusive upper bound, where the inclusive range size must fit
     *     in a positive {@code int}
     * @return a random value between the bounds, inclusive
     * @throws IllegalArgumentException if the computed range size is not positive
     */
    private int generateRandomValue(final int lower, final int higher) {
        final Random randHandle = new Random();
        final int randomValue = randHandle.nextInt(higher - lower + 1) + lower;
        return randomValue;
    }
}
