package it.polimi.ingsw.is26am41.Model.Cards.Decks;

import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;

import java.util.ArrayList;


/**
 * Represents the deck containing tribe cards.
 */
public class TribeDeck implements TribeDeckInterface{

    private ArrayList<TribeCardInterface> deck;

    /**
     * Creates a tribe deck with the provided cards.
     *
     * @param deck the cards composing the deck
     */
    public TribeDeck(ArrayList<TribeCardInterface> deck) {
        this.deck = deck;
    }

    /**
     * Draws up to the requested number of cards from the top of the deck.
     *
     * @param i the maximum number of cards to draw
     * @return the drawn cards
     */
    @Override
    public ArrayList<TribeCardInterface> draw(int i) {
        ArrayList<TribeCardInterface> drawn = new ArrayList<>();

        for (int j = 0; j < i && !deck.isEmpty(); j++) {
            drawn.add(deck.remove(0)); // draws the card from the top of the deck
        }

        return drawn;
    }

    /**
     * Draws one card from the top of the deck.
     *
     * @return the drawn card
     */
    @Override
    public TribeCardInterface drawOne() {
        return deck.remove(0);
    }

    /**
     * Returns the era of the next card in the deck.
     *
     * @return the next card era, or {@link Era#INVALID} if the deck is empty
     */
    @Override
    public Era readNextEra() {
        if  (deck.isEmpty()) return Era.INVALID;
        return deck.getFirst().getEra();
    }
}
