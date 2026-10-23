package com.cs321team1.asteroiddefense;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Objects;
import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;

/** Gameplay card; PlayGame owns navigation and the game state. */
public class GamePanel extends JPanel {

    private static final int SHIP_SIZE = 75;
    private final ArrayList<Projectile> projectiles = new ArrayList<>();
    private final Timer gameTimer;
    private AsteroidContainer asteroidContainer;
    private Player player = new Player(5, 0);
    private BufferedImage background;
    private BufferedImage ship;
    private BufferedImage earth;
    private BufferedImage redHeart;
    private BufferedImage bullet;
    private Font scoreFont = new Font(Font.SANS_SERIF, Font.BOLD, 24);
    private boolean active;
    private boolean paused;
    private boolean leftHeld;
    private boolean aHeld;
    private boolean rightHeld;
    private boolean dHeld;
    private boolean fireHeld;
    private BufferedImage asteroidImage;
    private BufferedImage explodedAsteroidImage;
    private BufferedImage greyHeart;
    private final Runnable onGameOver;

    public GamePanel(Runnable onTogglePause, Runnable onGameOver) {
        Objects.requireNonNull(onGameOver, "onGameOver");
        Objects.requireNonNull(onTogglePause, "onTogglePause");
        background = loadImage("stars_background.png");
        ship = loadImage("ship.png");
        earth = loadImage("earth.png");
        redHeart = loadImage("red_heart.png");
        bullet = loadImage("bullet.png");
        asteroidImage = loadImage("asteroid.png");
        greyHeart = loadImage("grey_heart.png");
        explodedAsteroidImage = loadImage("exploded_asteroid.png");
        this.onGameOver = onGameOver;
        
        //creating asteroid container
        asteroidContainer = new AsteroidContainer(
            2, 
            5, 
            20, 
            780,
            0,
            600
        );
        
        try (InputStream font = getClass().getResourceAsStream("/fonts/Orbitron-ExtraBold.ttf")) {
            if (font != null) {
                scoreFont = Font.createFont(Font.TRUETYPE_FONT, font).deriveFont(Font.BOLD, 24f);
            }
        } catch (FontFormatException | IOException e) {
            e.printStackTrace();
        }

        bindKey("pressed LEFT", "leftPressed", () -> leftHeld = true);
        bindKey("released LEFT", "leftReleased", () -> leftHeld = false);
        bindKey("pressed A", "aPressed", () -> aHeld = true);
        bindKey("released A", "aReleased", () -> aHeld = false);
        bindKey("pressed RIGHT", "rightPressed", () -> rightHeld = true);
        bindKey("released RIGHT", "rightReleased", () -> rightHeld = false);
        bindKey("pressed D", "dPressed", () -> dHeld = true);
        bindKey("released D", "dReleased", () -> dHeld = false);
        bindKey("pressed SPACE", "firePressed", () -> fireHeld = true);
        bindKey("released SPACE", "fireReleased", () -> fireHeld = false);
        bindKey("released ESCAPE", "togglePause", onTogglePause);

        gameTimer = new Timer(16, event -> updateGame());
       
    }

    private BufferedImage loadImage(String name) {
        try {
            return ImageIO.read(getClass().getResource("/images/" + name));
        } catch (IOException | IllegalArgumentException e) {
            e.printStackTrace();
            return null;
        }
    }

    /** Resets a round without starting updates until the gameplay card is active. */
    public void startNewGame() {
        gameTimer.stop();
        active = false;
        paused = false;
        resetInput();
        projectiles.clear();
        asteroidContainer.stopSpawning();
        
        asteroidContainer = new AsteroidContainer(
            2, 4, 20, 880, 0, 600
        );
        
        player = new Player(5, 0);
        int width = getWidth() > 0 ? getWidth() : 900;
        int height = getHeight() > 0 ? getHeight() : 600;
        player.setShipPosition(width / 2, (int) (height * 0.85));
        updateShipBounds();
        repaint();
    }

    /** Enables updates only while the gameplay card is selected. */
    public void setActive(boolean active) {
        this.active = active;
        resetInput();
        
        if (active && !paused) {
            asteroidContainer.startSpawning();         
        } else {
            asteroidContainer.stopSpawning();
        }
        
        updateTimer();
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
        resetInput();
        updateTimer();
        repaint();
    }

    private void updateTimer() {
        if (active && !paused) {
            gameTimer.start();
        } else {
            gameTimer.stop();
        }
    }

