package it.polimi.ingsw.is26am41.Network.SocketMessages.ServerMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

public record TokenMessage(
        String token
) implements Message {
    /**
     * Returns the type identifying this message as a session token message.
     *
     * @return the token message type
     */
    @Override
    public MessageType getType() { return MessageType.TOKEN; }
}
