/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package macilaci;

/**
 *

 */
public class HighScore {

    private final String name;
    private final int score;
    private final long elapsedTime;

    public HighScore(String name, int score, long elapsedTime) {
        this.name = name;
        this.score = score;
        this.elapsedTime = elapsedTime;
    }

    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }

    public long getElapsedTime() {
        return elapsedTime;
    }
}
