package it.polimi.ingsw.is26am41.Model.Cards.Decks;

import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link TribeDeck}.
 *
 * <p>Covers drawing multiple cards, drawing one card, empty-deck behavior,
 * zero and negative draw amounts, source-list ownership, and next-era reading.</p>
 */
class TribeDeckTest {

    /**
     * Creates a mocked tribe card with the given era.
     *
     * @param era era returned by the card
     * @return configured mocked tribe card
     */
    private TribeCardInterface createCard(Era era) {
        TribeCardInterface card = mock(TribeCardInterface.class);
        when(card.getEra()).thenReturn(era);
        return card;
    }

    /**
     * Creates a mocked tribe card without era stubbing.
     *
     * @return mocked tribe card
     */
    private TribeCardInterface createCard() {
        return mock(TribeCardInterface.class);
    }

    @Nested
    @DisplayName("draw")
    class DrawTest {

        /**
         * Verifies that draw returns requested cards from the top of the deck in order.
         */
        @Test
        @DisplayName("draw_WhenEnoughCardsAreAvailable_ReturnsRequestedCardsInOrder")
        void draw_WhenEnoughCardsAreAvailable_ReturnsRequestedCardsInOrder() {
            // Arrange
            TribeCardInterface first = createCard();
            TribeCardInterface second = createCard();
            TribeCardInterface third = createCard();
            TribeDeck deck = new TribeDeck(new ArrayList<>(List.of(first, second, third)));

            // Act
            ArrayList<TribeCardInterface> drawn = deck.draw(2);

            // Assert
            assertEquals(List.of(first, second), drawn);
        }

        /**
         * Verifies that draw removes drawn cards from the deck.
         */
        @Test
        @DisplayName("draw_WhenCardsAreDrawn_RemovesThemFromDeck")
        void draw_WhenCardsAreDrawn_RemovesThemFromDeck() {
            // Arrange
            TribeCardInterface first = createCard();
            TribeCardInterface second = createCard();
            TribeCardInterface third = createCard();
            TribeDeck deck = new TribeDeck(new ArrayList<>(List.of(first, second, third)));

            // Act
            ArrayList<TribeCardInterface> firstDraw = deck.draw(2);
            ArrayList<TribeCardInterface> secondDraw = deck.draw(2);

            // Assert
            assertEquals(List.of(first, second), firstDraw);
            assertEquals(List.of(third), secondDraw);
        }

        /**
         * Verifies the branch where the deck becomes empty before the requested amount is reached.
         */
        @Test
        @DisplayName("draw_WhenAmountExceedsDeckSize_ReturnsAllRemainingCards")
        void draw_WhenAmountExceedsDeckSize_ReturnsAllRemainingCards() {
            // Arrange
            TribeCardInterface first = createCard();
            TribeCardInterface second = createCard();
            TribeDeck deck = new TribeDeck(new ArrayList<>(List.of(first, second)));

            // Act
            ArrayList<TribeCardInterface> drawn = deck.draw(5);

            // Assert
            assertEquals(List.of(first, second), drawn);
            assertTrue(deck.draw(1).isEmpty());
        }

        /**
         * Verifies that drawing from an empty deck returns an empty list.
         */
        @Test
        @DisplayName("draw_WhenDeckIsEmpty_ReturnsEmptyList")
        void draw_WhenDeckIsEmpty_ReturnsEmptyList() {
            // Arrange
            TribeDeck deck = new TribeDeck(new ArrayList<>());

            // Act
            ArrayList<TribeCardInterface> drawn = deck.draw(3);

            // Assert
            assertTrue(drawn.isEmpty());
        }

