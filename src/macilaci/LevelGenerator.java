/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package macilaci;

import java.util.Random;
import java.util.Queue;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 *

 */
public class LevelGenerator {

    private static final int ROWS = 10;
    private static final int COLS = 12;
    private static final int TREE_COUNT = 12;
    private static final int MOUNTAIN_COUNT = 8;
    public static final int BASKET_COUNT = 5;
    private static final int MIN_PATROL_LENGTH = 4;
    private static final int RANGER_COUNT = 3;
    private static final int MAX_RANGER_ATTEMPTS = 200;
    private static final int[][] DIRECTIONS = {
        {-1, 0}, {1, 0}, {0, -1}, {0, 1}
    };

    private final Random random = new Random();

    public Board generateBoard() {
        Board board = new Board(ROWS, COLS);

        placeItems(board, Tile.TREE, TREE_COUNT);
        placeItems(board, Tile.MOUNTAIN, MOUNTAIN_COUNT);

        if (!isBoardReachable(board)) {
            return null;
        }

        placeItems(board, Tile.BASKET, BASKET_COUNT);

        return board;
    }

    public List<Ranger> generateRangers(Board board) {
        List<Ranger> rangers = new ArrayList<>();

        boolean[][] occupied = new boolean[board.getRows()][board.getCols()];

        int attempts = 0;

        while (rangers.size() < RANGER_COUNT
                && attempts < MAX_RANGER_ATTEMPTS) {

            attempts++;

            Ranger ranger = createRandomRanger(board);

            if (ranger == null) {
                continue;
            }

            boolean[][] path
                    = new boolean[board.getRows()][board.getCols()];

            markPatrolPath(board, ranger, path);

            if (pathsOverlap(occupied, path)) {
                continue;
            }

            rangers.add(ranger);
            markPatrolPath(board, ranger, occupied);
        }

        if (rangers.size() != RANGER_COUNT) {
            return null;
        }

        return rangers;
    }

    public boolean areBasketsReachable(Board board, List<Ranger> rangers) {
        boolean[][] danger = new boolean[board.getRows()][board.getCols()];

        for (Ranger ranger : rangers) {
            markPatrolPath(board, ranger, danger);
        }

        boolean[][] visited = findReachableCells(board, danger);

        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                if (board.getCell(row, col) == Tile.BASKET
                        && !visited[row][col]) {
                    return false;
                }
            }
        }

        return true;
    }

    public Board createFallbackBoard() {
        Board board = new Board(ROWS, COLS);

        for (int col = 0; col < 6; col++) {
            board.setCell(0, col, Tile.TREE);
            board.setCell(2, col, Tile.TREE);
            board.setCell(4, col, Tile.MOUNTAIN);
        }

        board.setCell(6, 0, Tile.MOUNTAIN);
        board.setCell(6, 11, Tile.MOUNTAIN);

        board.setCell(7, 2, Tile.BASKET);
        board.setCell(7, 8, Tile.BASKET);
        board.setCell(8, 4, Tile.BASKET);
        board.setCell(9, 3, Tile.BASKET);
        board.setCell(9, 10, Tile.BASKET);

        return board;
    }

    public List<Ranger> createFallbackRangers() {
        return List.of(
                new Ranger(1, 2, 0, 1),
                new Ranger(3, 2, 0, 1),
                new Ranger(5, 2, 0, 1)
        );
    }

    private void placeItems(Board board, Tile type, int count) {
        List<int[]> freeCells = new ArrayList<>();

        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                if (board.getCell(row, col) == Tile.EMPTY
                        && !(row == board.getStartRow()
                        && col == board.getStartCol())) {

                    freeCells.add(new int[]{row, col});
                }
            }
        }

        for (int i = 0; i < count; i++) {
            int index = random.nextInt(freeCells.size());
            int[] cell = freeCells.remove(index);

            board.setCell(cell[0], cell[1], type);
        }
    }

    private boolean isBoardReachable(Board board) {
        boolean[][] danger = new boolean[board.getRows()][board.getCols()];
        boolean[][] visited = findReachableCells(board, danger);

        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {

                if (board.isWalkable(row, col)
                        && !visited[row][col]) {

                    return false;
                }
            }
        }

        return true;
    }

    private boolean[][] findReachableCells(Board board, boolean[][] danger) {
        boolean[][] visited
                = new boolean[board.getRows()][board.getCols()];

        Queue<int[]> queue = new ArrayDeque<>();

        int startRow = board.getStartRow();
        int startCol = board.getStartCol();

        visited[startRow][startCol] = true;
        queue.add(new int[]{startRow, startCol});

        while (!queue.isEmpty()) {
            int[] current = queue.poll();

            for (int[] direction : DIRECTIONS) {
                int row = current[0] + direction[0];
                int col = current[1] + direction[1];

                if (board.isWalkable(row, col)
                        && !visited[row][col]
                        && !(danger[current[0]][current[1]] && danger[row][col])) {

                    visited[row][col] = true;
                    queue.add(new int[]{row, col});
                }
            }
        }

        return visited;
    }

    private Ranger createRandomRanger(Board board) {
        int row = random.nextInt(board.getRows());
        int col = random.nextInt(board.getCols());

        if (board.getCell(row, col) != Tile.EMPTY) {
            return null;
        }

        int[] direction = DIRECTIONS[random.nextInt(DIRECTIONS.length)];

        if (!board.isWalkable(row + direction[0], col + direction[1])) {
            return null;
        }

        Ranger ranger = new Ranger(
                row, col, direction[0], direction[1]
        );

        boolean[][] danger
                = new boolean[board.getRows()][board.getCols()];

        int patrolLength = markPatrolPath(board, ranger, danger);

        if (patrolLength < MIN_PATROL_LENGTH) {
            return null;
        }

        if (danger[board.getStartRow()][board.getStartCol()]) {
            return null;
        }

        return ranger;
    }

    private int markPatrolPath(Board board, Ranger ranger, boolean[][] danger) {
        danger[ranger.getRow()][ranger.getCol()] = true;
        int length = 1;

        int[] signs = {-1, 1};

        for (int sign : signs) {
            int rowChange = ranger.getRowChange() * sign;
            int colChange = ranger.getColChange() * sign;

            int row = ranger.getRow() + rowChange;
            int col = ranger.getCol() + colChange;

            while (board.isWalkable(row, col)) {
                danger[row][col] = true;
                length++;

                row += rowChange;
                col += colChange;
            }
        }

        return length;
    }

    private boolean pathsOverlap(boolean[][] first, boolean[][] second) {
        for (int row = 0; row < first.length; row++) {
            for (int col = 0; col < first[row].length; col++) {
                if (first[row][col] && second[row][col]) {
                    return true;
                }
            }
        }

        return false;
    }
}
