package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

public record CreateGameRequest(
        String token,
        int numPlayers,
        String nickname,
        Totem totem
) implements Message {
    /**
     * Returns the type identifying this message as a game creation request.
     *
     * @return the create game request message type
     */
    @Override
    public MessageType getType() { return MessageType.CREATE_GAME_REQUEST; }
}

