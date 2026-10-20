/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cs321team1.asteroiddefense;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.ActionEvent;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;
import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

/**
 *
 * @author mboyer
 */
public class GamePanel extends JPanel {

    private BufferedImage background;
    private boolean paused;


    // KB handling
    private boolean leftHeld;
    private boolean aHeld;
    private boolean rightHeld;
    private boolean dHeld;
    private boolean fireHeld;

    public GamePanel(Runnable onTogglePause) {
        Objects.requireNonNull(onTogglePause, "onTogglePause");
        try {
            background = ImageIO.read(
                getClass().getResource("/images/stars_background.png")
            );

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

        // Pause
        bindKey("released ESCAPE", "togglePause", onTogglePause);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Draw the background
        if (background != null) {
            g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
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

    public void setPaused(boolean paused) {
        this.paused = paused;
        repaint();
    }

    private void bindKey(String keystroke, String actionName, Runnable action) {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(keystroke),
            actionName
        );

        getActionMap().put(
            actionName,
            new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent event) {
                    action.run();
                }
            }
        );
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
     * Resets all held gameplay keys.
     */
    public void resetInput() {
        leftHeld = false;
        aHeld = false;
        rightHeld = false;
        dHeld = false;
        fireHeld = false;
    }
}
