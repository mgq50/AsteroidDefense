package com.cs321team1.asteroiddefense;

/**
 * Provides fixed parameters for the game world.
 */
final class GameRules {

    static final int WIDTH = 900;
    static final int HEIGHT = 600;
    static final int INITIAL_LIVES = 5;
    static final double GROUND_FRACTION = 0.85;
    static final int SHIP_SIZE = 75;
    static final int PROJECTILE_SIZE = 20;
    static final int TICK_MILLIS = 16;
    static final double SPAWN_INTERVAL = 0.65;

    private GameRules() {}
}
