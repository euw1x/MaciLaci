/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package macilaci;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.util.ArrayList;

/**
 *

 */
public class Database {

    private final Connection connection;

    public Database() throws SQLException {
        Properties connectionProps = new Properties();

        connectionProps.put("user", System.getenv().getOrDefault("MACILACI_DB_USER", "macilaci_user"));
        connectionProps.put("password", System.getenv().getOrDefault("MACILACI_DB_PASSWORD", ""));
        connectionProps.put("serverTimezone", "UTC");

        String dbURL = System.getenv().getOrDefault("MACILACI_DB_URL", "jdbc:mysql://localhost:3306/macilaci");

        connection = DriverManager.getConnection(dbURL, connectionProps);
    }

    public void insertScore(String name, int score, long elapsedTime)
            throws SQLException {

        String query = "INSERT INTO highscores (name, score, elapsed_time) "
                + "VALUES (?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, name);
            statement.setInt(2, score);
            statement.setLong(3, elapsedTime);

            statement.executeUpdate();
        }
    }

    public ArrayList<HighScore> getHighScores() throws SQLException {
        String query = "SELECT * FROM highscores "
                + "ORDER BY score DESC, elapsed_time ASC LIMIT 10";

        ArrayList<HighScore> highScores = new ArrayList<>();

        try (Statement statement = connection.createStatement();
            ResultSet results = statement.executeQuery(query)) {

            while (results.next()) {
                String name = results.getString("name");
                int score = results.getInt("score");
                long elapsedTime = results.getLong("elapsed_time");

                highScores.add(new HighScore(name, score, elapsedTime));
            }
        }

        return highScores;
    }

    public void close() throws SQLException {
        connection.close();
    }
}
