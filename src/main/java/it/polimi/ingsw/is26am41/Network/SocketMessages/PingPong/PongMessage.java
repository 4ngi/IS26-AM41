package it.polimi.ingsw.is26am41.Network.SocketMessages.PingPong;

import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

public record PongMessage() implements Message {
    @Override
    public MessageType getType() {
        return MessageType.PONG;
    }
}
