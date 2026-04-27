package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

public record PickCardRequest(
        String token,
        int cardId,
        boolean isUpperRow
) implements Message {

    @Override
    public MessageType getType() {
        return MessageType.PICK_CARD_REQUEST;
    }
}