        /**
         * Verifies that drawing zero cards returns an empty list and leaves the deck unchanged.
         */
        @Test
        @DisplayName("draw_WhenAmountIsZero_ReturnsEmptyListAndLeavesDeckUnchanged")
        void draw_WhenAmountIsZero_ReturnsEmptyListAndLeavesDeckUnchanged() {
            // Arrange
            TribeCardInterface first = createCard();
            TribeCardInterface second = createCard();
            TribeDeck deck = new TribeDeck(new ArrayList<>(List.of(first, second)));

            // Act
            ArrayList<TribeCardInterface> drawn = deck.draw(0);

            // Assert
            assertTrue(drawn.isEmpty());
            assertEquals(List.of(first, second), deck.draw(2));
        }

        /**
         * Verifies current behavior for negative amounts: the loop is not entered.
         */
        @Test
        @DisplayName("draw_WhenAmountIsNegative_ReturnsEmptyListAndLeavesDeckUnchanged")
        void draw_WhenAmountIsNegative_ReturnsEmptyListAndLeavesDeckUnchanged() {
            // Arrange
            TribeCardInterface first = createCard();
            TribeCardInterface second = createCard();
            TribeDeck deck = new TribeDeck(new ArrayList<>(List.of(first, second)));

            // Act
            ArrayList<TribeCardInterface> drawn = deck.draw(-3);

            // Assert
            assertTrue(drawn.isEmpty());
            assertEquals(List.of(first, second), deck.draw(2));
        }
    }

    @Nested
    @DisplayName("drawOne")
    class DrawOneTest {

        /**
         * Verifies that drawOne returns the first card.
         */
        @Test
        @DisplayName("drawOne_WhenDeckHasCards_ReturnsFirstCard")
        void drawOne_WhenDeckHasCards_ReturnsFirstCard() {
            // Arrange
            TribeCardInterface first = createCard();
            TribeCardInterface second = createCard();
            TribeDeck deck = new TribeDeck(new ArrayList<>(List.of(first, second)));

            // Act
            TribeCardInterface drawn = deck.drawOne();

            // Assert
            assertSame(first, drawn);
        }

        /**
         * Verifies that drawOne removes the returned card from the deck.
         */
        @Test
        @DisplayName("drawOne_WhenCardIsDrawn_RemovesReturnedCardFromDeck")
        void drawOne_WhenCardIsDrawn_RemovesReturnedCardFromDeck() {
            // Arrange
            TribeCardInterface first = createCard();
            TribeCardInterface second = createCard();
            TribeDeck deck = new TribeDeck(new ArrayList<>(List.of(first, second)));

            // Act
            TribeCardInterface drawnOne = deck.drawOne();
            ArrayList<TribeCardInterface> remaining = deck.draw(1);

            // Assert
            assertSame(first, drawnOne);
            assertEquals(List.of(second), remaining);
        }

        /**
         * Verifies that drawOne continues from the current top after draw.
         */
        @Test
        @DisplayName("drawOne_WhenCalledAfterDraw_ReturnsCurrentTopCard")
        void drawOne_WhenCalledAfterDraw_ReturnsCurrentTopCard() {
            // Arrange
            TribeCardInterface first = createCard();
            TribeCardInterface second = createCard();
            TribeCardInterface third = createCard();
            TribeDeck deck = new TribeDeck(new ArrayList<>(List.of(first, second, third)));

            // Act
            ArrayList<TribeCardInterface> drawn = deck.draw(2);
            TribeCardInterface drawnOne = deck.drawOne();

            // Assert
            assertEquals(List.of(first, second), drawn);
            assertSame(third, drawnOne);
        }

        /**
         * Verifies current behavior when drawOne is called on an empty deck.
         */
        @Test
        @DisplayName("drawOne_WhenDeckIsEmpty_ThrowsIndexOutOfBoundsException")
        void drawOne_WhenDeckIsEmpty_ThrowsIndexOutOfBoundsException() {
            // Arrange
            TribeDeck deck = new TribeDeck(new ArrayList<>());

            // Act & Assert
            assertThrows(IndexOutOfBoundsException.class, deck::drawOne);
        }
    }

