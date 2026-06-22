package it.polimi.ingsw.is26am41.Network.SocketMessages.PingPong;

import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

/** Heartbeat request sent to verify that the connection is still alive. */
public record PingMessage() implements Message {

    @Override
    public MessageType getType() { return MessageType.PING; }
}