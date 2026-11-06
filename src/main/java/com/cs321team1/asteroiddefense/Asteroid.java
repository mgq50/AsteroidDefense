package com.cs321team1.asteroiddefense;
import java.util.Random;
/**
 * An asteroid that moves vertically until it explodes. Exploded asteroids
 * remain available for one second before they are ready for removal.
 */
public class Asteroid extends Entity {

    private static final long EXPLOSION_DURATION = 1000;
    private boolean exploded = false;
    private long explosionStartTime;
    private int xSpeed;
    private double angle;
    private final double rotationSpeed;

    //constructor
    private double scoreValue;

    /**
     * Creates an asteroid and calculates its score from its initial radius.
     *
     * @param x initial horizontal position
     * @param y initial vertical position
     * @param velocity vertical displacement per move
     * @param input_radius initial radius, which must not be zero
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
        calculateScore(radius, speed);
        final Random leftOrRightRandom = new Random();
        if (leftOrRightRandom.nextDouble() >= .5){//if the random number is >.5 the asteroid moves left
            xSpeed = -1*speed;//asteroid moves left
        }
        else{
            xSpeed = speed;//asteroid moves right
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
     * @return the current radius
     */
    public int getRadius() {
        return radius;
    }

    /**
     * Returns the score calculated from the initial radius. Later changes to
     * the radius or speed do not recalculate it.
     *
     * @return the asteroid's score value
     */
    public double getScore() {
        return scoreValue;
    }

    /**
     * @return the vertical displacement per move
     */
    public int getSpeed() {
        return speed;
    }
    public int getXSpeed() {
        return xSpeed;
    }
    public void setXSpeed(int newSpeed) {
        xSpeed = newSpeed;
    }
    /* Getters and setters */
    /**
     * @return the current angle
     */
    public double getAngle() {
        return angle;
    }

    /**
     * @return the current horizontal position
     */
    public int getXPosition() {
        return xPosition;
    }

    /**
     * @return the current vertical position
     */
    public int getYPosition() {
        return yPosition;
    }

    /**
     * @return whether this asteroid has exploded
     */
    public boolean isExploded() {
        return exploded;
    }

    /**
     * Adds the speed to the vertical position unless the asteroid has exploded.
     *
     * @return the vertical position after the attempted move
     */
    public void  move() {
        if (!exploded) {
            yPosition += speed;
            xPosition += xSpeed;
            angle = (angle + rotationSpeed) % 360;
        }
    }

    /**
     * Sets the radius without recalculating the score.
     *
     * @param r new radius
     */
    public void setRadius(final int r) {
        radius = r;
    }

    /**
     * @param vel new vertical displacement per move
     */
    public void setSpeed(final int vel) {
        speed = vel;
    }

    /**
     * @param x new horizontal position
     */
    public void setXPosition(final int x) {
        xPosition = x;
    }

    /**
     * @param y new vertical position
     */
    public void setYPosition(final int y) {
        yPosition = y;
    }

    /**
     * Checks whether one second has elapsed since the asteroid exploded.
     *
     * @return {@code true} when the exploded asteroid is ready for removal
     */
    public boolean shouldBeRemoved() {
        return (
            exploded &&
            System.currentTimeMillis() - explosionStartTime >=
                EXPLOSION_DURATION
        );
    }

    /**
     * Calculates the score using integer division of 1000 by the radius.
     * Speed is currently not used in the calculation.
     *
     * @param radius radius used to calculate the score
     * @param speed asteroid speed, currently unused
     */
    private void calculateScore(final int radius, final int speed) {
        //calculate the score for this asteroid
        scoreValue = 500 / radius * speed;
    }
}