    @Nested
    @DisplayName("readNextEra")
    class ReadNextEraTest {

        /**
         * Verifies that readNextEra returns INVALID when the deck is empty.
         */
        @Test
        @DisplayName("readNextEra_WhenDeckIsEmpty_ReturnsInvalidEra")
        void readNextEra_WhenDeckIsEmpty_ReturnsInvalidEra() {
            // Arrange
            TribeDeck deck = new TribeDeck(new ArrayList<>());

            // Act
            Era actual = deck.readNextEra();

            // Assert
            assertEquals(Era.INVALID, actual);
        }

        /**
         * Verifies that readNextEra returns the era of the current top card.
         */
        @Test
        @DisplayName("readNextEra_WhenDeckHasCards_ReturnsTopCardEra")
        void readNextEra_WhenDeckHasCards_ReturnsTopCardEra() {
            // Arrange
            TribeCardInterface first = createCard(Era.I);
            TribeCardInterface second = createCard(Era.II);
            TribeDeck deck = new TribeDeck(new ArrayList<>(List.of(first, second)));

            // Act
            Era actual = deck.readNextEra();

            // Assert
            assertEquals(Era.I, actual);
        }

        /**
         * Verifies that readNextEra does not remove the top card.
         */
        @Test
        @DisplayName("readNextEra_WhenCalled_DoesNotMutateDeck")
        void readNextEra_WhenCalled_DoesNotMutateDeck() {
            // Arrange
            TribeCardInterface first = createCard(Era.III);
            TribeCardInterface second = createCard(Era.II);
            TribeDeck deck = new TribeDeck(new ArrayList<>(List.of(first, second)));

            // Act
            Era actual = deck.readNextEra();

            // Assert
            assertEquals(Era.III, actual);
            assertSame(first, deck.drawOne());
        }

        /**
         * Verifies that readNextEra reflects the new top card after cards are drawn.
         */
        @Test
        @DisplayName("readNextEra_WhenTopCardChanges_ReturnsNewTopCardEra")
        void readNextEra_WhenTopCardChanges_ReturnsNewTopCardEra() {
            // Arrange
            TribeCardInterface first = createCard(Era.I);
            TribeCardInterface second = createCard(Era.II);
            TribeDeck deck = new TribeDeck(new ArrayList<>(List.of(first, second)));

            // Act
            deck.drawOne();
            Era actual = deck.readNextEra();

            // Assert
            assertEquals(Era.II, actual);
        }
    }

    @Nested
    @DisplayName("Input list ownership")
    class InputListOwnershipTest {

        /**
         * Verifies current implementation: the constructor keeps the original list reference.
         */
        @Test
        @DisplayName("constructor_WhenSourceListChanges_DeckReflectsSourceListChanges")
        void constructor_WhenSourceListChanges_DeckReflectsSourceListChanges() {
            // Arrange
            TribeCardInterface first = createCard();
            TribeCardInterface second = createCard();
            ArrayList<TribeCardInterface> source = new ArrayList<>(List.of(first));
            TribeDeck deck = new TribeDeck(source);

            // Act
            source.add(second);

            // Assert
            assertEquals(List.of(first, second), deck.draw(2));
        }

        /**
         * Verifies current implementation: drawing from the deck mutates the original source list.
         */
        @Test
        @DisplayName("draw_WhenDeckUsesSourceList_MutatesOriginalSourceList")
        void draw_WhenDeckUsesSourceList_MutatesOriginalSourceList() {
            // Arrange
            TribeCardInterface first = createCard();
            TribeCardInterface second = createCard();
            ArrayList<TribeCardInterface> source = new ArrayList<>(List.of(first, second));
            TribeDeck deck = new TribeDeck(source);

            // Act
            ArrayList<TribeCardInterface> drawn = deck.draw(1);

            // Assert
            assertEquals(List.of(first), drawn);
            assertEquals(List.of(second), source);
        }
    }
}