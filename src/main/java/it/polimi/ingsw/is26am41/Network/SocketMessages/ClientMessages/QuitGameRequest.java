package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

/**
 * Client request to leave the current game session.
 *
 * @param token the authentication token of the requesting client
 */
public record QuitGameRequest(String token) implements Message {

    @Override
    public MessageType getType() { return MessageType.QUIT_GAMES_REQUEST; }
}