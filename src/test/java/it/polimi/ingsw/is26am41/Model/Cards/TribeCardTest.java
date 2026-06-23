package it.polimi.ingsw.is26am41.Model.Cards;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the abstract {@link TribeCard} class.
 *
 * <p>Because {@link TribeCard} is abstract, a minimal {@link TestTribeCard}
 * inner subclass is used to instantiate it. The subclass leaves
 * {@code addToRow} as a no-op since this test suite focuses exclusively
 * on the common state managed by the {@link TribeCard} constructor:
 * {@code id} and {@code era}.</p>
 *
 * <p>Follows the AAA (Arrange, Act, Assert) pattern. No mocking is required
 * since {@link TribeCard} holds only immutable value fields.</p>
 */
class TribeCardTest {

    // ================================================================== test subclass

    /**
     * Minimal concrete subclass used to instantiate the abstract {@link TribeCard}.
     * {@code addToRow} is left as a deliberate no-op because placement logic
     * belongs to concrete card types and is not under test here.
     */
    private static class TestTribeCard extends TribeCard {

        /**
         * Constructs a test tribe card with the given identifier and era.
         *
         * @param id  the card identifier
         * @param era the era the card belongs to
         */
        TestTribeCard(int id, Era era) {
            super(id, era);
        }

        @Override
        public void addToRow(CardRowInterface cardRowInterface) {
            // No-op: placement behavior belongs to concrete card types, not under test.
        }
    }

    // ================================================================== tests

    /**
     * Groups tests that verify the common state stored by the {@link TribeCard}
     * constructor regardless of the concrete subtype.
     */
    @Nested
    @DisplayName("Common tribe card state")
    class CommonTribeCardStateTest {

        /**
         * Verifies that the constructor correctly stores the provided id and era,
         * and that both getters return the expected values.
         */
        @Test
        @DisplayName("constructor_WhenCreated_PreservesIdAndEra")
        void constructor_WhenCreated_PreservesIdAndEra() {
            // Arrange & Act
            TribeCard card = new TestTribeCard(10, Era.I);

            // Assert
            assertEquals(10, card.getId());
            assertEquals(Era.I, card.getEra());
        }

        /**
         * Verifies that multiple card instances each store their own id and era
         * independently, confirming there is no shared state between instances.
         */
        @Test
        @DisplayName("constructor_WhenMultipleCardsCreated_EachPreservesOwnIdAndEra")
        void constructor_WhenMultipleCardsCreated_EachPreservesOwnIdAndEra() {
            // Arrange & Act
            TribeCard first  = new TestTribeCard(1, Era.I);
            TribeCard second = new TestTribeCard(2, Era.II);
            TribeCard third  = new TestTribeCard(3, Era.III);

            // Assert
            assertEquals(1,       first.getId());
            assertEquals(Era.I,   first.getEra());

            assertEquals(2,       second.getId());
            assertEquals(Era.II,  second.getEra());

            assertEquals(3,       third.getId());
            assertEquals(Era.III, third.getEra());
        }

        /**
         * Verifies that two cards with the same id and era are independent objects
         * (not the same instance), confirming no singleton or caching behavior.
         */
        @Test
        @DisplayName("constructor_WhenSameIdAndEra_CreatesDistinctInstances")
        void constructor_WhenSameIdAndEra_CreatesDistinctInstances() {
            // Arrange & Act
            TribeCard a = new TestTribeCard(5, Era.II);
            TribeCard b = new TestTribeCard(5, Era.II);

            // Assert
            assertNotSame(a, b);
            assertEquals(a.getId(),  b.getId());
            assertEquals(a.getEra(), b.getEra());
        }

        /**
         * Verifies that all three {@link Era} values can be stored without error,
         * covering each enum constant independently.
         */
        @Test
        @DisplayName("constructor_WhenEachEraUsed_StoresCorrectly")
        void constructor_WhenEachEraUsed_StoresCorrectly() {
            // Arrange & Act & Assert
            assertEquals(Era.I,   new TestTribeCard(0, Era.I).getEra());
            assertEquals(Era.II,  new TestTribeCard(0, Era.II).getEra());
            assertEquals(Era.III, new TestTribeCard(0, Era.III).getEra());
        }
    }
}
