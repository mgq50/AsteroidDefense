package com.cs321team1.asteroiddefense;
import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.Iterator;
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 * 10.21.26 -> added stopSpawning()
 * @author Micah
 */
public class AsteroidContainer {
    private double AsteroidSpawnRate = .65;
    private final double MAX_SPAWN_RATE = 0.95;
    private final double SPAWN_RATE_INCREMENT = 0.05;
    private final long DIFFICULTY_INTERVAL_SECONDS = 15;
    
    private long gameStartTime;
    private boolean spawningStarted = false;
    
    
    
    int minSpeed, maxSpeed;// probably can delete
    int LeftXBound;
    int RightXBound;
    int YTopOfScreen;
    int YBottomOfScreen;

    int minRadius = 20, maxRadius = 50;//CHANGE THIS LINE TO CHANGE THE SIZE OF ASTEROIDS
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
    
    public ArrayList<Projectile> checkAndDeleteCollisions(ArrayList<Projectile> projectileList, Player player){
        int collisionIdx;
        
        ArrayList<Integer> Projectile2DeleteIdxs = new ArrayList<>();
        
        for(int projectileIdx = 0; projectileIdx < projectileList.size(); projectileIdx++){
            collisionIdx = projectileList.get(projectileIdx).detectCollision(asteroidList);
            if (collisionIdx != -1){
                Asteroid asteroid = asteroidList.get(collisionIdx);
                
                if (!asteroid.isExploded()){
                    int points = (int) asteroid.getScore();
                    
                    player.setScore(player.getScore() + points);
                    
                    asteroid.explode();
                    Projectile2DeleteIdxs.add(projectileIdx);
                }
            }
        }
        for (int idx = Projectile2DeleteIdxs.size()-1; idx >= 0; idx--){
            projectileList.remove((int) Projectile2DeleteIdxs.get(idx));
        }
        asteroidList.removeIf(Asteroid::shouldBeRemoved);
        return projectileList;
    }
    
    
    public void startSpawning(){
        if (spawningStarted){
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
        
        AsteroidSpawnRate = Math.min(MAX_SPAWN_RATE, 0.65 + difficultyLevel * SPAWN_RATE_INCREMENT);
        
        long spawningInterval = (long) ((1.0 / AsteroidSpawnRate) * 1_000_000_000L);
        
        spawnTimer.schedule(() -> {
            addAsteroid();
            scheduleNextAsteroid();
        }, spawningInterval, TimeUnit.NANOSECONDS);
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
    public synchronized int updateAsteroidPositions(){
        
        int hits = 0;

        Iterator<Asteroid> iterator = asteroidList.iterator();

        while (iterator.hasNext()) {
            Asteroid asteroid = iterator.next();
            if (asteroid.shouldBeRemoved()){
                iterator.remove();
                continue;
            }
            
            if (!asteroid.isExploded()){
                asteroid.move();
                
                if (asteroid.getYPosition() >= YBottomOfScreen) {
                    iterator.remove();
                    hits++;
                }
            }

            
    }

    return hits;
}
    
    
    public synchronized ArrayList<Asteroid> getAsteroidList() {
        return new ArrayList<Asteroid>(asteroidList);
    }

}
