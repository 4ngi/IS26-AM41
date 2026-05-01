package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

import java.io.Serializable;

public record PlaceTotemRequest(
        String token,
        char tileId
) implements Message, Serializable {

    @Override
    public MessageType getType() {
        return MessageType.PLACE_TOTEM_REQUEST;
    }
}
