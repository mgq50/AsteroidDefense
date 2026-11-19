package com.cs321team1.asteroiddefense;

/** Holds the player's lives, score, and {@link Spaceship}. */
public class Player {

    private int lives;
    private int score;

    private final Spaceship playerShip;

    /**
     * Creates a player with the given lives and score and a default spaceship.
     *
     * @param numLives initial number of lives
     * @param totalScore initial score
     */
    public Player(final int numLives, final int totalScore) {
        lives = numLives;
        score = totalScore;

        playerShip = new Spaceship(400, 512, 8, 762, 37, 8);
    }

    /** @return the current number of lives */
    public int getLives() {
        return lives;
    }

    /** @return the player's spaceship */
    public Spaceship getPlayerShip() {
        return playerShip;
    }

    /** @return the current score */
    public int getScore() {
        return score;
    }

    /** @param numLives new number of lives */
    public void setLives(final int numLives) {
        lives = numLives;
    }

    /** @param totalScore new score */
    public void setScore(final int totalScore) {
        score = totalScore;
    }

    /**
     * Sets the spaceship's position.
     *
     * @param x horizontal position
     * @param y vertical position
     */
    public void setShipPosition(final int x, final int y) {
        playerShip.setXPosition(x);
        playerShip.setYPosition(y);
    }

    /**
     * Attempts to create a projectile through {@link Spaceship#shootProjectile()}.
     *
     * @return the new projectile, or {@code null} while the ship is on cool-down
     */
    public Projectile shootProjectile() {
        return playerShip.shootProjectile();
    }
}
