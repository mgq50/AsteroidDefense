package com.cs321team1.asteroiddefense;

/**
 * The player's horizontally moving ship. It creates projectiles subject to a
 * firing cooldown, and the game manages the projectiles after they are created.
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
     * projectile radius of five.
     *
     * @param x initial horizontal position
     * @param y initial vertical position
     * @param velocity horizontal displacement per move
     * @param RightXBoundVal maximum horizontal position
     * @param LeftXBoundVal minimum horizontal position
     * @param projectileVelocity vertical speed of created projectiles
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

    /** @return the configured number of shots per second */
    public int getFireRate() {
        return fireRate;
    }

    /** @return the left horizontal movement bound */
    public int getLeftXBound() {
        return LeftXBound;
    }

    /** @return the radius assigned to new projectiles */
    public int getProjectileRadius() {
        return projectileRadius;
    }

    /** @return the speed assigned to new projectiles */
    public int getProjectileSpeed() {
        return projectileSpeed;
    }

    /** @return the right horizontal movement bound */
    public int getRightXBound() {
        return RightXBound;
    }

    /** @return the horizontal displacement per move */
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


    /* don't need for Spaceship class
    public void setRadius(int r){
        radius = r;
    }
    public int getRadius(){
        return radius;
    }
    */
    /**
     * Adds speed to x and caps it at the right bound, or subtracts speed and
     * floors it at the left bound. These correspond to right and left movement
     * when speed is nonnegative.
     *
     * @param LeftRightBool {@code true} to add speed, {@code false} to subtract it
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
     * Stores the firing rate without validation. A positive rate gives a
     * meaningful cooldown, and zero causes subsequent shooting to throw.
     *
     * @param rate shots per second used to calculate future cooldowns
     */
    public void setFireRate(final int rate) {
        fireRate = rate;
    }

    /** @param bound new left horizontal movement bound */
    public void setLeftXBound(final int bound) {
        LeftXBound = bound;
    }

    /** @param radius radius to assign to new projectiles */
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
     * of its horizontal position if the firing cooldown has elapsed. Cooldown
     * uses monotonic elapsed time and the current firing rate, and continues
     * while gameplay is paused. Only a successful shot restarts the cooldown.
     *
     * @return a new projectile, or {@code null} if the ship is on cooldown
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
