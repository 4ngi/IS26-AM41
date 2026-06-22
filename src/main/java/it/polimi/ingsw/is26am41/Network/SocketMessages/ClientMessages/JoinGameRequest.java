package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

/**
 * Client request to join an existing game session.
 *
 * @param token    the authentication token of the requesting client
 * @param gameId   the identifier of the game session to join
 * @param nickname the display name chosen by the player
 * @param totem    the {@link Totem} chosen by the player
 */
public record JoinGameRequest(String token, int gameId, String nickname, Totem totem) implements Message {

    @Override
    public MessageType getType() { return MessageType.JOIN_GAME_REQUEST; }
}