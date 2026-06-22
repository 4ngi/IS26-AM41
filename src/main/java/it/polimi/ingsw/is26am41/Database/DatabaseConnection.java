package it.polimi.ingsw.is26am41.Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Provides JDBC connections to the remote Mesos leaderboard database.
 */
public final class DatabaseConnection {

    private static final String DATABASE_URL =
            "jdbc:postgresql://ep-dry-lab-asgp8nxg.c-4.eu-central-1.aws.neon.tech/" +
                    "neondb?sslmode=require" +
                    "&channelBinding=require" +
                    "&connectTimeout=15" +
                    "&socketTimeout=30";

    private static final String DATABASE_USER =
            "mesos_app";

    private static final String DATABASE_PASSWORD =
            "Speriamo-di-laurearci";

    private static final int MAX_CONNECTION_ATTEMPTS = 4;
    private static final long RETRY_DELAY_MILLIS = 2_000L;

    private DatabaseConnection() {
    }

    /**
     * Opens a connection to the remote PostgreSQL database.
     * Retries the connection because the remote database may require time
     * to resume from an inactive state.
     *
     * @return an active JDBC connection
     * @throws SQLException if the connection cannot be established
     */
    public static Connection getConnection() throws SQLException {
        SQLException lastSqlException = null;

        for (int attempt = 1; attempt <= MAX_CONNECTION_ATTEMPTS; attempt++) {
            try {
                return DriverManager.getConnection(
                        DATABASE_URL,
                        DATABASE_USER,
                        DATABASE_PASSWORD
                );

            } catch (SQLException exception) {
                lastSqlException = exception;

                System.err.println(
                        "Database connection attempt "
                                + attempt + "/" + MAX_CONNECTION_ATTEMPTS
                                + " failed: " + exception.getMessage()
                );

                if (attempt == MAX_CONNECTION_ATTEMPTS) {
                    break;
                }

                waitBeforeRetry();
            }
        }

        throw lastSqlException;
    }

    /**
     * Waits before attempting another database connection.
     *
     * @throws SQLException if the current thread is interrupted while waiting
     */
    private static void waitBeforeRetry() throws SQLException {
        try {
            Thread.sleep(RETRY_DELAY_MILLIS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();

            throw new SQLException(
                    "Interrupted while waiting for Neon to wake up.",
                    exception
            );
        }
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
            System.out.println(
                    "[DB] Product: "
                            + connection.getMetaData().getDatabaseProductName()
            );
            System.out.println(
                    "[DB] URL: " + connection.getMetaData().getURL()
            );

        } catch (SQLException exception) {
            System.err.println("[DB] Database connection failed.");
            exception.printStackTrace();
        }
    }
}