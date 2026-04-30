package it.polimi.ingsw.is26am41.Network.SocketMessages.ServerMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

public record UpdateMessage(
        String eventType,
        String eventJson   // l'evento serializzato dentro
) implements Message {
    @Override
    public MessageType getType() { return MessageType.UPDATE; }
}
