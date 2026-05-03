package it.polimi.ingsw.is26am41.Model.Cards.Decks;

import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class TribeDeckTest {

    private TribeCardInterface card() {
        return mock(TribeCardInterface.class);
    }

    @Nested
    @DisplayName("draw")
    class DrawTest {

        @Test
        @DisplayName("draw returns the requested number of cards from the top of the deck in order")
        void drawReturnsRequestedCardsInOrder() {
            TribeCardInterface first = card();
            TribeCardInterface second = card();
            TribeCardInterface third = card();

            TribeDeck deck = new TribeDeck(new ArrayList<>(List.of(first, second, third)));

            ArrayList<TribeCardInterface> drawn = deck.draw(2);

            assertEquals(List.of(first, second), drawn);
        }

        @Test
        @DisplayName("draw removes drawn cards from the deck")
        void drawRemovesDrawnCardsFromDeck() {
            TribeCardInterface first = card();
            TribeCardInterface second = card();
            TribeCardInterface third = card();

            TribeDeck deck = new TribeDeck(new ArrayList<>(List.of(first, second, third)));

            ArrayList<TribeCardInterface> firstDraw = deck.draw(2);
            ArrayList<TribeCardInterface> secondDraw = deck.draw(2);

            assertEquals(List.of(first, second), firstDraw);
            assertEquals(List.of(third), secondDraw);
        }

        @Test
        @DisplayName("draw with amount greater than available cards returns all remaining cards")
        void drawMoreThanAvailableReturnsAllRemainingCards() {
            TribeCardInterface first = card();
            TribeCardInterface second = card();

            TribeDeck deck = new TribeDeck(new ArrayList<>(List.of(first, second)));

            ArrayList<TribeCardInterface> drawn = deck.draw(5);

            assertEquals(List.of(first, second), drawn);
            assertTrue(deck.draw(1).isEmpty());
        }

        @Test
        @DisplayName("draw from empty deck returns an empty list")
        void drawFromEmptyDeckReturnsEmptyList() {
            TribeDeck deck = new TribeDeck(new ArrayList<>());

            ArrayList<TribeCardInterface> drawn = deck.draw(3);

            assertTrue(drawn.isEmpty());
        }

        @Test
        @DisplayName("draw zero cards returns empty list and leaves deck unchanged")
        void drawZeroCardsReturnsEmptyListAndLeavesDeckUnchanged() {
            TribeCardInterface first = card();
            TribeCardInterface second = card();

            TribeDeck deck = new TribeDeck(new ArrayList<>(List.of(first, second)));

            ArrayList<TribeCardInterface> drawn = deck.draw(0);

            assertTrue(drawn.isEmpty());
            assertEquals(List.of(first, second), deck.draw(2));
        }

        @Test
        @DisplayName("draw negative amount returns empty list and leaves deck unchanged according to current implementation")
        void drawNegativeAmountReturnsEmptyListAndLeavesDeckUnchanged() {
            TribeCardInterface first = card();
            TribeCardInterface second = card();

            TribeDeck deck = new TribeDeck(new ArrayList<>(List.of(first, second)));

            ArrayList<TribeCardInterface> drawn = deck.draw(-3);

            assertTrue(drawn.isEmpty());
            assertEquals(List.of(first, second), deck.draw(2));
        }
    }

    @Nested
    @DisplayName("drawOne")
    class DrawOneTest {

        @Test
        @DisplayName("drawOne returns the first card")
        void drawOneReturnsFirstCard() {
            TribeCardInterface first = card();
            TribeCardInterface second = card();

            TribeDeck deck = new TribeDeck(new ArrayList<>(List.of(first, second)));

            TribeCardInterface drawn = deck.drawOne();

            assertSame(first, drawn);
        }

        @Test
        @DisplayName("drawOne removes the returned card from the deck")
        void drawOneRemovesReturnedCardFromDeck() {
            TribeCardInterface first = card();
            TribeCardInterface second = card();

            TribeDeck deck = new TribeDeck(new ArrayList<>(List.of(first, second)));

            TribeCardInterface drawnOne = deck.drawOne();
            ArrayList<TribeCardInterface> drawnRemaining = deck.draw(1);

            assertSame(first, drawnOne);
            assertEquals(List.of(second), drawnRemaining);
        }

        @Test
        @DisplayName("drawOne after draw continues from the current top card")
        void drawOneAfterDrawContinuesFromCurrentTopCard() {
            TribeCardInterface first = card();
            TribeCardInterface second = card();
            TribeCardInterface third = card();

            TribeDeck deck = new TribeDeck(new ArrayList<>(List.of(first, second, third)));

            ArrayList<TribeCardInterface> drawn = deck.draw(2);
            TribeCardInterface drawnOne = deck.drawOne();

            assertEquals(List.of(first, second), drawn);
            assertSame(third, drawnOne);
        }

        @Test
        @DisplayName("drawOne on empty deck throws IndexOutOfBoundsException")
        void drawOneOnEmptyDeckThrows() {
            TribeDeck deck = new TribeDeck(new ArrayList<>());

            assertThrows(IndexOutOfBoundsException.class, deck::drawOne);
        }
    }

    @Nested
    @DisplayName("Input list ownership")
    class InputListOwnershipTest {

        @Test
        @DisplayName("Constructor keeps the original list reference according to current implementation")
        void constructorKeepsOriginalListReferenceAccordingToCurrentImplementation() {
            TribeCardInterface first = card();
            TribeCardInterface second = card();

            ArrayList<TribeCardInterface> source = new ArrayList<>(List.of(first));
            TribeDeck deck = new TribeDeck(source);

            source.add(second);

            assertEquals(List.of(first, second), deck.draw(2));
        }

        @Test
        @DisplayName("Drawing from deck mutates the original source list according to current implementation")
        void drawingFromDeckMutatesOriginalSourceListAccordingToCurrentImplementation() {
            TribeCardInterface first = card();
            TribeCardInterface second = card();

            ArrayList<TribeCardInterface> source = new ArrayList<>(List.of(first, second));
            TribeDeck deck = new TribeDeck(source);

            ArrayList<TribeCardInterface> drawn = deck.draw(1);

            assertEquals(List.of(first), drawn);
            assertEquals(List.of(second), source);
        }
    }
}