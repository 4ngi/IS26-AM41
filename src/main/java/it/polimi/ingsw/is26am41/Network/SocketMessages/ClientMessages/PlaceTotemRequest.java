package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

public record PlaceTotemRequest(
        String token,
        char tileId
) implements Message{

    /**
     * Returns the type identifying this message as a totem placement request.
     *
     * @return the place totem request message type
     */
    @Override
    public MessageType getType() {
        return MessageType.PLACE_TOTEM_REQUEST;
    }
}
