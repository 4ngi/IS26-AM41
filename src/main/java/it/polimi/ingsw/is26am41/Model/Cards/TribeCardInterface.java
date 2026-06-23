package it.polimi.ingsw.is26am41.Model.Cards;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;

/**
 * Defines the operations available to cards belonging to the tribe deck.
 */
public interface TribeCardInterface {
    /**
     * Adds this card to the specified card row.
     *
     * @param cardRow the row receiving this card
     */
    void addToRow(CardRowInterface cardRow);
    /**
     * Returns the era of this card.
     *
     * @return the card era
     */
    Era getEra();
    /**
     * Returns the identifier of this card.
     *
     * @return the card identifier
     */
    int getId();
}
