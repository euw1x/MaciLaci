/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package macilaci;

import java.util.ArrayList;
import java.util.List;

/**
 *

 */
public class GameModel {

    private static final int MAX_LEVEL_ATTEMPTS = 100;

    private final LevelGenerator generator = new LevelGenerator();

    private Board board;
    private final Player player;
    private final List<Ranger> rangers = new ArrayList<>();

    private int score;
    private int remainingBaskets;

    private final long startTime;
    private long endTime;
    private long pauseStartTime;
    private long totalPausedTime;

    public GameModel() {
        generateLevel();

        player = new Player(board.getStartRow(), board.getStartCol());

        score = 0;

        startTime = System.currentTimeMillis();
    }

    public Board getBoard() {
        return board;
    }

    public Player getPlayer() {
        return player;
    }

    public int getLives() {
        return player.getLives();
    }

    public List<Ranger> getRangers() {
        return List.copyOf(rangers);
    }

    public int getScore() {
        return score;
    }

    public long getElapsedTime() {
        long currentTime;

        if (isGameOver()) {
            currentTime = endTime;
        } else if (pauseStartTime != 0) {
            currentTime = pauseStartTime;
        } else {
            currentTime = System.currentTimeMillis();
        }

        return (currentTime - startTime - totalPausedTime) / 1000;
    }

    public boolean isGameOver() {
        return player.getLives() == 0;
    }

    public void movePlayer(int rowChange, int colChange) {
        if (isGameOver() || pauseStartTime != 0) {
            return;
        }

        if (!player.move(board, rowChange, colChange)) {
            return;
        }

        if (checkRangerDetection()) {
            return;
        }

        int row = player.getRow();
        int col = player.getCol();

        if (board.getCell(row, col) == Tile.BASKET) {
            board.setCell(row, col, Tile.EMPTY);
            score++;
            remainingBaskets--;

            if (remainingBaskets == 0) {
                generateLevel();
                player.returnToEntrance(board);
            }
        }
    }

    public void moveRangers() {
        if (isGameOver() || pauseStartTime != 0) {
            return;
        }

        for (Ranger ranger : rangers) {
            ranger.move(board);
        }

        checkRangerDetection();
    }

    public void pause() {
        if (!isGameOver() && pauseStartTime == 0) {
            pauseStartTime = System.currentTimeMillis();
        }
    }

    public void resume() {
        if (pauseStartTime != 0) {
            totalPausedTime += System.currentTimeMillis() - pauseStartTime;
            pauseStartTime = 0;
        }
    }

    private boolean checkRangerDetection() {
        for (Ranger ranger : rangers) {
            if (ranger.detectsPlayer(player)) {
                player.loseLife();

                if (player.getLives() > 0) {
                    player.returnToEntrance(board);
                } else {
                    endTime = System.currentTimeMillis();
                }

                return true;
            }
        }

        return false;
    }

    private void generateLevel() {
        for (int attempt = 0; attempt < MAX_LEVEL_ATTEMPTS; attempt++) {
            Board newBoard = generator.generateBoard();

            if (newBoard == null) {
                continue;
            }

            List<Ranger> newRangers = generator.generateRangers(newBoard);

            if (newRangers != null
                    && generator.areBasketsReachable(newBoard, newRangers)) {

                setLevel(newBoard, newRangers);
                return;
            }
        }

        setLevel(
                generator.createFallbackBoard(),
                generator.createFallbackRangers()
        );
    }

    private void setLevel(Board newBoard, List<Ranger> newRangers) {
        board = newBoard;

        rangers.clear();
        rangers.addAll(newRangers);

        remainingBaskets = LevelGenerator.BASKET_COUNT;
    }
}
