//package it.polimi.ingsw.is26am41.Cards;
//
//import it.polimi.ingsw.is26am41.Board.CardRowInterface;
//import it.polimi.ingsw.is26am41.Cards.Decks.TribeDeck;
//import it.polimi.ingsw.is26am41.Enums.Era;
//import org.junit.jupiter.api.Test;
//
//import java.util.ArrayList;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class TribeDeckTest {
//
//    private static class FakeTribeCard extends TribeCard {
//        public FakeTribeCard(int id, Era era, int minPlayers) {
//            super(id, era, minPlayers);
//        }
//
//        @Override
//        public void addToRow(CardRowInterface cardRowInterface) {
//            // not needed for TribeDeck tests
//        }
//    }
//
//    @Test
//    void drawShouldReturnRequiredNumberOfCardsInCorrectOrder() {
//        ArrayList<TribeCardInterface> deck = new ArrayList<>();
//        TribeCardInterface first = new FakeTribeCard(1, Era.I, 2);
//        TribeCardInterface second = new FakeTribeCard(2, Era.II, 2);
//        TribeCardInterface third = new FakeTribeCard(3, Era.III, 2);
//
//        deck.add(first);
//        deck.add(second);
//        deck.add(third);
//
//        TribeDeck tribeDeck = new TribeDeck(deck);
//
//        ArrayList<TribeCardInterface> drawn = tribeDeck.draw(2);
//
//        assertEquals(2, drawn.size());
//        assertSame(first, drawn.get(0));
//        assertSame(second, drawn.get(1));
//        assertEquals(1, deck.size());
//        assertSame(third, deck.get(0));
//    }
//
//    @Test
//    void drawShouldReturnAllRemainingCardsIfRequestExceedsDeckSize() {
//        ArrayList<TribeCardInterface> deck = new ArrayList<>();
//        TribeCardInterface first = new FakeTribeCard(1, Era.I, 2);
//        TribeCardInterface second = new FakeTribeCard(2, Era.II, 2);
//
//        deck.add(first);
//        deck.add(second);
//
//        TribeDeck tribeDeck = new TribeDeck(deck);
//
//        ArrayList<TribeCardInterface> drawn = tribeDeck.draw(5);
//
//        assertEquals(2, drawn.size());
//        assertSame(first, drawn.get(0));
//        assertSame(second, drawn.get(1));
//        assertTrue(deck.isEmpty());
//    }
//
//    @Test
//    void drawFromEmptyDeckShouldReturnEmptyList() {
//        ArrayList<TribeCardInterface> deck = new ArrayList<>();
//        TribeDeck tribeDeck = new TribeDeck(deck);
//
//        ArrayList<TribeCardInterface> drawn = tribeDeck.draw(3);
//
//        assertNotNull(drawn);
//        assertTrue(drawn.isEmpty());
//        assertTrue(deck.isEmpty());
//    }
//
//    @Test
//    void drawZeroShouldReturnEmptyListAndLeaveDeckUnchanged() {
//        ArrayList<TribeCardInterface> deck = new ArrayList<>();
//        TribeCardInterface first = new FakeTribeCard(1, Era.I, 2);
//        deck.add(first);
//
//        TribeDeck tribeDeck = new TribeDeck(deck);
//
//        ArrayList<TribeCardInterface> drawn = tribeDeck.draw(0);
//
//        assertNotNull(drawn);
//        assertTrue(drawn.isEmpty());
//        assertEquals(1, deck.size());
//        assertSame(first, deck.get(0));
//    }
//
//    @Test
//    void drawShouldEmptyDeckWhenDrawingExactDeckSize() {
//        ArrayList<TribeCardInterface> deck = new ArrayList<>();
//        TribeCardInterface first = new FakeTribeCard(1, Era.I, 2);
//        TribeCardInterface second = new FakeTribeCard(2, Era.II, 2);
//
//        deck.add(first);
//        deck.add(second);
//
//        TribeDeck tribeDeck = new TribeDeck(deck);
//
//        ArrayList<TribeCardInterface> drawn = tribeDeck.draw(2);
//
//        assertEquals(2, drawn.size());
//        assertTrue(deck.isEmpty());
//    }
//}