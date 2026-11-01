package com.cs321team1.asteroiddefense;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Manages asteroid spawning, movement, and projectile collisions for the game.
 */
public class AsteroidContainer {

    private final double AsteroidSpawnRate = .65;
    private boolean spawningStarted = false;
    int minSpeed, maxSpeed;
    int LeftXBound;
    int RightXBound;
    int YTopOfScreen;
    int YBottomOfScreen;

    // Bounds used for the radii of newly spawned asteroids.
    int minRadius = 20,
        maxRadius = 50;
    private ScheduledExecutorService spawnTimer;
    private final AsteroidSpawner spawner;
    private final ArrayList<Asteroid> asteroidList = new ArrayList<>();

    /**
     * Creates a container with asteroid radii from 20 through 50, inclusive.
     * Configuration is not validated here. The range and placement requirements
     * documented by {@link AsteroidSpawner} must hold for spawning to complete.
     *
     * @param minVelocity minimum asteroid speed, inclusive
     * @param maxVelocity maximum asteroid speed, inclusive
     * @param LXBND exclusive left bound for an asteroid's horizontal edge
     * @param RXBND exclusive right bound for an asteroid's horizontal edge
     * @param topScreenY initial vertical position of an asteroid's center
     * @param bottomScreenY inclusive center-y threshold for counting a hit after movement
     */
    public AsteroidContainer(
        final int minVelocity,
        final int maxVelocity,
        final int LXBND,
        final int RXBND,
        final int topScreenY,
        final int bottomScreenY
    ) {
        minSpeed = minVelocity;
        maxSpeed = maxVelocity;
        LeftXBound = LXBND;
        RightXBound = RXBND;
        YTopOfScreen = topScreenY;
        YBottomOfScreen = bottomScreenY;
        spawner = new AsteroidSpawner(
            minVelocity,
            maxVelocity,
            LXBND,
            RXBND,
            minRadius,
            maxRadius,
            topScreenY
        );
    }

    /**
     * Tries up to 15 candidate placements, adding at most one asteroid that
     * neither overlaps nor touches an existing asteroid. Returns without adding
     * one if all candidates are rejected. This limit does not bound the retries
     * used to generate each candidate's horizontal position.
     */
    public void addAsteroid() {
        Asteroid newAsteroid;
        int failureCounter = 0;
        while (failureCounter < 15) {
            newAsteroid = spawner.spawnAsteroid();
            final boolean success = canPlaceAsteroid(newAsteroid);
            if (success == true) {
                asteroidList.add(newAsteroid);
                return;
            }
            failureCounter++;
        }
    }

    /**
     * Returns a shallow snapshot of the current asteroid list.
     *
     * @return a new list containing the current asteroid objects
     */
    public synchronized ArrayList<Asteroid> getAsteroidList() {
        return new ArrayList<Asteroid>(asteroidList);
    }

    /**
     * Checks each projectile against its first overlapping or touching asteroid,
     * including exploded asteroids. Awards points and removes the projectile only
     * if that collision newly explodes the asteroid. Removes expired exploded
     * asteroids after processing all projectiles.
     *
     * @param projectileList projectiles to check and modify in place
     * @param player player whose score is updated for asteroid hits
     * @return the supplied list, with projectiles that newly exploded an asteroid removed
     */
    public ArrayList<Projectile> processProjectileCollisions(
        final ArrayList<Projectile> projectileList,
        final Player player
    ) {
        int collisionIdx;

        final ArrayList<Integer> Projectile2DeleteIdxs = new ArrayList<>();

        for (
            int projectileIdx = 0;
            projectileIdx < projectileList.size();
            projectileIdx++
        ) {
            collisionIdx = projectileList
                .get(projectileIdx)
                .findCollidingAsteroidIndex(asteroidList);
            if (collisionIdx != -1) {
                final Asteroid asteroid = asteroidList.get(collisionIdx);

                if (!asteroid.isExploded()) {
                    final int points = (int) asteroid.getScore();

                    player.setScore(player.getScore() + points);

                    asteroid.explode();
                    Projectile2DeleteIdxs.add(projectileIdx);
                }
            }
        }
        for (int idx = Projectile2DeleteIdxs.size() - 1; idx >= 0; idx--) {
            projectileList.remove((int) Projectile2DeleteIdxs.get(idx));
        }
        asteroidList.removeIf(Asteroid::shouldBeRemoved);
        return projectileList;
    }

    /**
     * Starts periodic asteroid spawning. If spawning is already active, logs
     * a warning and leaves the existing schedule unchanged.
     */
    public void startSpawning() {
        if (spawningStarted == true) {
            System.out.println("WARNING: called startSpawning() twice.");
            return;
        }
        spawningStarted = true;
        final long spawningInterval = (long) ((1.0 / AsteroidSpawnRate) *
            1_000_000_000L);
        spawnTimer = Executors.newSingleThreadScheduledExecutor();
        spawnTimer.scheduleAtFixedRate(
            () -> {
                addAsteroid();
            },
            spawningInterval,
            spawningInterval,
            TimeUnit.NANOSECONDS
        );
    }

    /**
     * Requests immediate shutdown of the spawning schedule if one is active.
     * Does not wait for an executing spawn attempt to finish or clear existing
     * asteroids. Spawning can be restarted with {@link #startSpawning()}.
     */
    public void stopSpawning() {
        if (spawnTimer != null) {
            spawnTimer.shutdownNow();
            spawningStarted = false;
            spawnTimer = null;
        }
    }

    /**
     * Moves each unexploded asteroid once, then removes and counts those whose
     * center y-coordinate is at least the bottom threshold. Radius does not affect
     * this check. Also removes exploded asteroids whose removal delay has elapsed.
     *
     * @return the number of unexploded asteroids removed at the bottom threshold
     */
    public synchronized int updateAsteroidPositions() {
        int hits = 0;

        final Iterator<Asteroid> iterator = asteroidList.iterator();

        while (iterator.hasNext()) {
            final Asteroid asteroid = iterator.next();
            if (asteroid.shouldBeRemoved()) {
                iterator.remove();
                continue;
            }

            if (!asteroid.isExploded()) {
                asteroid.move();

                if (asteroid.getYPosition() >= YBottomOfScreen) {
                    iterator.remove();
                    hits++;
                }
            }
        }

        return hits;
    }

    /**
     * Checks whether a candidate asteroid is separate from all existing
     * asteroids. Touching edges also prevent placement.
     *
     * @param newAsteroid candidate to check
     * @return {@code true} if the candidate can be placed
     */
    private boolean canPlaceAsteroid(final Asteroid newAsteroid) {
        final int xPosition = newAsteroid.getXPosition();
        final int yPosition = newAsteroid.getYPosition();
        final int radius = newAsteroid.getRadius();
        double dx, dy, totalD;
        for (
            int asteroidIdx = 0;
            asteroidIdx < asteroidList.size();
            asteroidIdx++
        ) {
            dx = xPosition - asteroidList.get(asteroidIdx).getXPosition();
            dy = yPosition - asteroidList.get(asteroidIdx).getYPosition();
            totalD = Math.sqrt(dx * dx + dy * dy);

            if (totalD <= radius + asteroidList.get(asteroidIdx).getRadius()) {
                return false;
            }
        }
        return true;
    }
}
