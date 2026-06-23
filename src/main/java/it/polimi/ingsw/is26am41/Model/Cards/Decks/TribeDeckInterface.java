package it.polimi.ingsw.is26am41.Model.Cards.Decks;

import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;

import java.util.ArrayList;


/**
 * Defines the operations available on the tribe deck.
 */
public interface TribeDeckInterface {
    /**
     * Draws up to the requested number of cards from the deck.
     *
     * @param i the maximum number of cards to draw
     * @return the drawn tribe cards
     */
    ArrayList<TribeCardInterface> draw(int i);

    /**
     * Draws one card from the deck.
     *
     * @return the drawn tribe card
     */
    TribeCardInterface drawOne();

    /**
     * Returns the era of the next card in the deck.
     *
     * @return the next card era
     */
    Era readNextEra();
}
