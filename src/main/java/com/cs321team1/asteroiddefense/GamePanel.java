package com.cs321team1.asteroiddefense;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics;
import java.awt.Graphics2D;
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

/**
 * Displays and updates a gameplay round, including player input, projectiles,
 * asteroids, score, and lives. {@link PlayGame} owns screen navigation and
 * controls when this panel is active or paused.
 */
public class GamePanel extends JPanel {

    private static final int SHIP_SIZE = GameRules.SHIP_SIZE;
    private final ArrayList<Projectile> projectiles = new ArrayList<>();
    private final Timer gameTimer;
    private AsteroidContainer asteroidContainer;
    private Player player = new Player(GameRules.INITIAL_LIVES, 0);
    private final BufferedImage background;
    private final BufferedImage ship;
    private final BufferedImage earth;
    private final BufferedImage redHeart;
    private final BufferedImage bullet;
    private Font scoreFont = new Font(Font.SANS_SERIF, Font.BOLD, 24);
    private boolean active;
    private boolean paused;
    private boolean leftHeld;
    private boolean aHeld;
    private boolean rightHeld;
    private boolean dHeld;
    private boolean fireHeld;
    private final BufferedImage asteroidImage;
    private final BufferedImage explodedAsteroidImage;
    private final BufferedImage greyHeart;
    private final Runnable onGameOver;

    /**
     * Creates the gameplay panel, loads its assets, and binds its controls.
     * Updates do not begin until the panel is made active.
     *
     * @param onTogglePause action invoked when Escape is released
     * @param onGameOver action invoked when the player loses all lives
     * @throws NullPointerException if either action is {@code null}
     */
    public GamePanel(final Runnable onTogglePause, final Runnable onGameOver) {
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
        asteroidContainer = new AsteroidContainer(2, 5, 20, 780, 0, 600);

        try (
            InputStream font = getClass().getResourceAsStream(
                "/fonts/Orbitron-ExtraBold.ttf"
            )
        ) {
            if (font != null) {
                scoreFont = Font.createFont(
                    Font.TRUETYPE_FONT,
                    font
                ).deriveFont(Font.BOLD, 24f);
            }
        } catch (FontFormatException | IOException e) {
            e.printStackTrace();
        }

        // binding keys for movement and shooting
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

        gameTimer = new Timer(GameRules.TICK_MILLIS, event -> updateGame());
    }

    /** @return the current player's score */
    public int getScore() {
        return player.getScore();
    }

    /** @return whether the fire key is held */
    public boolean isFireHeld() {
        return fireHeld;
    }

    /** @return whether the left arrow or A key is held */
    public boolean isLeftHeld() {
        return leftHeld || aHeld;
    }

    /** @return whether the right arrow or D key is held */
    public boolean isRightHeld() {
        return rightHeld || dHeld;
    }

    /** Resets all held gameplay keys on screen changes and focus loss. */
    public void resetInput() {
        leftHeld = false;
        aHeld = false;
        rightHeld = false;
        dHeld = false;
        fireHeld = false;
    }

    /**
     * Sets whether the gameplay card is active, clears held input, and updates
     * the spawning schedule and game timer according to the paused state.
     *
     * @param active whether the gameplay card is active
     */
    public void setActive(final boolean active) {
        this.active = active;
        resetInput();

        if (active && !paused) {
            asteroidContainer.startSpawning();
        } else {
            asteroidContainer.stopSpawning();
        }

        updateTimer();
    }

    /**
     * Sets the paused state, clears held input, updates the game timer, and
     * repaints the panel. The spawning schedule is updated by {@link #setActive}.
     *
     * @param paused whether gameplay updates should be paused
     */
    public void setPaused(final boolean paused) {
        this.paused = paused;
        resetInput();
        updateTimer();
        repaint();
    }

    /**
     * Resets the player, projectiles, and asteroid container for a new round.
     * The panel remains inactive until {@link #setActive(boolean)} is called.
     */
    public void startNewGame() {
        gameTimer.stop();
        active = false;
        paused = false;
        resetInput();
        projectiles.clear();
        asteroidContainer.stopSpawning();

        asteroidContainer = new AsteroidContainer(2, 4, 20, 880, 0, 600);

        player = new Player(GameRules.INITIAL_LIVES, 0);
        final int width = getWidth() > 0 ? getWidth() : GameRules.WIDTH;
        final int height = getHeight() > 0 ? getHeight() : GameRules.HEIGHT;
        player.setShipPosition(
            width / 2,
            (int) (height * GameRules.GROUND_FRACTION)
        );
        updateShipBounds();
        repaint();
    }

