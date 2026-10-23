package com.cs321team1.asteroiddefense;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.FontFormatException;
import java.io.InputStream;

public class GameOverPanel extends JPanel {

    private BufferedImage background;
    private JLabel scoreLabel;
    private Font gameOverFont = new Font(Font.SANS_SERIF, Font.BOLD, 24);
    
    public GameOverPanel(Runnable onNewGame) {
        Objects.requireNonNull(onNewGame, "onNewGame");

        // Load assets safely
        try {
            background = ImageIO.read(
                getClass().getResource("/images/stars_background.png")
            );
            try (InputStream font = getClass().getResourceAsStream("/fonts/Orbitron-ExtraBold.ttf")) {
                if (font != null) {
                    gameOverFont = Font.createFont(Font.TRUETYPE_FONT, font).deriveFont(Font.BOLD, 24f);
                }
            } catch (FontFormatException | IOException e) {
                e.printStackTrace();
            } 
           
        } catch (IOException | IllegalArgumentException e) {
            e.printStackTrace();
        }

        setLayout(new GridBagLayout());
        setBackground(Color.BLACK);

        // Create and style the heading label
        JLabel heading = new JLabel("Game Over", SwingConstants.CENTER);
        heading.setFont(gameOverFont);
        heading.setForeground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.NORTH;
        gbc.insets = new Insets(65, 0, 0, 0);
        add(heading, gbc);

        scoreLabel = new JLabel("Score: 0");
        scoreLabel.setFont(gameOverFont);
        scoreLabel.setForeground(Color.WHITE);
        
        GridBagConstraints scoreGbc = new GridBagConstraints();
        scoreGbc.gridx = 0;
        scoreGbc.gridy = 1;
        scoreGbc.insets = new Insets(15, 0, 0, 0);
        add(scoreLabel, scoreGbc);
    }

    public void setScore(int score){
        scoreLabel.setText("Score: " + score);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (background != null) {
            g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
        }
    }
}
