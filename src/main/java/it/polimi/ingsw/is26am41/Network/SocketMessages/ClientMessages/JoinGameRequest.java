package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

public record JoinGameRequest(
        String token,
        int gameId,
        String nickname,
        Totem totem
) implements Message {

    /**
     * Returns the type identifying this message as a game join request.
     *
     * @return the join game request message type
     */
    @Override
    public MessageType getType() {
        return MessageType.JOIN_GAME_REQUEST;
    }
}
