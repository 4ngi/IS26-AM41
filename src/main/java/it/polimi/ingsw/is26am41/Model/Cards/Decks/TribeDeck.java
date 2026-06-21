package it.polimi.ingsw.is26am41.Model.Cards.Decks;

import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;

import java.util.ArrayList;

public class TribeDeck implements TribeDeckInterface{

    private ArrayList<TribeCardInterface> deck;

    public TribeDeck(ArrayList<TribeCardInterface> deck) {
        this.deck = deck;
    }

    @Override
    public ArrayList<TribeCardInterface> draw(int i) {
        ArrayList<TribeCardInterface> drawn = new ArrayList<>();

        for (int j = 0; j < i && !deck.isEmpty(); j++) {
            drawn.add(deck.remove(0)); // draws the card from the top of the deck
        }

        return drawn;
    }

    @Override
    public TribeCardInterface drawOne() {
        return deck.remove(0);
    }

    @Override
    public Era readNextEra() {
        if  (deck.isEmpty()) return Era.INVALID;
        return deck.getFirst().getEra();
    }
}
