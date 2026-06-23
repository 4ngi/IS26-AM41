package it.polimi.ingsw.is26am41.Model.Cards;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;


/**
 * Defines a card that can be picked from a card row.
 */
public interface Pickable {

    /**
     * Adds this card to the specified player's tribe.
     *
     * @param playerInterface the player acquiring the card
     * @throws PickCardException if the card cannot be added to the tribe
     */
    void addToTribe(PlayerInterface playerInterface) throws PickCardException;

    /**
     * Removes this card from the specified card row.
     *
     * @param cardRowInterface the row containing this card
     */
    void removeFromRow(CardRowInterface cardRowInterface);

    /**
     * Returns the identifier of this card.
     *
     * @return the card identifier
     */
    int getId();
}
