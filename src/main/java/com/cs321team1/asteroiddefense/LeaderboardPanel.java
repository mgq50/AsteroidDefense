package com.cs321team1.asteroiddefense;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Displays the ten highest saved {@link ScoreRepository.ScoreEntry score entries}
 * in a {@link JTable}.
 */
public class LeaderboardPanel extends JPanel {

    private java.awt.image.BufferedImage background;

    private final DefaultTableModel model;

    /**
     * Creates the leaderboard screen and loads its initial scores with
     * {@link #refreshLeaderboard()}.
     *
     * @param onBack action invoked when the Back button is pressed; in the game,
     *     this returns to {@link GameState#GAME_OVER}
     */
    public LeaderboardPanel(final Runnable onBack) {
    Font leaderboardFont = new Font(Font.SANS_SERIF, Font.BOLD, 20);
        try {
            background = ImageIO.read(
                getClass().getResource("/images/stars_background.png")
            );
        } catch (IOException | IllegalArgumentException e) {
            e.printStackTrace();
        }
        try (
            InputStream fontStream = getClass().getResourceAsStream(
                "/fonts/Orbitron-ExtraBold.ttf"
            )
        ) {
            if (fontStream != null) {
                leaderboardFont = Font.createFont(
                    Font.TRUETYPE_FONT,
                    fontStream
                ).deriveFont(20f);
            }
        } catch (
            IOException
            | FontFormatException
            | IllegalArgumentException e
        ) {
            e.printStackTrace();
        }

        setLayout(new GridBagLayout());
        setBackground(Color.BLACK);

        final JLabel title = new JLabel("LEADERBOARD");
        title.setForeground(Color.WHITE);
        title.setFont(leaderboardFont.deriveFont(32f));

        final String[] columns = { "RANK", "USERNAME", "SCORE" };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(final int row, final int column) {
                return false;
            }
        };

        refreshLeaderboard();
        final JTable table = new JTable(model);
        table.setFont(leaderboardFont.deriveFont(14f));
        table.setRowHeight(30);
        table.setForeground(Color.WHITE);
        table.setBackground(new Color(10, 20, 35));
        table.setGridColor(Color.CYAN);
        table.setFillsViewportHeight(true);

        table.getTableHeader().setFont(leaderboardFont.deriveFont(14f));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setBackground(new Color(20, 40, 60));

        final JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new java.awt.Dimension(650, 350));
        scrollPane.getViewport().setBackground(Color.BLACK);

        final JButton backButton = new JButton("BACK");
        backButton.setFont(leaderboardFont.deriveFont(18f));
        backButton.addActionListener(event -> onBack.run());

        final GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(25, 0, 20, 0);
        add(title, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 20, 0);
        add(scrollPane, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 25, 0);
        add(backButton, gbc);
    }

    /**
     * Uses {@link ScoreRepository#load()} to read {@code leaderboard.txt} in the
     * working directory and replaces the table rows with up to ten entries.
     * Entries are ranked from highest to lowest score,
     * with ties retaining their file order and ranks numbered from one.
     */
    public void refreshLeaderboard() {
        model.setRowCount(0);
        try {
            final List<ScoreRepository.ScoreEntry> scores = new ScoreRepository(
                Path.of("leaderboard.txt")
            ).load();
            scores.sort((first, second) ->
                Integer.compare(second.score(), first.score())
            );
            for (int i = 0; i < Math.min(10, scores.size()); i++) {
                final ScoreRepository.ScoreEntry entry = scores.get(i);
                model.addRow(new Object[] {
                    i + 1,
                    entry.username(),
                    entry.score(),
                });
            }
        } catch (final IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Paints the standard panel background, then draws the star image scaled
     * to fill the panel if the image was loaded successfully.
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
