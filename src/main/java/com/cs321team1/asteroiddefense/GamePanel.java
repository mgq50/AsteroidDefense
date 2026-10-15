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

/**
 *
 * @author mboyer
 */
public class GamePanel extends JPanel {
    
    private BufferedImage background;
    private BufferedImage title;
    private BufferedImage startButton;
    private BufferedImage hoveredButton;
    private boolean hovering = false;
    private boolean gameStarted = false;
    
    
    public GamePanel() {
        try {
            background = ImageIO.read(
                getClass().getResource("/images/stars_background.png")
            );
            title = ImageIO.read(
                getClass().getResource("/images/title.png")
            );
            startButton = ImageIO.read(
                getClass().getResource("/images/startButton.png")
            );
            hoveredButton = ImageIO.read(
                getClass().getResource("/images/hoveredButton.png")
            );
            
            addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int buttonWidth = 250;
                int buttonHeight = 85;
                int buttonX = (getWidth() - buttonWidth) / 2;
                int buttonY = 400;

                hovering = new java.awt.Rectangle(
                    buttonX, buttonY, buttonWidth, buttonHeight
                ).contains(e.getPoint());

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

            java.awt.Rectangle buttonBounds =
                    new java.awt.Rectangle(
                            buttonX,
                            buttonY,
                            buttonWidth,
                            buttonHeight
                    );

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
     
        
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        //Draw the background
        if (background != null) {
            g.drawImage(
                background,
                0, 0,
                getWidth(), getHeight(),
                this
            );
        } 
        
        if (!gameStarted){
            if (title != null){
                g.drawImage(title, 100, 50, 600, 200, this);
            }
            
            BufferedImage buttonImage = hovering ? hoveredButton : startButton;
            
            int buttonWidth = 250;
            int buttonHeight = 85;
            int buttonX = (getWidth() - buttonWidth) / 2;
            int buttonY = 400;
        
            if (buttonImage != null) {
                
            
                g.drawImage(buttonImage, buttonX, buttonY, buttonWidth, buttonHeight, this);
                
            }

        
     }
    
  }
}