    private void updateShipBounds() {
        int width = getWidth() > 0 ? getWidth() : 900;
        Spaceship playerShip = player.getPlayerShip();
        int left = SHIP_SIZE / 2;
        int right = Math.max(left, width - (SHIP_SIZE - left));
        playerShip.setLeftXBound(left);
        playerShip.setRightXBound(right);
        playerShip.setXPosition(Math.max(left, Math.min(right, playerShip.getXPosition())));
    }

    private void updateGame() {
        // Also guards against timer events queued just before a state change.
        if (!active || paused) {
            return;
        }
        updateShipBounds();
        Spaceship playerShip = player.getPlayerShip();
        if (isLeftHeld() && !isRightHeld()) {
            playerShip.move(false);
        } else if (isRightHeld() && !isLeftHeld()) {
            playerShip.move(true);
        }
        if (isFireHeld()) {
            Projectile projectile = player.shootProjectile();
            if (projectile != null) {
                projectiles.add(projectile);
            }
        }
        
        Iterator<Projectile> iterator = projectiles.iterator();
        
        while (iterator.hasNext()) {
            Projectile projectile = iterator.next();
            projectile.move();
            if (projectile.getYPosition() + 20 < 0) {
                iterator.remove();
            }
        }
        
        asteroidContainer.checkAndDeleteCollisions(projectiles, player);
        int hits = asteroidContainer.updateAsteroidPositions();
        
        if (hits > 0) {
            player.setLives(Math.max(0, player.getLives() - hits));
            
            if (player.getLives() == 0) {
                active = false;
                gameTimer.stop();
                asteroidContainer.stopSpawning();
                resetInput();
                onGameOver.run();
                return;
            }
        }
        repaint();
    }

    @Override
    /*
    DRAWINGGGG
    */
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (background != null) {
            g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
        }
        if (earth != null) {
            g.drawImage(earth, -90, (int) (getHeight() * 0.85), getWidth() + 180, 400, this);
        }
        Spaceship playerShip = player.getPlayerShip();
        if (ship != null) {
            g.drawImage(ship, playerShip.getXPosition() - SHIP_SIZE / 2,
                playerShip.getYPosition() - SHIP_SIZE / 2, SHIP_SIZE, SHIP_SIZE, this);
        }
        
        //score tracker
        g.setFont(scoreFont);
        g.setColor(Color.WHITE);
        g.drawString("SCORE: " + player.getScore(), 20, 35);
        
        //drawing hearts
        for (int i = 0; i < 5; i++) {
            BufferedImage heartImage;
            
            if (i < player.getLives()) {
                heartImage = redHeart;
            } else {
                heartImage = greyHeart;
            }
            
            if (heartImage != null) {
                g.drawImage(
                    heartImage,
                    20 + i * 50,
                    getHeight() - 50,
                    45, 
                    45, 
                    this
                );
            }
        }
        
        if (bullet != null) {
            for (Projectile projectile : projectiles) {
                g.drawImage(bullet, projectile.getXPosition() - projectile.getRadius(),
                    projectile.getYPosition() - projectile.getRadius(), 20, 20, this);
            }
        }
        
        if (asteroidImage != null) {
            for (Asteroid asteroid : asteroidContainer.getAsteroidList()) {
                int radius = asteroid.getRadius();
                
                BufferedImage image = asteroid.isExploded()
                        ? explodedAsteroidImage
                        : asteroidImage;
                       
                if (image != null) {
                    g.drawImage(
                        image,
                        asteroid.getXPosition() - radius,
                        asteroid.getYPosition() - radius,
                        radius * 2,
                        radius * 2,
                        this
                    );
                }
            }
        }
        if (paused) {
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(Color.WHITE);
            g.setFont(g.getFont().deriveFont(32f));
            String message = "Paused";
            int x = (getWidth() - g.getFontMetrics().stringWidth(message)) / 2;
            g.drawString(message, x, getHeight() / 2);
        }
    }

    private void bindKey(String keystroke, String actionName, Runnable action) {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(keystroke), actionName);
        getActionMap().put(actionName, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                action.run();
            }
        });
    }

    public boolean isLeftHeld() {
        return leftHeld || aHeld;
    }

    public boolean isRightHeld() {
        return rightHeld || dHeld;
    }

    public boolean isFireHeld() {
        return fireHeld;
    }

    /** Resets all held gameplay keys on screen changes and focus loss. */
    public void resetInput() {
        leftHeld = false;
        aHeld = false;
        rightHeld = false;
        dHeld = false;
        fireHeld = false;
    }
    
    public int getScore() {
        return player.getScore();
    }
}
