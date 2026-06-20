package it.polimi.ingsw.is26am41.Database;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles persistence operations for the leaderboard table.
 */
public class LeaderboardRepository {

    /**
     * Saves one leaderboard entry and returns its generated identifier.
     *
     * @param entry result to save
     * @return generated identifier of the saved entry
     * @throws SQLException if the insert fails
     */
    public long saveAndReturnId(LeaderboardEntry entry) throws SQLException {
        String sql = """
                INSERT INTO leaderboard (nickname, score, played_on, player_count)
                VALUES (?, ?, ?, ?)
                RETURNING id
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, entry.nickname());
            statement.setInt(2, entry.score());
            statement.setDate(3, Date.valueOf(entry.playedOn()));
            statement.setInt(4, entry.playerCount());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException("Leaderboard entry was not saved.");
                }

                return resultSet.getLong("id");
            }
        }
    }

    /**
     * Returns the ordered leaderboard for a given number of players.
     *
     * @param playerCount number of players in the game
     * @return ordered leaderboard entries
     * @throws SQLException if the query fails
     */
    public List<LeaderboardEntry> getLeaderboard(int playerCount)
            throws SQLException {

        String sql = """
                SELECT nickname, score, played_on, player_count
                FROM leaderboard
                WHERE player_count = ?
                ORDER BY score DESC, played_on ASC, id ASC
                """;

        List<LeaderboardEntry> entries = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, playerCount);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    entries.add(new LeaderboardEntry(
                            resultSet.getString("nickname"),
                            resultSet.getInt("score"),
                            resultSet.getDate("played_on").toLocalDate(),
                            resultSet.getInt("player_count")
                    ));
                }
            }
        }

        return entries;
    }

    /**
     * Returns the leaderboard position of one saved entry.
     *
     * @param entryId identifier of the leaderboard entry
     * @return position of the entry among games with the same player count
     * @throws SQLException if the entry cannot be found or the query fails
     */
    public int getPosition(long entryId) throws SQLException {
        String sql = """
                SELECT position
                FROM (
                    SELECT id,
                           ROW_NUMBER() OVER (
                               PARTITION BY player_count
                               ORDER BY score DESC, played_on ASC, id ASC
                           ) AS position
                    FROM leaderboard
                ) ranked
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, entryId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException(
                            "Leaderboard entry not found: " + entryId
                    );
                }

                return resultSet.getInt("position");
            }
        }
    }
}