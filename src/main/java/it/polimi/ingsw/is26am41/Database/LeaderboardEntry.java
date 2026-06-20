package it.polimi.ingsw.is26am41.Database;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents one persisted leaderboard result.
 */
public record LeaderboardEntry(
        String nickname,
        int score,
        LocalDate playedOn,
        int playerCount
) implements Serializable {
}
