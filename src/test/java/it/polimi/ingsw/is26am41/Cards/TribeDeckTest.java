package it.polimi.ingsw.is26am41.Cards;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class TribeDeckTest {

    @Test
    void testDrawExactNumberOfCards() {
        TribeCardInterface c1 = new EventCard(false, 1, 1, 1);
        TribeCardInterface c2 = new EventCard(false, 2, 2, 2);
        TribeCardInterface c3 = new EventCard(false, 3, 3, 3);

        ArrayList<TribeCardInterface> deckList = new ArrayList<>();
        deckList.add(c1);
        deckList.add(c2);
        deckList.add(c3);

        TribeDeck deck = new TribeDeck(deckList);

        ArrayList<TribeCardInterface> drawn = deck.draw(2);

        assertEquals(2, drawn.size());
        assertEquals(c1, drawn.get(0));
        assertEquals(c2, drawn.get(1));
    }

    @Test
    void testDrawRemovesCardsFromDeck() {
        TribeCardInterface c1 = new EventCard(false, 1, 1, 1);
        TribeCardInterface c2 = new EventCard(false, 2, 2, 2);

        ArrayList<TribeCardInterface> deckList = new ArrayList<>();
        deckList.add(c1);
        deckList.add(c2);

        TribeDeck deck = new TribeDeck(deckList);

        deck.draw(1);

        ArrayList<TribeCardInterface> remaining = deck.draw(1);

        assertEquals(1, remaining.size());
        assertEquals(c2, remaining.get(0));
    }

    @Test
    void testDrawMoreThanAvailable() {
        TribeCardInterface c1 = new EventCard(false, 1, 1, 1);
        TribeCardInterface c2 = new EventCard(false, 2, 2, 2);

        ArrayList<TribeCardInterface> deckList = new ArrayList<>();
        deckList.add(c1);
        deckList.add(c2);

        TribeDeck deck = new TribeDeck(deckList);

        ArrayList<TribeCardInterface> drawn = deck.draw(5);

        assertEquals(2, drawn.size());
        assertEquals(c1, drawn.get(0));
        assertEquals(c2, drawn.get(1));
    }

    @Test
    void testDrawFromEmptyDeck() {
        ArrayList<TribeCardInterface> deckList = new ArrayList<>();

        TribeDeck deck = new TribeDeck(deckList);

        ArrayList<TribeCardInterface> drawn = deck.draw(3);

        assertTrue(drawn.isEmpty());
    }

    @Test
    void testDrawZeroCards() {
        TribeCardInterface c1 = new EventCard(false, 1, 1, 1);

        ArrayList<TribeCardInterface> deckList = new ArrayList<>();
        deckList.add(c1);

        TribeDeck deck = new TribeDeck(deckList);

        ArrayList<TribeCardInterface> drawn = deck.draw(0);

        assertTrue(drawn.isEmpty());

        ArrayList<TribeCardInterface> stillThere = deck.draw(1);
        assertEquals(1, stillThere.size());
        assertEquals(c1, stillThere.get(0));
    }
}