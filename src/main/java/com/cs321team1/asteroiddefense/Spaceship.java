package com.cs321team1.asteroiddefense;

/**
 * The player's horizontally moving ship. It creates projectiles subject to a
 * firing cool-down, and the game manages the projectiles after they are created.
 */
public class Spaceship extends Entity {

    private long timeSinceLastShot;
    private int RightXBound;
    private int LeftXBound;
    private int fireRate;
    private int projectileSpeed;
    private int projectileRadius;

    /**
     * Creates a ship with a default firing rate of three shots per second and
     * projectile radius of five; Units are in pixels.
     *
     * @param x Initial horizontal position
     * @param y Initial vertical position
     * @param velocity Horizontal displacement per move
     * @param RightXBoundVal Maximum horizontal position
     * @param LeftXBoundVal Minimum horizontal position
     * @param projectileVelocity Vertical speed of created projectiles
     */
    public Spaceship(
        final int x,
        final int y,
        final int velocity,
        final int RightXBoundVal,
        final int LeftXBoundVal,
        final int projectileVelocity
    ) {
        xPosition = x;
        yPosition = y;
        speed = velocity;
        radius = 0; // the spaceship doesn't need a radius
        LeftXBound = LeftXBoundVal;
        RightXBound = RightXBoundVal;
        fireRate = 3; //this many can be shot per second
        projectileSpeed = projectileVelocity;
        projectileRadius = 5; //pixels - probably change later
        timeSinceLastShot = 0;
    }

    /**
     * 
     * @return The allowed fire rate of the ship
     */
    public int getFireRate() {
        return fireRate;
    }

    /**
     * 
     * @return The leftmost bound for the spaceship
     */
    public int getLeftXBound() {
        return LeftXBound;
    }

    /**
     * 
     * @return The constant radius of a projectile
     */
    public int getProjectileRadius() {
        return projectileRadius;
    }

    /**
     * 
     * @return The projectile speed fired from the ship
     */
    public int getProjectileSpeed() {
        return projectileSpeed;
    }

    /**
     * 
     * @return The rightmost bound for the spaceship
     */
    public int getRightXBound() {
        return RightXBound;
    }
    /**
     * 
     * @return the horizontal displacement per move
     */
    public int getSpeed() {
        return speed;
    }

    /**
     * 
     * @return The current x position of the ship
     */
    public int getXPosition() {
        return xPosition;
    }

    /**
     * 
     * @return The current y position of the ship. This should stay constant
     */
    public int getYPosition() {
        return yPosition;
    }
    
    /**
     * Moves horizontally by the ship's speed, clamping to the bound in the
     * chosen direction.
     *
     * @param LeftRightBool {@code true} to move right, {@code false} to move left
     * @return the resulting horizontal position
     */
    public int move(final boolean LeftRightBool) {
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

    /**
     * Sets the firing rate used to calculate the cool-down for future shots.
     *
     * @param rate shots per second, which must not be zero
     */
    public void setFireRate(final int rate) {
        fireRate = rate;
    }

    /**
     * 
     * @param bound new left horizontal movement bound
     */
    public void setLeftXBound(final int bound) {
        LeftXBound = bound;
    }

    /**
     * 
     * @param radius radius to assign to new projectiles
     */
    public void setProjectileRadius(final int radius) {
        projectileRadius = radius;
    }

    /** @param speed vertical speed to assign to new projectiles */
    public void setProjectileSpeed(final int speed) {
        projectileSpeed = speed;
    }

    /** @param bound new right horizontal movement bound */
    public void setRightXBound(final int bound) {
        RightXBound = bound;
    }

    /** @param vel new horizontal displacement per move */
    public void setSpeed(final int vel) {
        speed = vel;
    }

    /** @param x new horizontal position, which is not clamped by this setter */
    public void setXPosition(final int x) {
        xPosition = x;
    }

    /** @param y new vertical position */
    public void setYPosition(final int y) {
        yPosition = y;
    }

    /**
     * Creates a projectile at the ship's vertical position and four units left
     * of its horizontal position if the firing cool-down has elapsed.
     *
     * @return a new projectile, or {@code null} if the ship is on cool-down
     * @throws ArithmeticException if the firing rate is zero
     */
    public Projectile shootProjectile() {
        final long currentRunTime = System.nanoTime();
        final long cooldown = 1_000_000_000L / fireRate;
        if (currentRunTime - timeSinceLastShot >= cooldown) {
            //check to make certain the cooldown is over (200 ms)

            final Projectile newProjectile = new Projectile(
                xPosition - 4,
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
