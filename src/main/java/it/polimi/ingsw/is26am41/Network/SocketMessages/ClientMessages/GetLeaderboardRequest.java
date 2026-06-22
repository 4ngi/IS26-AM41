package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

/**
 * Client request to retrieve the leaderboard for a given player count.
 *
 * @param token      the authentication token of the requesting client
 * @param numPlayers the number of players for which to retrieve the leaderboard
 */
public record GetLeaderboardRequest(String token, int numPlayers) implements Message {

    @Override
    public MessageType getType() { return MessageType.GET_LEADERBOARD_REQUEST; }
}