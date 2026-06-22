package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

/**
 * Client request to place the player's totem on a board tile.
 *
 * @param token  the authentication token of the requesting client
 * @param tileId the identifier of the tile on which to place the totem
 */
public record PlaceTotemRequest(String token, char tileId) implements Message {

    @Override
    public MessageType getType() { return MessageType.PLACE_TOTEM_REQUEST; }
}