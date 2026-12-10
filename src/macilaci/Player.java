/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package macilaci;

/**
 *

 */
public class Player extends GameCharacter {

    private static final int MAX_LIVES = 3;
    private static final int MOVE_COOLDOWN = 200;

    private int lives = MAX_LIVES;
    private long lastMoveTime = 0;

    public Player(int row, int col) {
        super(row, col);
    }

    public int getLives() {
        return lives;
    }

    public boolean move(Board board, int rowChange, int colChange) {
        long currentTime = System.currentTimeMillis();

        if (currentTime - lastMoveTime < MOVE_COOLDOWN) {
            return false;
        }

        int newRow = getRow() + rowChange;
        int newCol = getCol() + colChange;

        if (!board.isWalkable(newRow, newCol)) {
            return false;
        }

        setPosition(newRow, newCol);
        lastMoveTime = currentTime;

        return true;
    }

    public void loseLife() {
        if (lives > 0) {
            lives--;
        }
    }

    public void returnToEntrance(Board board) {
        setPosition(board.getStartRow(), board.getStartCol());
    }
}
