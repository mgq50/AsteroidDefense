package com.cs321team1.asteroiddefense;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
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
import java.nio.file.Path;
import java.util.Objects;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 * Displays the main menu with a background, title, and start button.
 * {@link PlayGame} supplies the action that starts gameplay.
 */
public class MenuPanel extends JPanel {

    private BufferedImage background;
    private BufferedImage title;
    private JTextField usernameField;

    /**
     * Creates the menu, loads its images, and connects the start button.
     * The button retains its text if its images are unavailable.
     *
     * @param onStartGame action invoked when the start button is pressed
     * @throws NullPointerException if {@code onStartGame} is {@code null}
     */
    public MenuPanel(final Runnable onStartGame) {
        Objects.requireNonNull(onStartGame, "onStartGame");
        BufferedImage startButton = null;
        BufferedImage hoveredButton = null;
        Font menuFont = new Font(Font.SANS_SERIF, Font.BOLD, 24);

        // Getting asset files
        try {
            background = ImageIO.read(
                getClass().getResource("/images/stars_background.png")
            );
            title = ImageIO.read(getClass().getResource("/images/titlee.png"));
            startButton = ImageIO.read(
                getClass().getResource("/images/startButton.png")
            );
            hoveredButton = ImageIO.read(
                getClass().getResource("/images/hoveredButton.png")
            );
            try (
                InputStream font = getClass().getResourceAsStream(
                    "/fonts/Orbitron-ExtraBold.ttf"
                )
            ) {
                if (font != null) {
                    menuFont = Font.createFont(
                        Font.TRUETYPE_FONT,
                        font
                    ).deriveFont(24f);
                }
            } catch (FontFormatException | IOException e) {
                e.printStackTrace();
            }
        } catch (IOException | IllegalArgumentException e) {
            e.printStackTrace();
        }

        // Setting new layout and putting button in it
        setLayout(new GridBagLayout());

        //Username label
        final JLabel usernameLabel = new JLabel("ENTER USERNAME");
        usernameLabel.setForeground(Color.WHITE);
        usernameLabel.setFont(menuFont.deriveFont(20f));

        usernameField = new JTextField("Player", 15);

        final int fieldLength = 15;

        final AbstractDocument document =
            (AbstractDocument) usernameField.getDocument();
        document.setDocumentFilter(
            new DocumentFilter() {
                @Override
                public void insertString(
                    FilterBypass fb,
                    int offset,
                    String string,
                    AttributeSet attr
                ) throws BadLocationException {
                    if (
                        fb.getDocument().getLength() + string.length() <=
                        fieldLength
                    ) {
                        super.insertString(fb, offset, string, attr);
                    }
                }

                @Override
                public void replace(
                    FilterBypass fb,
                    int offset,
                    int length,
                    String text,
                    AttributeSet attrs
                ) throws BadLocationException {
                    if (
                        fb.getDocument().getLength() - length + text.length() <=
                        fieldLength
                    ) {
                        super.replace(fb, offset, length, text, attrs);
                    }
                }
            }
        );

        usernameField.setFont(menuFont.deriveFont(22f));
        usernameField.setForeground(Color.WHITE);
        usernameField.setBackground(new Color(20, 30, 45));
        usernameField.setCaretColor(Color.WHITE);
        usernameField.setHorizontalAlignment(JTextField.CENTER);
        usernameField.setPreferredSize(new Dimension(280, 42));
        usernameField.setMaximumSize(new Dimension(280, 42));
        usernameField.setMinimumSize(new Dimension(280, 42));
        usernameField.setBorder(BorderFactory.createLineBorder(Color.CYAN, 2));

        //Place username controls above the start button
        final JPanel usernamePanel = new JPanel();
        usernamePanel.setLayout(new BoxLayout(usernamePanel, BoxLayout.Y_AXIS));
        usernamePanel.setOpaque(false);

        //center the username label
        usernameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        usernamePanel.add(usernameLabel);

        //add spacing between the label and text box
        usernamePanel.add(Box.createVerticalStrut(10));

        //center the text field
        usernameField.setAlignmentX(Component.CENTER_ALIGNMENT);
        usernamePanel.add(usernameField);

        //position the entire username section
        final GridBagConstraints usernamePanelGbc = new GridBagConstraints();
        usernamePanelGbc.gridx = 0;
        usernamePanelGbc.gridy = 0;
        usernamePanelGbc.weightx = 1.0;
        usernamePanelGbc.weighty = 1.0;
        usernamePanelGbc.anchor = GridBagConstraints.CENTER;
        usernamePanelGbc.insets = new Insets(265, 0, 0, 0);

        add(usernamePanel, usernamePanelGbc);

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
        constraints.gridx = 0;
        constraints.gridy = 1;
        constraints.weightx = 1.0;
        constraints.weighty = 1.0;
        constraints.anchor = GridBagConstraints.SOUTH;
        constraints.insets = new Insets(0, 0, 90, 0);

        // Add to the panel
        add(start, constraints);

        //Create reset leaderboard button
        final JButton resetLeaderboardButton = new JButton("Reset Leaderboard");

        resetLeaderboardButton.setFont(menuFont.deriveFont(14f));
        resetLeaderboardButton.setForeground(Color.BLACK);
        resetLeaderboardButton.setBackground(new Color(95, 175, 220));
        resetLeaderboardButton.setBorder(
            BorderFactory.createLineBorder(new Color(20, 110, 180), 2)
        );

        resetLeaderboardButton.setFocusPainted(false);
        resetLeaderboardButton.setContentAreaFilled(true);
        resetLeaderboardButton.setOpaque(true);
        resetLeaderboardButton.setMargin(new Insets(6, 12, 6, 12));

        //position in the top right corner
        final GridBagConstraints resetGbc = new GridBagConstraints();
        resetGbc.gridx = 0;
        resetGbc.gridy = 0;
        resetGbc.weightx = 1.0;
        resetGbc.weighty = 1.0;
        resetGbc.anchor = GridBagConstraints.NORTHEAST;
        resetGbc.insets = new Insets(15, 0, 0, 15);

        add(resetLeaderboardButton, resetGbc);

        //clear the leaderboard when clicked
        resetLeaderboardButton.addActionListener(event -> {
            final int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to erase all leaderboard scores?",
                "Reset Leaderboard",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );

            if (choice != JOptionPane.YES_OPTION) {
                return;
            }

            try {
                new ScoreRepository(Path.of("leaderboard.txt")).clear();
                JOptionPane.showMessageDialog(
                    this,
                    "Leaderboard has been reset."
                );
            } catch (final IOException e) {
                JOptionPane.showMessageDialog(
                    this,
                    "Could not reset the leaderboard: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }

    public String getUsername() {
        return usernameField.getText().trim();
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
            g.drawImage(title, 150, 50, 600, 200, this);
        }
    }
}
