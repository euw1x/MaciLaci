/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package macilaci;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JMenuBar;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JTable;
import javax.swing.JScrollPane;
import javax.swing.JOptionPane;

/**
 *

 */
public class GameWindow extends JFrame {

    private final JLabel livesLabel = new JLabel("Életek: 3");
    private final JLabel scoreLabel = new JLabel("Kosarak: 0");
    private final JLabel timeLabel = new JLabel("Idő: 00:00");

    private GamePanel panel;

    public GameWindow() {
        setTitle("Maci Laci");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        add(createInfoPanel(), BorderLayout.NORTH);
        setJMenuBar(createMenuBar());

        startNewGame();

        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        panel.requestFocusInWindow();
    }

    private JPanel createInfoPanel() {
        JPanel infoPanel = new JPanel(new GridLayout(1, 3));
        infoPanel.setPreferredSize(new Dimension(600, 40));

        infoPanel.setBackground(new Color(53, 76, 54));

        for (JLabel label : new JLabel[]{livesLabel, scoreLabel, timeLabel}) {
            label.setForeground(Color.WHITE);
            label.setHorizontalAlignment(JLabel.CENTER);

            infoPanel.add(label);
        }

        return infoPanel;
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu gameMenu = new JMenu("Játék");

        JMenuItem newGameItem = new JMenuItem("Új játék");
        newGameItem.addActionListener(e -> startNewGame());

        JMenuItem highScoresItem = new JMenuItem("Top 10 eredmény");
        highScoresItem.addActionListener(e -> {
            panel.stopTimer();

            try {
                showHighScores();
            } finally {
                panel.startTimer();
                panel.requestFocusInWindow();
            }
        });

        gameMenu.add(newGameItem);
        gameMenu.add(highScoresItem);

        menuBar.add(gameMenu);

        return menuBar;
    }

    private void startNewGame() {
        if (panel != null) {
            panel.stopTimer();
            remove(panel);
        }

        GameModel model = new GameModel();

        panel = new GamePanel(model, () -> updateInfo(model));

        add(panel, BorderLayout.CENTER);

        updateInfo(model);

        revalidate();
        repaint();

        panel.requestFocusInWindow();
    }

    private void updateInfo(GameModel model) {
        livesLabel.setText("Életek: " + model.getLives());
        scoreLabel.setText("Kosarak: " + model.getScore());

        long seconds = model.getElapsedTime();

        timeLabel.setText(String.format("Idő: %02d:%02d",
                seconds / 60,
                seconds % 60));
    }

    private void showHighScores() {
        try {
            Database database = new Database();
            ArrayList<HighScore> highScores;

            try {
                highScores = database.getHighScores();
            } finally {
                database.close();
            }

            String[] columnNames = {
                "Helyezés", "Név", "Kosarak", "Játékidő"
            };

            Object[][] data = new Object[highScores.size()][4];

            for (int i = 0; i < highScores.size(); i++) {
                HighScore highScore = highScores.get(i);
                long seconds = highScore.getElapsedTime();

                data[i][0] = i + 1;
                data[i][1] = highScore.getName();
                data[i][2] = highScore.getScore();
                data[i][3] = String.format("%02d:%02d",
                        seconds / 60, seconds % 60);
            }

            JTable table = new JTable(data, columnNames);
            table.setDefaultEditor(Object.class, null);

            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setPreferredSize(new Dimension(450, 200));

            JOptionPane.showMessageDialog(
                    this,
                    scrollPane,
                    "Top 10 eredmény",
                    JOptionPane.PLAIN_MESSAGE
            );

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Nem sikerült lekérdezni az eredményeket.",
                    "Adatbázishiba",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
