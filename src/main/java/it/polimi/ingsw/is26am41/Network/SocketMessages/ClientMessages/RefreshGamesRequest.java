package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

public record RefreshGamesRequest(String token) implements Message {
    @Override
    public MessageType getType() {
        return MessageType.REFRESH_GAMES_REQUEST;
    }
}