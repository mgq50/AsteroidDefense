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

    private double SpawnRate;
    private final double MAX_SPAWN_RATE = 0.95;
    private final double SPAWN_RATE_INCREMENT = 0.05;
    private final long DIFFICULTY_INTERVAL_SECONDS = 15;
    private long gameStartTime;
    private boolean spawningStarted = false;
    int LeftXBound;
    int RightXBound;
    int YBottomOfScreen;

    // Bounds used for the radii of newly spawned asteroids.
    int minRadius = 20,
        maxRadius = 50;
    private ScheduledExecutorService spawnTimer;
    private final AsteroidSpawner spawner;
    private final ArrayList<Asteroid> asteroidList = new ArrayList<>();

    /**
     * Creates a container and configures its asteroid spawner.
     *
     * @param minVelocity minimum asteroid speed
     * @param maxVelocity maximum asteroid speed
     * @param LXBND left horizontal spawning bound
     * @param RXBND right horizontal spawning bound
     * @param topScreenY vertical spawning position
     * @param bottomScreenY vertical position at which an asteroid counts as a hit
     */
    public AsteroidContainer(
        final int minVelocity,
        final int maxVelocity,
        final int LXBND,
        final int RXBND,
        final int topScreenY,
        final int bottomScreenY
    ) {
        LeftXBound = LXBND;
        RightXBound = RXBND;
        YBottomOfScreen = bottomScreenY;
        spawner = new AsteroidSpawner(
            //creates the class AsteroidSpawner with necessary values 
            //so we can call for a new asteroid to spawn whenver we need it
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
     * Attempts to spawn and add a non-overlapping asteroid, giving up after
     * 15 unsuccessful attempts.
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
     * @return a new shallow list containing the current asteroid objects
     */
    public synchronized ArrayList<Asteroid> getAsteroidList() {
        return new ArrayList<>(asteroidList);
    }

    /**
     * Processes projectile collisions, awarding points and exploding newly hit
     * asteroids. Removes the projectiles that caused those explosions and any
     * asteroids whose explosion delay has elapsed.
     *
     * @param projectileList projectiles to check and modify in place
     * @param player player whose score is updated for asteroid hits
     * @return the same projectile list, with projectiles that newly exploded
     *     an asteroid removed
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
     * Allows other functions to tell the program to start spawning asteroids
     * on the scheduled interval
     */
    public void startSpawning() {
        if (spawningStarted) {
            System.out.println("WARNING: called startSpawning() twice.");
            return;
        }

        spawningStarted = true;

        gameStartTime = System.nanoTime();

        spawnTimer = Executors.newSingleThreadScheduledExecutor();

        scheduleNextAsteroid();
    }

    private void scheduleNextAsteroid() {
        if (spawnTimer == null || spawnTimer.isShutdown()) {
            return;
        }

        long elapsedSeconds = TimeUnit.NANOSECONDS.toSeconds(
            System.nanoTime() - gameStartTime
        );

        long difficultyLevel = elapsedSeconds / DIFFICULTY_INTERVAL_SECONDS;

        SpawnRate = Math.min(
            MAX_SPAWN_RATE, GameRules.SPAWN_INTERVAL + difficultyLevel * SPAWN_RATE_INCREMENT
        );

        long spawningInterval = (long) ((1.0 / SpawnRate) *
            1_000_000_000L);

        spawnTimer.schedule(
            () -> {
                addAsteroid();
                scheduleNextAsteroid();
            },
            spawningInterval,
            TimeUnit.NANOSECONDS
        );
    }
    /**
     * Allows other functions to tell the program to stop spawning asteroids
     * on the scheduled interval
     */
    public void stopSpawning() {
        if (spawnTimer != null) {
            spawnTimer.shutdownNow();
            spawningStarted = false;
            spawnTimer = null;
        }
    }

    /**
     * Moves unexploded asteroids, removes those that reach the bottom, and
     * removes exploded asteroids whose explosion delay has elapsed.
     *
     * @return the number of unexploded asteroids that reached the bottom
     * each one that reached the bottom reduces the number of lives the player has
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
                if (asteroid.getXPosition() >= RightXBound){
                    asteroid.setXPosition(RightXBound);//if the asteroid hits the right bound, set its Xposition there and reverse direction
                    asteroid.setXSpeed(-1*asteroid.getXSpeed());
                }
                else if (asteroid.getXPosition() <= LeftXBound){
                    asteroid.setXPosition(LeftXBound);//if the asteroid hits the left bound, set its Xposition there and reverse direction
                    asteroid.setXSpeed(-1*asteroid.getXSpeed());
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
