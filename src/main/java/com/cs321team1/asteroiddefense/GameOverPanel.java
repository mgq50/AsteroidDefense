package com.cs321team1.asteroiddefense;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;


/**
 * Displays the final score and navigation controls after a game ends.
 * {@link PlayGame} updates the score before showing this panel and supplies
 * the action for the New Game button. The leaderboard button currently has
 * no action.
 */
public class GameOverPanel extends JPanel {

    private BufferedImage background;
    private final JLabel scoreLabel;
    private Font gameOverFont = new Font(Font.SANS_SERIF, Font.BOLD, 24);

    /**
     * Creates the game-over screen with an initial score of zero.
     *
     * @param onNewGame action invoked when the New Game button is pressed,
     *     which must not be {@code null}
     * @throws NullPointerException if {@code onNewGame} is {@code null}
     */
    public GameOverPanel(final Runnable onNewGame) {
        Objects.requireNonNull(onNewGame, "onNewGame");

        // Load assets safely
        try {
            background = ImageIO.read(
                getClass().getResource("/images/stars_background.png")
            );
            try (
                InputStream font = getClass().getResourceAsStream(
                    "/fonts/Orbitron-ExtraBold.ttf"
                )
            ) {
                if (font != null) {
                    gameOverFont = Font.createFont(
                        Font.TRUETYPE_FONT,
                        font
                    ).deriveFont(Font.BOLD, 24f);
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
        final JLabel heading = new JLabel("Game Over", SwingConstants.CENTER);
        heading.setFont(gameOverFont);
        heading.setForeground(Color.WHITE);
        final GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.NORTH;
        gbc.insets = new Insets(65, 0, 0, 0);
        add(heading, gbc);

        scoreLabel = new JLabel("Score: 0");
        scoreLabel.setFont(gameOverFont);
        scoreLabel.setForeground(Color.WHITE);

        final GridBagConstraints scoreGbc = new GridBagConstraints();
        scoreGbc.gridx = 0;
        scoreGbc.gridy = 1;
        scoreGbc.insets = new Insets(15, 0, 0, 0);
        add(scoreLabel, scoreGbc);

        //Load new game button images
        final ImageIcon newGameIcon = new ImageIcon(
            getClass().getResource("/images/NewGame_button.png")
        );

        final ImageIcon hoveredNewGameIcon = new ImageIcon(
            getClass().getResource("/images/hovered_NewGame_button.png")
        );

        //Load leaderboard button images
        final ImageIcon leaderboardIcon = new ImageIcon(
            getClass().getResource("/images/LB_button.png")
        );

        final ImageIcon hoveredLeaderboardIcon = new ImageIcon(
            getClass().getResource("/images/hovered_LB_button.png")
        );

        //create new game button
        final JButton newGameButton = new JButton();

        //set the button images
        newGameButton.setIcon(
            new ImageIcon(
                newGameIcon
                    .getImage()
                    .getScaledInstance(250, 85, Image.SCALE_SMOOTH)
            )
        );

        newGameButton.setRolloverIcon(
            new ImageIcon(
                hoveredNewGameIcon
                    .getImage()
                    .getScaledInstance(250, 85, Image.SCALE_SMOOTH)
            )
        );

        //remove default swing button appearance
        newGameButton.setBorderPainted(false);
        newGameButton.setFocusPainted(false);
        newGameButton.setContentAreaFilled(false);
        newGameButton.setOpaque(false);
        newGameButton.setMargin(new Insets(0, 0, 0, 0));

        //return to the menu when clicked
        newGameButton.addActionListener(event -> onNewGame.run());

        //position the button below the score
        final GridBagConstraints buttonGbc = new GridBagConstraints();
        buttonGbc.gridx = 0;
        buttonGbc.gridy = 2;
        buttonGbc.insets = new Insets(25, 0, 0, 0);

        add(newGameButton, buttonGbc);

        //create leaderboard button
        final JButton leaderboardButton = new JButton();

        //set normal and hover images
        leaderboardButton.setIcon(
            new ImageIcon(
                leaderboardIcon
                    .getImage()
                    .getScaledInstance(250, 85, Image.SCALE_SMOOTH)
            )
        );

        leaderboardButton.setRolloverIcon(
            new ImageIcon(
                leaderboardIcon
                    .getImage()
                    .getScaledInstance(250, 85, Image.SCALE_SMOOTH)
            )
        );

        leaderboardButton.setRolloverEnabled(true);

        //remove default swing button appearance
        leaderboardButton.setBorderPainted(false);
        leaderboardButton.setFocusPainted(false);
        leaderboardButton.setContentAreaFilled(false);
        leaderboardButton.setOpaque(false);
        leaderboardButton.setMargin(new Insets(0, 0, 0, 0));

        leaderboardButton
            .getAccessibleContext()
            .setAccessibleName("Leaderboard");

        //position it below New Game
        final GridBagConstraints leaderboardGbc = new GridBagConstraints();
        leaderboardGbc.gridx = 0;
        leaderboardGbc.gridy = 3;
        leaderboardGbc.insets = new Insets(15, 0, 0, 0);

        add(leaderboardButton, leaderboardGbc);
    }

    /**
     * Updates the score displayed on the game-over screen.
     *
     * @param score final score to display
     */
    public void setScore(final int score) {
        scoreLabel.setText("Score: " + score);
    }

    /**
     * Paints the background image scaled to the panel, if it was loaded.
     *
     * @param g graphics context supplied by Swing
     */
    @Override
    protected void paintComponent(final Graphics g) {
        super.paintComponent(g);

        if (background != null) {
            g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
        }
    }
}
