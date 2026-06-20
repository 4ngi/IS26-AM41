package it.polimi.ingsw.is26am41.Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Provides JDBC connections to the remote Mesos leaderboard database.
 */
public class DatabaseConnection {

    private static final String URL =
            "jdbc:postgresql://ep-dry-lab-asgp8nxg-pooler.c-4.eu-central-1.aws.neon.tech/"
                    + "neondb?sslmode=require&channelBinding=require";
    /*
     * This account has only SELECT and INSERT privileges on leaderboard.
     */
    private static final String USER = "mesos_app";
    private static final String PASSWORD = "Speriamo-di-laurearci";

    private DatabaseConnection() {
    }

    /**
     * Opens a new connection to the remote PostgreSQL database.
     *
     * @return an active JDBC connection
     * @throws SQLException if the connection cannot be established
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**

     * Tests the connection to the remote database.

     *

     * @param args unused command-line arguments

     */
/*
    public static void main(String[] args) {

        try (Connection connection = getConnection()) {
            System.out.println("Connected to database: "
                    + connection.getMetaData().getDatabaseProductName());
        } catch (SQLException e) {
            System.err.println("Database connection failed.");
            e.printStackTrace();
        }
    }*/
}
