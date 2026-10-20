package com.cs321team1.asteroiddefense;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;
import javax.imageio.ImageIO;
import javax.swing.*;

public class GameOverPanel extends JPanel {

    private BufferedImage background;
    private BufferedImage startButton;
    private BufferedImage hoveredButton;

    public GameOverPanel(Runnable onNewGame) {
        Objects.requireNonNull(onNewGame, "onNewGame");

        // Load assets safely
        try {
            background = ImageIO.read(
                getClass().getResource("/images/stars_background.png")
            );
            startButton = ImageIO.read(
                getClass().getResource("/images/startButton.png")
            );
            hoveredButton = ImageIO.read(
                getClass().getResource("/images/hoveredButton.png")
            );
        } catch (IOException | IllegalArgumentException e) {
            e.printStackTrace();
        }

        setLayout(new BorderLayout());
        setBackground(Color.BLACK);

        // Create and style the heading label
        JLabel heading = new JLabel("Game Over", SwingConstants.CENTER);
        heading.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 40));
        heading.setForeground(Color.WHITE);
        add(heading, BorderLayout.CENTER);

        // Create and style the new game button
        JButton startNew = new JButton("New Game");

        // Set normal icon background
        startNew.setIcon(
            new ImageIcon(
                startButton.getScaledInstance(250, 85, Image.SCALE_SMOOTH)
            )
        );

        // Set hover icon background
        startNew.setRolloverIcon(
            new ImageIcon(
                hoveredButton.getScaledInstance(250, 85, Image.SCALE_SMOOTH)
            )
        );

        // On button press
        startNew.addActionListener(event -> onNewGame.run());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(startNew);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (background != null) {
            g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
        }
    }
}
