/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package macilaci;

import java.util.Arrays;

/**
 *

 */
public class Board {

    private final int rows;
    private final int cols;
    private final Tile[][] cells;

    public Board(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;

        cells = new Tile[rows][cols];

        for (int row = 0; row < rows; row++) {
            Arrays.fill(cells[row], Tile.EMPTY);
        }
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public int getStartRow() {
        return rows - 1;
    }

    public int getStartCol() {
        return 0;
    }

    public Tile getCell(int row, int col) {
        return cells[row][col];
    }

    public void setCell(int row, int col, Tile type) {
        cells[row][col] = type;
    }

    public boolean isWalkable(int row, int col) {
        return row >= 0 && row < rows
                && col >= 0 && col < cols
                && cells[row][col] != Tile.TREE
                && cells[row][col] != Tile.MOUNTAIN;
    }
}
