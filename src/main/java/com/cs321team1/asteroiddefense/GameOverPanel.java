package com.cs321team1.asteroiddefense;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.FontFormatException;
import java.io.InputStream;
import java.net.URL;

public class GameOverPanel extends JPanel {

    private BufferedImage background;
    private JLabel scoreLabel;
    private Font gameOverFont = new Font(Font.SANS_SERIF, Font.BOLD, 24);
    private final Runnable onLeaderboard;
    
    
    public GameOverPanel(Runnable onNewGame, Runnable onLeaderboard) {
        Objects.requireNonNull(onNewGame, "onNewGame");
        this.onLeaderboard = Objects.requireNonNull(
            onLeaderboard, "onLeaderboard"
        );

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
        
        //Load new game button images
        ImageIcon newGameIcon = new ImageIcon(
            getClass().getResource("/images/NewGame_button.png")
        );
        
        ImageIcon hoveredNewGameIcon = new ImageIcon(
            getClass().getResource("/images/hovered_NewGame_button.png")
        );
        
        //Load leaderboard button images
        ImageIcon leaderboardIcon = new ImageIcon(
            getClass().getResource("/images/LB_button.png")
        );
        
        ImageIcon hoveredLeaderboardIcon = new ImageIcon(
            getClass().getResource("/images/hovered_LB_button.png")
        );
        
        //create new game button
        JButton newGameButton = new JButton();
        
        //set the button images
        newGameButton.setIcon(new ImageIcon(
            newGameIcon.getImage().getScaledInstance(250, 85, Image.SCALE_SMOOTH)
        ));
        
        newGameButton.setRolloverIcon(new ImageIcon(
            hoveredNewGameIcon.getImage().getScaledInstance(250, 85, Image.SCALE_SMOOTH)
        ));
        
        //remove default swing button appearance
        newGameButton.setBorderPainted(false);
        newGameButton.setFocusPainted(false);
        newGameButton.setContentAreaFilled(false);
        newGameButton.setOpaque(false);
        newGameButton.setMargin(new Insets(0, 0, 0, 0));
        
        
        //return to the menu when clicked
        newGameButton.addActionListener(event -> onNewGame.run());
        
        //position the button below the score
        GridBagConstraints buttonGbc = new GridBagConstraints();
        buttonGbc.gridx = 0;
        buttonGbc.gridy = 2;
        buttonGbc.insets = new Insets(25, 0, 0, 0);
        
        add(newGameButton, buttonGbc);
        
        //create leaderboard button
        JButton leaderboardButton = new JButton();
        
        //set normal and hover images
        leaderboardButton.setIcon(new ImageIcon(
            leaderboardIcon.getImage().getScaledInstance(250, 85, Image.SCALE_SMOOTH))); 
        
        leaderboardButton.setRolloverIcon(new ImageIcon(
            hoveredLeaderboardIcon.getImage().getScaledInstance(250, 85, Image.SCALE_SMOOTH)));
        
        leaderboardButton.setRolloverEnabled(true);
        
        //remove default swing button appearance
        leaderboardButton.setBorderPainted(false);
        leaderboardButton.setFocusPainted(false);
        leaderboardButton.setContentAreaFilled(false);
        leaderboardButton.setOpaque(false);
        leaderboardButton.setMargin(new Insets(0, 0, 0, 0));
        
        leaderboardButton.getAccessibleContext().setAccessibleName("Leaderboard");
        
        //position it below New Game
        GridBagConstraints leaderboardGbc = new GridBagConstraints();
        leaderboardGbc.gridx = 0;
        leaderboardGbc.gridy = 3;
        leaderboardGbc.insets = new Insets(15, 0, 0, 0);
        
        leaderboardButton.addActionListener(event -> onLeaderboard.run());
        
        add(leaderboardButton, leaderboardGbc);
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
