/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cs321team1.asteroiddefense;

import javax.swing.JPanel;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.awt.event.ActionEvent;

/**
 *
 * @author mboyer
 */
public class GamePanel extends JPanel {
    private boolean leftHeld;
    private boolean aHeld;
    private boolean rightHeld;
    private boolean dHeld;
    private boolean fireHeld;


    public GamePanel() {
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
