/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package macilaci;

import java.awt.Dimension;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.Timer;
import javax.swing.JOptionPane;
import java.sql.SQLException;

/**
 *

 */
public class GamePanel extends JPanel {

    private static final int CELL_SIZE = 50;
    private static final int RANGER_DELAY = 600;

    private final GameModel model;
    private final Timer rangerTimer;

    public GamePanel(GameModel model, Runnable updateInfo) {
        this.model = model;

        setPreferredSize(new Dimension(
                model.getBoard().getCols() * CELL_SIZE,
                model.getBoard().getRows() * CELL_SIZE
        ));

        setFocusable(true);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                switch (Character.toLowerCase(e.getKeyChar())) {
                    case 'w' ->
                        model.movePlayer(-1, 0);
                    case 'a' ->
                        model.movePlayer(0, -1);
                    case 's' ->
                        model.movePlayer(1, 0);
                    case 'd' ->
                        model.movePlayer(0, 1);
                }

                repaint();
                updateInfo.run();
                checkGameOver();
            }
        });

        rangerTimer = new Timer(RANGER_DELAY, e -> {
            model.moveRangers();
            repaint();
            updateInfo.run();
            checkGameOver();
        });

        rangerTimer.start();
    }

    public void startTimer() {
        if (!model.isGameOver()) {
            model.resume();
            rangerTimer.start();
        }
    }

    public void stopTimer() {
        rangerTimer.stop();
        model.pause();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Board board = model.getBoard();

        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {

                int x = col * CELL_SIZE;
                int y = row * CELL_SIZE;

                if ((row + col) % 2 == 0) {
                    g.setColor(new Color(181, 211, 154));
                } else {
                    g.setColor(new Color(164, 197, 138));
                }

                g.fillRect(x, y, CELL_SIZE, CELL_SIZE);

                Tile tile = board.getCell(row, col);

                if (tile == Tile.TREE) {
                    drawTree(g, x, y);
                } else if (tile == Tile.MOUNTAIN) {
                    drawMountain(g, x, y);
                } else if (tile == Tile.BASKET) {
                    drawBasket(g, x, y);
                }
            }
        }

        for (Ranger ranger : model.getRangers()) {
            drawDangerCell(g, board, ranger);
        }

        Player player = model.getPlayer();

        int playerX = player.getCol() * CELL_SIZE;
        int playerY = player.getRow() * CELL_SIZE;

        drawPlayer(g, playerX, playerY);

        for (Ranger ranger : model.getRangers()) {
            int rangerX = ranger.getCol() * CELL_SIZE;
            int rangerY = ranger.getRow() * CELL_SIZE;

            drawRanger(g, rangerX, rangerY);
        }
    }

    private void checkGameOver() {
        if (model.isGameOver() && rangerTimer.isRunning()) {
            rangerTimer.stop();

            String name = JOptionPane.showInputDialog(
                    this,
                    "Elfogytak az életeid!\n"
                    + "Összegyűjtött kosarak: " + model.getScore()
                    + "\nAdd meg a neved:",
                    "Játék vége",
                    JOptionPane.PLAIN_MESSAGE
            );

            if (name != null && !name.trim().isEmpty()) {
                saveScore(name.trim());
            }
        }
    }

    private void saveScore(String name) {
        try {
            Database database = new Database();

            try {
                database.insertScore(
                        name,
                        model.getScore(),
                        model.getElapsedTime()
                );
            } finally {
                database.close();
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Nem sikerült elmenteni az eredményt.",
                    "Adatbázishiba",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void drawPlayer(Graphics g, int x, int y) {
        g.setColor(new Color(148, 97, 62));

        g.fillOval(x + 5, y + 25, 12, 14);   // Left arm
        g.fillOval(x + 33, y + 25, 12, 14);  // Right arm
        g.fillOval(x + 12, y + 36, 12, 12);  // Left foot
        g.fillOval(x + 27, y + 36, 12, 12);  // Right foot

        g.fillOval(x + 13, y + 20, 24, 25);  // Body

        g.fillOval(x + 7, y + 3, 12, 12);    // Left ear
        g.fillOval(x + 31, y + 3, 12, 12);   // Right ear

        g.setColor(new Color(167, 117, 74));
        g.fillOval(x + 10, y + 6, 30, 28);   // Head

        g.setColor(new Color(223, 182, 138));
        g.fillOval(x + 17, y + 19, 16, 12);  // Muzzle

        g.setColor(Color.BLACK);
        g.fillOval(x + 17, y + 14, 5, 5);    // Left eye
        g.fillOval(x + 29, y + 14, 5, 5);    // Right eye
        g.fillOval(x + 22, y + 21, 7, 5);    // Nose
    }

    private void drawRanger(Graphics g, int x, int y) {
        g.setColor(new Color(65, 75, 54));
        g.fillRoundRect(x + 14, y + 34, 9, 12, 4, 4); // Left leg
        g.fillRoundRect(x + 27, y + 34, 9, 12, 4, 4); // Right leg

        g.setColor(new Color(108, 128, 81));
        g.fillRoundRect(x + 7, y + 23, 8, 15, 6, 6);  // Left arm
        g.fillRoundRect(x + 35, y + 23, 8, 15, 6, 6); // Right arm

        g.setColor(new Color(84, 107, 66));
        g.fillRoundRect(x + 13, y + 22, 24, 18, 8, 8); // Body

        g.setColor(new Color(226, 187, 146));
        g.fillOval(x + 14, y + 5, 22, 23); // Head

        g.setColor(new Color(52, 71, 53));
        g.fillRoundRect(x + 15, y + 3, 20, 10, 6, 6); // Hat crown
        g.fillRoundRect(x + 9, y + 10, 32, 5, 4, 4);  // Hat brim

        g.setColor(Color.BLACK);
        g.fillOval(x + 18, y + 17, 4, 4); // Left eye
        g.fillOval(x + 28, y + 17, 4, 4); // Right eye

        g.setColor(new Color(218, 182, 91));
        g.fillRect(x + 31, y + 29, 3, 3); // Badge
    }

    private void drawDangerCell(Graphics g, Board board, Ranger ranger) {
        int dr = ranger.getRowChange();
        int dc = ranger.getColChange();

        int row = ranger.getRow() + dr;
        int col = ranger.getCol() + dc;

        if (!board.isWalkable(row, col)) {
            return;
        }

        int x = col * CELL_SIZE;
        int y = row * CELL_SIZE;

        g.setColor(new Color(220, 70, 50, 90));
        g.fillRect(x, y, CELL_SIZE, CELL_SIZE); // Danger cell background

        g.setColor(new Color(150, 45, 35));

        int[] xPoints;
        int[] yPoints;

        if (dr == -1) { // Up
            xPoints = new int[]{x + 21, x + 29, x + 29, x + 35, x + 25, x + 15, x + 21};
            yPoints = new int[]{y + 39, y + 39, y + 23, y + 23, y + 11, y + 23, y + 23};

        } else if (dr == 1) { // Down
            xPoints = new int[]{x + 21, x + 29, x + 29, x + 35, x + 25, x + 15, x + 21};
            yPoints = new int[]{y + 11, y + 11, y + 27, y + 27, y + 39, y + 27, y + 27};

        } else if (dc == -1) { // Left
            xPoints = new int[]{x + 39, x + 39, x + 23, x + 23, x + 11, x + 23, x + 23};
            yPoints = new int[]{y + 21, y + 29, y + 29, y + 35, y + 25, y + 15, y + 21};

        } else { // Right
            xPoints = new int[]{x + 11, x + 11, x + 27, x + 27, x + 39, x + 27, x + 27};
            yPoints = new int[]{y + 21, y + 29, y + 29, y + 35, y + 25, y + 15, y + 21};
        }

        g.fillPolygon(xPoints, yPoints, xPoints.length); // Arrow
    }

    private void drawTree(Graphics g, int x, int y) {
        g.setColor(new Color(121, 80, 52));
        g.fillRoundRect(x + 21, y + 29, 8, 16, 4, 4); // Trunk

        g.setColor(new Color(40, 100, 65));
        g.fillPolygon(
                new int[]{x + 25, x + 7, x + 43},
                new int[]{y + 10, y + 37, y + 37},
                3
        ); // Lower branches

        g.setColor(new Color(60, 133, 80));
        g.fillPolygon(
                new int[]{x + 25, x + 12, x + 38},
                new int[]{y + 4, y + 26, y + 26},
                3
        ); // Upper branches
    }

    private void drawMountain(Graphics g, int x, int y) {
        g.setColor(new Color(119, 125, 130));
        g.fillPolygon(
                new int[]{x + 3, x + 25, x + 47},
                new int[]{y + 42, y + 5, y + 42},
                3
        ); // Mountain

        g.setColor(new Color(233, 237, 237));
        g.fillPolygon(
                new int[]{x + 25, x + 15, x + 23, x + 28, x + 35},
                new int[]{y + 5, y + 22, y + 19, y + 24, y + 22},
                5
        ); // Snow
    }

    private void drawBasket(Graphics g, int x, int y) {
        Color background = g.getColor();

        g.setColor(new Color(154, 97, 37));
        g.fillOval(x + 13, y + 5, 24, 30); // Handle

        g.setColor(background);
        g.fillOval(x + 16, y + 8, 18, 24); // Handle opening

        g.setColor(new Color(187, 129, 64));
        g.fillPolygon(
                new int[]{x + 5, x + 45, x + 39, x + 11},
                new int[]{y + 20, y + 20, y + 44, y + 44},
                4
        ); // Basket body

        g.setColor(new Color(233, 188, 122));
        g.fillRect(x + 13, y + 25, 25, 2); // Top stripe
        g.fillRect(x + 13, y + 31, 25, 2); // Middle stripe
        g.fillRect(x + 13, y + 37, 25, 2); // Bottom stripe

        g.setColor(new Color(154, 97, 37));
        g.fillRect(x + 17, y + 22, 3, 20); // Left stripe
        g.fillRect(x + 31, y + 22, 3, 20); // Right stripe
    }
}
