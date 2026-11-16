package com.cs321team1.asteroiddefense;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/**
 * Holds the player's lives, score, and spaceship. Gameplay uses
 * {@link #shootProjectile()} to obtain projectiles for the game panel, but the
 * legacy key listener attempts a shot but does not retain its projectile.
 */
public class Player implements KeyListener {

    public int lives;
    public int score;
    public char input;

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

    /**
     * Attempts to shoot when Space is pressed, discarding any resulting
     * projectile. The ship's firing cool-down still applies.
     *
     * @param e key event to process
     */
    @Override
    public void keyPressed(final KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            playerShip.shootProjectile();
        }
    }

    /**
     * Ignores key releases.
     *
     * @param e key release event
     */
    @Override
    public void keyReleased(final KeyEvent e) {
        //Not needed here
    }

    /**
     * Ignores typed-key events.
     *
     * @param e typed-key event
     */
    @Override
    public void keyTyped(final KeyEvent e) {
        //Not needed here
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
     * Attempts a shot and discards the resulting projectile, if any. A
     * successful attempt still starts the spaceship's firing cool-down.
     */
    public void attemptProjectileShot() {
        playerShip.shootProjectile();
    }

    /**
     * Attempts to create a projectile using the spaceship's firing cool-down.
     *
     * @return the new projectile, or {@code null} while the ship is on cool-down
     */
    public Projectile shootProjectile() {
        return playerShip.shootProjectile();
    }
}
