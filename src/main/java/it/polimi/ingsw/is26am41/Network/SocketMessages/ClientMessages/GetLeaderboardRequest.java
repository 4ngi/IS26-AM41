package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

import java.io.Serializable;

/**
 * Requests the leaderboard for games with a given number of players.
 *
 * @param token client authentication token
 * @param numPlayers number of players in the requested leaderboard
 */
public record GetLeaderboardRequest(
        String token,
        int numPlayers
) implements Message {
    /**
     * Returns the type identifying this message as a leaderboard request.
     *
     * @return the get leaderboard request message type
     */
    @Override
    public MessageType getType() {
        return MessageType.GET_LEADERBOARD_REQUEST;
    }
}