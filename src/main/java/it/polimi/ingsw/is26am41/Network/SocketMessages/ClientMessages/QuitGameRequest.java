package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

public record QuitGameRequest(String token) implements Message {
    /**
     * Returns the type identifying this message as a game quit request.
     *
     * @return the quit game request message type
     */
    @Override
    public MessageType getType() {
        return MessageType.QUIT_GAMES_REQUEST;
    }
}
