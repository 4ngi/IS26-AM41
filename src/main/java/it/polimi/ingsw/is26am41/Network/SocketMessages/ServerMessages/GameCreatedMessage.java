package it.polimi.ingsw.is26am41.Network.SocketMessages.ServerMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

public record GameCreatedMessage(
        int gameId
) implements Message {
    @Override
    public MessageType getType() { return MessageType.GAME_CREATED; }
}