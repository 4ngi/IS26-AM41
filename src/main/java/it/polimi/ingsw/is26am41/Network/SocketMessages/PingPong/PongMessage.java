package it.polimi.ingsw.is26am41.Network.SocketMessages.PingPong;

import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

/**
 * Heartbeat response sent in reply to a {@link PingMessage}.
 *
 * @param token the authentication token of the responding client
 */
public record PongMessage(String token) implements Message {

    @Override
    public MessageType getType() { return MessageType.PONG; }
}