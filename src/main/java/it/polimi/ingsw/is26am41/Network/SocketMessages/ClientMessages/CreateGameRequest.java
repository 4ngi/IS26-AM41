package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

/**
 * Client request to create a new game session.
 *
 * @param token      the authentication token of the requesting client
 * @param numPlayers the number of players for the new game session
 * @param nickname   the display name chosen by the player
 * @param totem      the {@link Totem} chosen by the player
 */
public record CreateGameRequest(String token, int numPlayers, String nickname, Totem totem) implements Message {

    @Override
    public MessageType getType() { return MessageType.CREATE_GAME_REQUEST; }
}