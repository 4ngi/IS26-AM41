package it.polimi.ingsw.is26am41.Network.SocketMessages.ServerMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

/**
 * Server message carrying an error description.
 *
 * @param error human-readable description of the error
 */
public record ErrorMessage(String error) implements Message {

    @Override
    public MessageType getType() { return MessageType.ERROR; }
}