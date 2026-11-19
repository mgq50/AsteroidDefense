package com.cs321team1.asteroiddefense;

/**
 * Base class holding position, speed, and radius for game entities.
 * Subclasses define how these values are initialized and used for movement
 * and collisions. {@link Asteroid Asteroids} and {@link Projectile projectiles}
 * use the radius for collision detection, but the {@link Spaceship} does not.
 */
abstract class Entity {

    /** Horizontal position in the game area. */
    protected int xPosition;

    /** Vertical position in the game area. */
    protected int yPosition;

    /** Movement amount interpreted by the subclass. */
    protected int speed;

    /** Collision radius when used by the subclass. */
    protected int radius;
}
