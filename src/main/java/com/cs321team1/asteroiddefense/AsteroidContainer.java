package com.cs321team1.asteroiddefense;
import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 * 10.21.26 -> added stopSpawning()
 * @author Micah
 */
public class AsteroidContainer {
    private double AsteroidSpawnRate = .75;
    private double AsteroidSpawnRate = .68;
    private boolean spawningStarted = false;
    int minSpeed, maxSpeed;// probably can delete
    int LeftXBound;
    int RightXBound;
    int YTopOfScreen;
    int YBottomOfScreen;

    int minRadius = 5, maxRadius = 20;//CHANGE THIS LINE TO CHANGE THE SIZE OF ASTEROIDS
    int minRadius = 15, maxRadius = 40;//CHANGE THIS LINE TO CHANGE THE SIZE OF ASTEROIDS
    private ScheduledExecutorService spawnTimer;
    private final AsteroidSpawner spawner;
    private final ArrayList<Asteroid> asteroidList = new ArrayList<>();
    //constructor
    public AsteroidContainer(int minVelocity, int maxVelocity, int LXBND, int RXBND, int topScreenY, int bottomScreenY){
        minSpeed = minVelocity;
        maxSpeed = maxVelocity;
        LeftXBound = LXBND;
        RightXBound = RXBND;
        YTopOfScreen = topScreenY;
        YBottomOfScreen = bottomScreenY;
        spawner = new AsteroidSpawner(minVelocity, maxVelocity, LXBND, RXBND, minRadius, maxRadius, topScreenY);
    }
    public void addAsteroid(){
        Asteroid newAsteroid;
        int failureCounter = 0;
        while (failureCounter < 15){//15 is the number of allowed failures to make an asteroid before it gets skipped
            newAsteroid = spawner.spawnAsteroid();
            boolean success = ensureNoAsteroidClipping(newAsteroid);
            if (success == true){
                //System.out.println("Spawning asteroid at " + System.nanoTime()/(1_000_000_000L));
                asteroidList.add(newAsteroid);
                return;
            }
            failureCounter++;
        }
        //System.out.println("Failed Spawning asteroid at " + System.nanoTime()/(1_000_000_000L));
    }
    public ArrayList<Projectile> checkAndDeleteCollisions(ArrayList<Projectile> projectileList){
        int collisionIdx;
        ArrayList<Integer> Projectile2DeleteIdxs = new ArrayList<>();
        for(int projectileIdx = 0; projectileIdx < projectileList.size(); projectileIdx++){
            collisionIdx = projectileList.get(projectileIdx).detectCollision(asteroidList);
            if (collisionIdx != -1){
                // FIX: update the score before removing
                asteroidList.remove(collisionIdx);
                Projectile2DeleteIdxs.add(projectileIdx);
            }
        }
        for (int idx = Projectile2DeleteIdxs.size()-1; idx >= 0; idx--){
            projectileList.remove((int) Projectile2DeleteIdxs.get(idx));
        }
        return projectileList;
    }
    public void startSpawning(){
        if (spawningStarted == true){
            System.out.println("WARNING: called startSpawning() twice.");
            return;
        }
        spawningStarted = true;
        long spawningInterval = (long) ((1.0/AsteroidSpawnRate)*1_000_000_000L);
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
    public void stopSpawning(){
        if (spawnTimer != null){
            spawnTimer.shutdownNow();
            spawningStarted = false;
            spawnTimer = null;
        }
    }
    private boolean ensureNoAsteroidClipping(Asteroid newAsteroid){
        int xPosition = newAsteroid.getXPosition();
        int yPosition = newAsteroid.getYPosition();
        int radius = newAsteroid.getRadius();
        double dx, dy, totalD;
        for(int asteroidIdx = 0; asteroidIdx < asteroidList.size(); asteroidIdx++){
            dx = xPosition - asteroidList.get(asteroidIdx).getXPosition();
            dy = yPosition - asteroidList.get(asteroidIdx).getYPosition();
            totalD = Math.sqrt(dx*dx+dy*dy);

            if (totalD <= radius + asteroidList.get(asteroidIdx).getRadius()){
            //if the total distance between the new asteroid and any other asteroid is less than the sum of their radii, it clips and should be redone
                return false;//return false if the new asteroid position fails
            }
        }
        return true;// return true if the new asteroid doesn't clip any other asteroid
    }
    public boolean[] updateAsteroidPositions(){
        boolean[] hitPlanet = new boolean[asteroidList.size()];
        for(int idx = 0; idx < asteroidList.size();idx++){
            asteroidList.get(idx).move();
            hitPlanet[idx] = asteroidList.get(idx).getYPosition() >= YBottomOfScreen;
            //if the asteroid hit the bottom of the game screen, then it is true
            //if all are false, the game continues.
        }
        return hitPlanet;
    }
    
    public ArrayList<Asteroid> getAsteroidList() {
        return asteroidList;
    }
}
