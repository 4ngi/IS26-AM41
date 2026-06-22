package it.polimi.ingsw.is26am41.Network.SocketMessages;

import java.io.Serializable;

public interface Message extends Serializable {
    MessageType getType();
}
