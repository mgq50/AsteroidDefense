package com.cs321team1.asteroiddefense;

import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;

/**
 * Displays the main menu with a background, title, and start button.
 * {@link PlayGame} supplies the action that starts gameplay.
 */
public class MenuPanel extends JPanel {

    private BufferedImage background;
    private BufferedImage title;
    private BufferedImage startButton;
    private BufferedImage hoveredButton;

    /**
     * Creates the menu, loads its images, and connects the start button.
     * The button retains its text if its images are unavailable.
     *
     * @param onStartGame action invoked when the start button is pressed
     * @throws NullPointerException if {@code onStartGame} is {@code null}
     */
    public MenuPanel(final Runnable onStartGame) {
        Objects.requireNonNull(onStartGame, "onStartGame");

        // Getting asset files
        try {
            background = ImageIO.read(
                getClass().getResource("/images/stars_background.png")
            );
            title = ImageIO.read(getClass().getResource("/images/title.png"));
            startButton = ImageIO.read(
                getClass().getResource("/images/startButton.png")
            );
            hoveredButton = ImageIO.read(
                getClass().getResource("/images/hoveredButton.png")
            );
        } catch (IOException | IllegalArgumentException e) {
            e.printStackTrace();
        }

        // Setting new layout and putting button in it
        setLayout(new GridBagLayout());

        final JButton start = new JButton("Start");

        // If we found the images for the button
        if (startButton != null && hoveredButton != null) {
            start.setText(null);

            // Set backgrounds for the button
            start.setIcon(
                new ImageIcon(
                    startButton.getScaledInstance(250, 85, Image.SCALE_SMOOTH)
                )
            );

            start.setRolloverIcon(
                new ImageIcon(
                    hoveredButton.getScaledInstance(250, 85, Image.SCALE_SMOOTH)
                )
            );

            // Appearance attributes
            start.setBorderPainted(false);
            start.setFocusPainted(false);
            start.setContentAreaFilled(false);
            start.setOpaque(false);
            start.setMargin(new Insets(0, 0, 0, 0));
        }

        // Accessibility
        start.getAccessibleContext().setAccessibleName("Start game");

        // Add listener to button
        start.addActionListener(event -> onStartGame.run());

        // Layout stuff
        final GridBagConstraints constraints = new GridBagConstraints();
        constraints.weightx = 1.0;
        constraints.weighty = 1.0;
        constraints.anchor = GridBagConstraints.SOUTH;
        constraints.insets = new Insets(0, 0, 115, 0);

        // Add to the panel
        add(start, constraints);
    }

    /**
     * Draws the background and title images when available.
     *
     * @param g graphics context supplied by Swing
     */
    @Override
    protected void paintComponent(final Graphics g) {
        super.paintComponent(g);

        if (background != null) {
            // Paint the background
            g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
        }

        if (title != null) {
            // Paint the title
            g.drawImage(title, 100, 50, 600, 200, this);
        }
    }
}
