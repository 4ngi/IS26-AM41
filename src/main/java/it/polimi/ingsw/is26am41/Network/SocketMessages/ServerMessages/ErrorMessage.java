package it.polimi.ingsw.is26am41.Network.SocketMessages.ServerMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

public record ErrorMessage(
        String error
) implements Message {
    /**
     * Returns the type identifying this message as an error message.
     *
     * @return the error message type
     */
    @Override
    public MessageType getType() { return MessageType.ERROR; }
}