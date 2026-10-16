/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cs321team1.asteroiddefense;

import javax.swing.JPanel;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.awt.event.ActionEvent;

/**
 *
 * @author mboyer
 */
public class GamePanel extends JPanel {
    // GUI and mouse handling
    private BufferedImage background;
    private BufferedImage title;
    private BufferedImage startButton;
    private BufferedImage hoveredButton;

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
        try {
            background = ImageIO.read(
                    getClass().getResource("/images/stars_background.png"));
            title = ImageIO.read(
                    getClass().getResource("/images/title.png"));
            startButton = ImageIO.read(
                    getClass().getResource("/images/startButton.png"));
            hoveredButton = ImageIO.read(
                    getClass().getResource("/images/hoveredButton.png"));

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
                        repaint();
                    }
                }
            });

        } catch (IOException | IllegalArgumentException e) {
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
