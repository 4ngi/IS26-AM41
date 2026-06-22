package it.polimi.ingsw.is26am41.Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Provides JDBC connections to the remote Mesos leaderboard database.
 */
public class DatabaseConnection {

    private static final String URL =
            "jdbc:postgresql://ep-dry-lab-asgp8nxg.c-4.eu-central-1.aws.neon.tech/"
                    + "neondb?sslmode=require"
                    + "&channelBinding=require"
                    + "&connectTimeout=15"
                    + "&socketTimeout=30";

    private static final String USER = "mesos_app";
    private static final String PASSWORD = "Speriamo-di-laurearci";

    private static final int MAX_ATTEMPTS = 4;
    private static final long RETRY_DELAY_MS = 2_000L;

    private DatabaseConnection() {
    }

    /**
     * Opens a connection to the remote PostgreSQL database.
     * Retries because Neon may need time to wake a suspended compute.
     *
     * @return an active JDBC connection
     * @throws SQLException if the connection cannot be established
     */
    public static Connection getConnection() throws SQLException {
        SQLException lastException = null;

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                return DriverManager.getConnection(URL, USER, PASSWORD);

            } catch (SQLException e) {
                lastException = e;

                System.err.println(
                        "Database connection attempt "
                                + attempt + "/" + MAX_ATTEMPTS
                                + " failed: " + e.getMessage()
                );

                if (attempt == MAX_ATTEMPTS) {
                    break;
                }

                try {
                    Thread.sleep(RETRY_DELAY_MS);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new SQLException(
                            "Interrupted while waiting for Neon to wake up.",
                            interrupted
                    );
                }
            }
        }

        throw lastException;
    }

    /**
     * Tests the connection to the remote database.
     *
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        System.out.println("[DB] Testing database connection...");

        try (Connection connection = getConnection()) {
            System.out.println("[DB] Connected successfully.");
            System.out.println("[DB] Product: "
                    + connection.getMetaData().getDatabaseProductName());
            System.out.println("[DB] URL: "
                    + connection.getMetaData().getURL());

        } catch (SQLException e) {
            System.err.println("[DB] Database connection failed.");
            e.printStackTrace();
        }
    }
}