    /**
     * Draws the game world, score, lives, and pause overlay when applicable.
     *
     * @param g graphics context supplied by Swing
     */
    @Override
    protected void paintComponent(final Graphics g) {
        super.paintComponent(g);
        if (background != null) {
            g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
        }
        if (earth != null) {
            g.drawImage(
                earth,
                -90,
                (int) (getHeight() * GameRules.GROUND_FRACTION),
                getWidth() + 180,
                400,
                this
            );
        }
        final Spaceship playerShip = player.getPlayerShip();
        if (ship != null) {
            g.drawImage(
                ship,
                playerShip.getXPosition() - SHIP_SIZE / 2,
                playerShip.getYPosition() - SHIP_SIZE / 2,
                SHIP_SIZE,
                SHIP_SIZE,
                this
            );
        }

        //score tracker
        g.setFont(scoreFont);
        g.setColor(Color.WHITE);
        g.drawString("SCORE: " + player.getScore(), 20, 35);

        //drawing hearts
        for (int i = 0; i < GameRules.INITIAL_LIVES; i++) {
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
            for (final Projectile projectile : projectiles) {
                g.drawImage(
                    bullet,
                    projectile.getXPosition() - projectile.getRadius(),
                    projectile.getYPosition() - projectile.getRadius(),
                    20,
                    20,
                    this
                );
            }
        }

        if (asteroidImage != null) {
            for (final Asteroid asteroid : asteroidContainer.getAsteroidList()) {
                final int radius = asteroid.getRadius();

                final BufferedImage image = asteroid.isExploded()
                    ? explodedAsteroidImage
                    : asteroidImage;

                if (image != null) {
                    final Graphics2D rotated = (Graphics2D) g.create();
                    try {
                        rotated.rotate(
                            Math.toRadians(asteroid.getAngle()),
                            asteroid.getXPosition(),
                            asteroid.getYPosition()
                        );
                        rotated.drawImage(
                            image,
                            asteroid.getXPosition() - radius,
                            asteroid.getYPosition() - radius,
                            radius * 2,
                            radius * 2,
                            this
                        );
                    } finally {
                        rotated.dispose();
                    }
                }
            }
        }
        if (paused) {
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(Color.WHITE);
            g.setFont(g.getFont().deriveFont(32f));
            final String message = "Paused";
            final int x =
                (getWidth() - g.getFontMetrics().stringWidth(message)) / 2;
            g.drawString(message, x, getHeight() / 2);
        }
    }

    /**
     * Binds a window-scoped Swing keystroke to an action.
     *
     * @param keystroke Swing keystroke description
     * @param actionName key used to register the action
     * @param action action to invoke when the keystroke occurs
     */
    private void bindKey(
        final String keystroke,
        final String actionName,
        final Runnable action
    ) {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(keystroke),
            actionName
        );
        getActionMap().put(
            actionName,
            new AbstractAction() {
                @Override
                public void actionPerformed(final ActionEvent event) {
                    action.run();
                }
            }
        );
    }

    /**
     * Loads an image from the classpath's images directory.
     *
     * @param name image resource filename
     * @return the decoded image, or {@code null} if it cannot be loaded or decoded
     */
    private BufferedImage loadImage(final String name) {
        try {
            return ImageIO.read(getClass().getResource("/images/" + name));
        } catch (IOException | IllegalArgumentException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Advances one active, unpaused game tick: processes input, moves entities,
     * resolves collisions and lives, and notifies the owner on game over.
     */
    private void updateGame() {
        // Also guards against timer events queued just before a state change.
        if (!active || paused) {
            return;
        }
        updateShipBounds();
        final Spaceship playerShip = player.getPlayerShip();
        if (isLeftHeld() && !isRightHeld()) {
            playerShip.move(false);
        } else if (isRightHeld() && !isLeftHeld()) {
            playerShip.move(true);
        }
        if (isFireHeld()) {
            final Projectile projectile = player.shootProjectile();
            if (projectile != null) {
                projectiles.add(projectile);
            }
        }

        final Iterator<Projectile> iterator = projectiles.iterator();

        while (iterator.hasNext()) {
            final Projectile projectile = iterator.next();
            projectile.move();
            if (projectile.getYPosition() + GameRules.PROJECTILE_SIZE < 0) {
                iterator.remove();
            }
        }

        asteroidContainer.processProjectileCollisions(projectiles, player);
        final int hits = asteroidContainer.updateAsteroidPositions();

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

    /** Updates horizontal ship bounds for the panel width and clamps its position. */
    private void updateShipBounds() {
        final int width = getWidth() > 0 ? getWidth() : GameRules.WIDTH;
        final Spaceship playerShip = player.getPlayerShip();
        final int left = SHIP_SIZE / 2;
        final int right = Math.max(left, width - (SHIP_SIZE - left));
        playerShip.setLeftXBound(left);
        playerShip.setRightXBound(right);
        playerShip.setXPosition(
            Math.max(left, Math.min(right, playerShip.getXPosition()))
        );
    }

    /** Runs the game timer only while the panel is active and not paused. */
    private void updateTimer() {
        if (active && !paused) {
            gameTimer.start();
        } else {
            gameTimer.stop();
        }
    }
}
