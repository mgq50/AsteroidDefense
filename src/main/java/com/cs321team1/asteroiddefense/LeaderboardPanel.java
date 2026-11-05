/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cs321team1.asteroiddefense;

/**
 *
 * @author malachigholston
 * 
 * 
 */


import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class LeaderboardPanel extends JPanel {
    private java.awt.image.BufferedImage background;
    private Font leaderboardFont = new Font(Font.SANS_SERIF, Font.BOLD, 20);
    private final Runnable onBack;
    private DefaultTableModel model;
    
    public LeaderboardPanel(Runnable onBack) {
        this.onBack = onBack;
        
        try {
            background = ImageIO.read(
                   getClass().getResource("/images/stars_background.png")
            );
        } catch (IOException e) {
            e.printStackTrace();
        } 
            try (InputStream fontStream = 
                    getClass().getResourceAsStream(
                    "/fonts/Orbitron-ExtraBold.ttf")) {
                if (fontStream != null) {
                    leaderboardFont = Font.createFont(
                        Font.TRUETYPE_FONT, fontStream
                    ).deriveFont(20f);
                }
            } catch (IOException | FontFormatException | IllegalArgumentException e) {
                e.printStackTrace();
            }
            
            setLayout(new GridBagLayout());
            setBackground(Color.BLACK);
            
            JLabel title = new JLabel("LEADERBOARD");
            title.setForeground(Color.WHITE);
            title.setFont(leaderboardFont.deriveFont(32f));
            
            String[] columns = {"RANK", "USERNAME", "SCORE"};
            
            model = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            
            List<String[]> scores = loadScores();
            
            for (int i = 0; i < Math.min(10, scores.size()); i++) {
                String[] entry = scores.get(i);
                model.addRow(new Object[]{
                    i + 1, entry[0], entry[1]
                });
            }
            JTable table = new JTable(model);
            table.setFont(leaderboardFont.deriveFont(14f));
            table.setRowHeight(30);
            table.setForeground(Color.WHITE);
            table.setBackground(new Color(10, 20, 35));
            table.setGridColor(Color.CYAN);
            table.setFillsViewportHeight(true);

            table.getTableHeader().setFont(leaderboardFont.deriveFont(14f));
            table.getTableHeader().setForeground(Color.WHITE);
            table.getTableHeader().setBackground(new Color(20, 40, 60));

            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setPreferredSize(new java.awt.Dimension(650, 350));
            scrollPane.getViewport().setBackground(Color.BLACK);

            JButton backButton = new JButton("BACK");
            backButton.setFont(leaderboardFont.deriveFont(18f));
            backButton.addActionListener(event -> onBack.run());

            GridBagConstraints gbc = new GridBagConstraints();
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
        
        public void refreshLeaderboard() {
            model.setRowCount(0);
            
            List<String[]> scores = loadScores();
            
            for (int i = 0; i < Math.min(10, scores.size()); i++) {
                String[] entry = scores.get(i);
                
                model.addRow(new Object[]{
                    i + 1, entry[0], entry[1]
                });
            }
        }
    
        private List<String[]> loadScores() {
            List<String[]> scores = new ArrayList<>();
            
            try (BufferedReader reader = 
                    new BufferedReader(new FileReader("leaderboard.txt"))) {
                
                String line;
                
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",", 2);
                    
                    if (parts.length != 2) {
                        continue;
                    }
                    
                    try{
                        String username = parts[0].trim();
                        int score = Integer.parseInt(parts[1].trim());
                        
                        scores.add(new String[]{
                            username, String.valueOf(score)
                        });
                    } catch (NumberFormatException e){
                        //skip invalid score entries
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            
            scores.sort((first, second) ->
                Integer.compare(
                    Integer.parseInt(second[1]),
                    Integer.parseInt(first[1])
                )
            );
            
            return scores;
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            
            if (background != null) {
                g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }

