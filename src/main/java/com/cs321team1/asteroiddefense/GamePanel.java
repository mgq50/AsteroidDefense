/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cs321team1.asteroiddefense;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.io.IOException;
import javax.swing.JPanel;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.Iterator;
import javax.swing.Timer;

/**
 *
 * @author mboyer
 */
public class GamePanel extends JPanel {
    //Array list to hold and track instances of projectiles
    private ArrayList<Projectile> projectiles = new ArrayList<>();
    
    // GUI and mouse handling
    private BufferedImage background;
    private BufferedImage title;
    private BufferedImage startButton;
    private BufferedImage hoveredButton;
    private BufferedImage ship;
    private BufferedImage earth;
    private BufferedImage red_heart;
    private Font scoreFont;
    private BufferedImage bullet; 
    private int score = 0;
    private Timer gameTimer;
    private Player player;

    // KB handling
    private boolean leftHeld;
    private boolean aHeld;
    private boolean rightHeld;
    private boolean dHeld;
    private boolean fireHeld;

    // Mouse handling
    private boolean hovering = false;
    private boolean gameStarted = false;

    public GamePanel() {
        //loading images
        try {
            player = new Player(3, 0);
            background = ImageIO.read(
                    getClass().getResource("/images/stars_background.png"));
            title = ImageIO.read(
                    getClass().getResource("/images/title.png"));
            startButton = ImageIO.read(
                    getClass().getResource("/images/startButton.png"));
            hoveredButton = ImageIO.read(
                    getClass().getResource("/images/hoveredButton.png"));
            ship = ImageIO.read(
                    getClass().getResource("/images/ship.png"));
            earth = ImageIO.read(
                    getClass().getResource("/images/earth.png"));
            red_heart = ImageIO.read(
                       getClass().getResource("/images/red_heart.png"));
            bullet = ImageIO.read(
                    getClass().getResource("/images/bullet.png"));

            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int buttonWidth = 250;
                    int buttonHeight = 85;
                    int buttonX = (getWidth() - buttonWidth) / 2;
                    int buttonY = 400;

                    hovering = new java.awt.Rectangle(
                            buttonX, buttonY, buttonWidth, buttonHeight).contains(e.getPoint());

                    repaint();
                }
            });

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent e) {
                    hovering = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    int buttonWidth = 250;
                    int buttonHeight = 85;
                    int buttonX = (getWidth() - buttonWidth) / 2;
                    int buttonY = 400;

                    java.awt.Rectangle buttonBounds = new java.awt.Rectangle(
                            buttonX,
                            buttonY,
                            buttonWidth,
                            buttonHeight);

                    if (buttonBounds.contains(e.getPoint())) {
                        gameStarted = true;
                        hovering = false;
                        gameTimer.start();
                        repaint();
                    }
                }
            });

        } catch (IOException | IllegalArgumentException e) {
            e.printStackTrace();
        }
        
        //loading score font
        try {
            Font spaceFont = Font.createFont(
            Font.TRUETYPE_FONT,
            getClass().getResourceAsStream("/fonts/Orbitron-ExtraBold.ttf")
            );
            
            scoreFont = spaceFont.deriveFont(Font.BOLD, 24f);
  
        } catch (FontFormatException | IOException e) {
            e.printStackTrace();
        }

        // Keybindings for left arrow / A
        bindKey("pressed LEFT", "leftPressed", () -> leftHeld = true);
        bindKey("released LEFT", "leftReleased", () -> leftHeld = false);
        bindKey("pressed A", "aPressed", () -> aHeld = true);
        bindKey("released A", "aReleased", () -> aHeld = false);

        // Right arrow / D
        bindKey("pressed RIGHT", "rightPressed", () -> rightHeld = true);
        bindKey("released RIGHT", "rightReleased", () -> rightHeld = false);
        bindKey("pressed D", "dPressed", () -> dHeld = true);
        bindKey("released D", "dReleased", () -> dHeld = false);

        // Fire / space
        bindKey("pressed SPACE", "firePressed", () -> fireHeld = true);
        bindKey("released SPACE", "fireReleased", () -> fireHeld = false);
        
        //Timer
        gameTimer = new Timer (16, e -> {
            
                if (gameStarted && fireHeld) {
                    Projectile p = player.shootProjectile();
                    
                    if (p != null) {
                        projectiles.add(p);
                    }
                }
                if (gameStarted) {
                    if (leftHeld) {
                        player.getPlayerShip().move(false);
                    }
                    
                    if (rightHeld) {
                        player.getPlayerShip().move(true);
                    }
                }
                //update projectile positions
                Iterator<Projectile> iterator = projectiles.iterator();

                while (iterator.hasNext()) {
                    Projectile p = iterator.next();
                    p.move();

                    if (p.getYPosition() < 0) {
                        iterator.remove();
                    }
                }

                repaint();

        });
    }
    

            
            
            
            
          

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Draw the background
        if (background != null) {
            g.drawImage(
                    background,
                    0, 0,
                    getWidth(), getHeight(),
                    this);
        }

        if (!gameStarted) {
            if (title != null) {
                g.drawImage(title, 100, 50, 600, 200, this);
            }

            BufferedImage buttonImage = hovering ? hoveredButton : startButton;

            int buttonWidth = 250;
            int buttonHeight = 85;
            int buttonX = (getWidth() - buttonWidth) / 2;
            int buttonY = 400;

            if (buttonImage != null) {
                g.drawImage(
                        buttonImage,
                        buttonX, buttonY,
                        buttonWidth, buttonHeight,
                        this);
            }
        } else {
            //Game screen: draw earth
            int yValue = (int) (getHeight() * 0.85);
            
            if (earth != null) {
                g.drawImage(earth, -90, yValue, 1000, 400, this);
            }
            
            //Game screen: draw ship
            Spaceship playerShip = player.getPlayerShip();
            
            int shipWidth = 75;
            int shipHeight = 75;
            
            int xVal = playerShip.getXPosition() - shipWidth / 2;
            int yVal = playerShip.getYPosition() - shipHeight / 2;
            
            if (ship != null){
                g.drawImage(ship, xVal, yVal, shipWidth, shipHeight, this);
            }
            
            //Drawing the score tracker
            g.setFont(scoreFont);
            g.setColor(Color.WHITE);
            g.drawString("SCORE: " + score, 20, 35);
            
            //Drawing red hearts
            for (int i = 0; i < player.getLives(); i++) {
                g.drawImage(red_heart, 20 + (i * 50), 550, 45, 45, this);
            }
            
            //Drawing projectiles
            for (Projectile p : projectiles) {
                if (bullet != null) {
                    int diameter = 20;
                    
                    g.drawImage(
                            bullet, 
                            p.getXPosition() - p.getRadius(),
                            p.getYPosition() - p.getRadius(),
                            diameter,
                            diameter,
                            this
                    );
                    
                            
                }
            }
                
            
        }
    }

    private void bindKey(String keystroke, String actionName, Runnable action) {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(keystroke), actionName);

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

    /**
     * Resets the input state, setting all key states to false.
     */
    public void resetInput() {
        leftHeld = false;
        aHeld = false;
        rightHeld = false;
        dHeld = false;
        fireHeld = false;
    }
}
