package com.cs321team1.asteroiddefense;

import java.util.Random;

/**
 * This class holds the information for each individual asteroid including speed (x &amp; y), rotation
 * speed for visual effects, score, and other visual effects variables.
 * The data in this class allows the asteroid to move up/down and left/right.
 * Exploded asteroids remain available for one second before they are ready for removal to show the
 * explosion.
 */
public class Asteroid extends Entity {

    private static final long EXPLOSION_DURATION = 1000;
    private boolean exploded = false;
    private long explosionStartTime;
    private int xSpeed;
    private double angle;
    private final double rotationSpeed;
    private final double scoreValue;

    /**
     * Creates an asteroid and calculates its score from its initial radius.
     *
     * @param x initial horizontal position
     * @param y initial vertical position
     * @param velocity vertical displacement per move
     * @param input_radius initial radius, which must not be zero
     * @param angle original angle, must be {@code >= 0} and {@code <= 360}
     * @param rotationSpeed a rotation rate to make the asteroid spin
     * @throws ArithmeticException if {@code input_radius} is zero
     */
    public Asteroid(
        final int x,
        final int y,
        final int velocity,
        final int input_radius,
        final int angle,
        final double rotationSpeed
    ) {
        xPosition = x;
        yPosition = y;
        speed = velocity;
        radius = input_radius;
        this.angle = angle;
        this.rotationSpeed = rotationSpeed;

        // score is calculated as (500 / radius) * speed
        // smaller and faster asteroids are worth more points
        scoreValue = (500 / radius) * speed;

        // randomly choose whether the asteroid moves left or right
        final Random leftOrRightRandom = new Random();
        if (leftOrRightRandom.nextDouble() >= .5) {
            //if the random number is >.5 the asteroid moves left
            xSpeed = -1 * speed; //asteroid moves left
        } else {
            xSpeed = speed; //asteroid moves right
        }
    }

    /**
     * Marks this asteroid as exploded and starts its removal timer. Calling
     * this method again does not restart the timer.
     */
    public void explode() {
        if (!exploded) {
            exploded = true;
            explosionStartTime = System.currentTimeMillis();
        }
    }

    /**
     * Gets the asteroid's current angle.
     * @return the current angle
     */
    public double getAngle() {
        return angle;
    }

    /**
     * Gets the current radius of the asteroid.
     * @return the current radius
     */
    public int getRadius() {
        return radius;
    }

    /**
     * Gets the score calculated from the initial radius and speed.
     * @return amount of points awarded for destroying the asteroid
     */
    public double getScore() {
        return scoreValue;
    }

    /**
     * Gets the asteroid's current horizontal position.
     * @return the current horizontal position
     */
    public int getXPosition() {
        return xPosition;
    }

    /**
     * Gets the asteroid's horizontal displacement per move.
     * @return the horizontal displacement per call to {@link #move()};
     * positive values move it right and negative values move it left
     */
    public int getXSpeed() {
        return xSpeed;
    }

    /**
     * Gets the asteroid's current vertical position.
     * @return the current vertical position
     */
    public int getYPosition() {
        return yPosition;
    }

    /**
     * Checks whether this asteroid has exploded.
     * @return whether this asteroid has exploded
     */
    public boolean isExploded() {
        return exploded;
    }

    /**
     * Moves and rotates the asteroid unless it has exploded.
     * The vertical and horizontal positions are updated by {@link #speed} and
     * {@link #xSpeed}, respectively, and the angle is updated by
     * {@link #rotationSpeed}.
     */
    public void move() {
        if (!exploded) {
            yPosition += speed;
            xPosition += xSpeed;
            angle = (angle + rotationSpeed) % 360;
        }
    }

    /**
     * Sets the horizontal position of the asteroid.
     * @param x new horizontal position
     */
    public void setXPosition(final int x) {
        xPosition = x;
    }

    /**
     * Sets the asteroid's horizontal displacement per move.
     * @param newSpeed the new horizontal displacement per call to {@link #move()};
     * positive values move it right and negative values move it left
     */
    public void setXSpeed(final int newSpeed) {
        xSpeed = newSpeed;
    }

    /**
     * Checks whether one second has elapsed since the asteroid exploded.
     * @return {@code true} when the exploded asteroid is ready for removal
     */
    public boolean shouldBeRemoved() {
        return (
            exploded &&
            System.currentTimeMillis() - explosionStartTime >=
                EXPLOSION_DURATION
        );
    }
}
