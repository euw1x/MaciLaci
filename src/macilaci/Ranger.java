/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package macilaci;

/**
 *

 */
public class Ranger extends GameCharacter {

    private int rowChange;
    private int colChange;

    public Ranger(int row, int col, int rowChange, int colChange) {
        super(row, col);

        this.rowChange = rowChange;
        this.colChange = colChange;
    }

    public int getRowChange() {
        return rowChange;
    }

    public int getColChange() {
        return colChange;
    }

    public void move(Board board) {
        int newRow = getRow() + rowChange;
        int newCol = getCol() + colChange;

        if (board.isWalkable(newRow, newCol)) {
            setPosition(newRow, newCol);
        } else {
            rowChange = -rowChange;
            colChange = -colChange;
        }
    }

    public boolean detectsPlayer(Player player) {
        int frontRow = getRow() + rowChange;
        int frontCol = getCol() + colChange;

        return (player.getRow() == getRow()
                && player.getCol() == getCol())
                || (player.getRow() == frontRow
                && player.getCol() == frontCol);
    }
}
