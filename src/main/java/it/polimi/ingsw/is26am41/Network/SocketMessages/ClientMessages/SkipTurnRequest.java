package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

/**
 * Client request to skip the current turn.
 *
 * @param token the authentication token of the requesting client
 */
public record SkipTurnRequest(String token) implements Message {

    @Override
    public MessageType getType() { return MessageType.SKIP_TURN_REQUEST; }
}