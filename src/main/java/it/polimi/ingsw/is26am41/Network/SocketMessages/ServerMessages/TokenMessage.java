package it.polimi.ingsw.is26am41.Network.SocketMessages.ServerMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

/**
 * Server message carrying the authentication token assigned to a newly connected client.
 *
 * @param token the authentication token
 */
public record TokenMessage(String token) implements Message {

    @Override
    public MessageType getType() { return MessageType.TOKEN; }
}