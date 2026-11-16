package com.cs321team1.asteroiddefense;
import java.util.Random;
/**
 * This class holds the information for each individual asteroid including
 * speed (x & y), rotation speed for visual effects, score, and other visual effects variables
 * The data in this class allows the asteroid to move up/down and left/right
 * Exploded asteroids remain available for one second before they are ready for removal to show the explosion.
 */
public class Asteroid extends Entity {

    private static final long EXPLOSION_DURATION = 1000;
    private boolean exploded = false;
    private long explosionStartTime;
    private int xSpeed;
    private double angle;
    private final double rotationSpeed;
    private double scoreValue;
    
    //constructor
    /**
     * Creates an asteroid and calculates its score from its initial radius.
     *
     * @param x initial horizontal position
     * @param y initial vertical position
     * @param velocity vertical displacement per move
     * @param input_radius initial radius, which must not be zero
     * @param angle original angle, must be >= 0 and <= 360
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
     * @return the current radius; should be an integer
     */
    public int getRadius() {
        return radius;
    }
    /**
     * Returns the score calculated from the initial radius.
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
    /**
     * @return the horizontal displacement per move. Negative is left, positive is right
     * should be an integer
     */
    public int getXSpeed() {
        return xSpeed;
    }
    /**
     * @param newSpeed allows other classes to change the horizontal displacement per move
     * should be an integer
     */
    public void setXSpeed(int newSpeed) {
        xSpeed = newSpeed;
    }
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
     * Adds the xSpeed to the horizontal position
     * Rotates the asteroid by the rotation rate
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
     * @param r new radius; should be an integer
     */
    public void setRadius(final int r) {
        radius = r;
    }
    /**
     * @param vel new vertical displacement per move; should be an integer
     */
    public void setSpeed(final int vel) {
        speed = vel;
    }
    /**
     * @param x new horizontal position; should be an integer
     */
    public void setXPosition(final int x) {
        xPosition = x;
    }
    /**
     * @param y new vertical position; should be an integer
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
     * @param radius radius used to calculate the score; should be an integer
     * @param speed asteroid speed, currently unused; should be an integer
     */
    private void calculateScore(final int radius, final int speed) {
        //calculate the score for this asteroid
        scoreValue = 500 / radius * speed;
    }
}
