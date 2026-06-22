package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

/**
 * Client request to retrieve the list of available game sessions.
 *
 * @param token the authentication token of the requesting client
 */
public record GetGamesRequest(String token) implements Message {

    @Override
    public MessageType getType() { return MessageType.GET_GAMES_REQUEST; }
}