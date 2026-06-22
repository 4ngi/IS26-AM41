package it.polimi.ingsw.is26am41.Network.SocketMessages;

import java.io.Serializable;

/**
 * Marker interface for all socket messages exchanged between client and server.
 *
 * <p>All implementations must be {@link Serializable} and declare their {@link MessageType}.
 */
public interface Message extends Serializable {

    /**
     * Returns the type of this message.
     *
     * @return the {@link MessageType} identifying this message
     */
    MessageType getType();
}