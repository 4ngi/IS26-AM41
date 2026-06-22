package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;

/**
 * Client request to pick a card from the board.
 *
 * @param token  the authentication token of the requesting client
 * @param cardId the identifier of the card to pick
 */
public record PickCardRequest(String token, int cardId) implements Message {

    @Override
    public MessageType getType() { return MessageType.PICK_CARD_REQUEST; }
}