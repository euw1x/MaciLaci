/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package macilaci;

/**
 *

 */
public abstract class GameCharacter {

    private int row;
    private int col;

    public GameCharacter(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    protected void setPosition(int row, int col) {
        this.row = row;
        this.col = col;
    }
}
