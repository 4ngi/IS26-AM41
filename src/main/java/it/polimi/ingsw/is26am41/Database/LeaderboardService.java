package it.polimi.ingsw.is26am41.Database;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Coordinates leaderboard operations between the application layer
 * and the persistence layer.
 */
public class LeaderboardService {

    private final LeaderboardRepository repository;

    /**
     * Creates a service with its default repository.
     */
    public LeaderboardService() {
        this(new LeaderboardRepository());
    }

    /**
     * Creates a service using the provided repository.
     *
     * @param repository repository used to access the database
     */
    public LeaderboardService(LeaderboardRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    /**
     * Saves all final results of one game and returns the leaderboard
     * position assigned to each player.
     *
     * @param entries one leaderboard entry for each player in the game
     * @return a map associating each nickname with its leaderboard position
     * @throws SQLException if saving or ranking one of the entries fails
     */
    public Map<String, Integer> saveGameResultsAndGetPositions(
            List<LeaderboardEntry> entries
    ) throws SQLException {

        Map<String, Long> entryIds = new HashMap<>();

        for (LeaderboardEntry entry : entries) {
            long entryId = repository.saveAndReturnId(entry);
            entryIds.put(entry.nickname(), entryId);
        }

        Map<String, Integer> positions = new HashMap<>();

        for (Map.Entry<String, Long> savedEntry : entryIds.entrySet()) {
            int position = repository.getPosition(savedEntry.getValue());
            positions.put(savedEntry.getKey(), position);
        }

        return positions;
    }

    /**
     * Returns the ordered leaderboard for a given player count.
     *
     * @param playerCount number of players in the games to include
     * @return ordered leaderboard entries
     * @throws SQLException if the leaderboard cannot be read
     */
    public List<LeaderboardEntry> getLeaderboard(int playerCount) throws SQLException {
        return repository.getLeaderboard(playerCount);
    }
}