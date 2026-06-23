package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

public record SkipExtraPickRequest(
        String token
) implements Message {

    /**
     * Returns the type identifying this message as a request to skip an extra card selection.
     *
     * @return the skip extra pick request message type
     */
    @Override
    public MessageType getType() {
        return MessageType.SKIP_EXTRA_PICK_REQUEST;
    }
}
