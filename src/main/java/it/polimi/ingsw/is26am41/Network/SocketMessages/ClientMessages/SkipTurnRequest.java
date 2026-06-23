package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

public record SkipTurnRequest(
        String token
) implements Message {

    /**
     * Returns the type identifying this message as a request to skip the current turn.
     *
     * @return the skip turn request message type
     */
    @Override
    public MessageType getType() {
        return MessageType.SKIP_TURN_REQUEST;
    }
}
