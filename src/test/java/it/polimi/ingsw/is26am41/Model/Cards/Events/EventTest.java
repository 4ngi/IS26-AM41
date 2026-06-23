package it.polimi.ingsw.is26am41.Model.Cards.Events;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the abstract {@link Event} base class.
 *
 * <p>Covers constructor initialization, inherited event state, final/non-final
 * flags, getter methods, and row interaction through {@link Event#addToRow(CardRowInterface)}.</p>
 */
class EventTest {

    private static final int FINAL_EVENT_ID = 40;
    private static final int NON_FINAL_EVENT_ID = 41;
    private static final int ROW_EVENT_ID = 42;

    private static final int FINAL_WINNER_PP = 5;
    private static final int FINAL_LOSER_PP = -2;
    private static final int FINAL_MIN_ARTISTS_TO_WIN = 3;

    private static final int NON_FINAL_WINNER_PP = 2;
    private static final int NON_FINAL_LOSER_PP = -1;
    private static final int NON_FINAL_MIN_ARTISTS_TO_WIN = 0;

    private static final int ROW_WINNER_PP = 4;
    private static final int ROW_LOSER_PP = -1;
    private static final int ROW_MIN_ARTISTS_TO_WIN = 2;

    /**
     * Concrete test implementation used to instantiate the abstract {@link Event} class.
     */
    private static class TestEvent extends Event {

        /**
         * Creates a concrete event test double.
         *
         * @param isFinal whether the event is final
         * @param ppWinner prestige points awarded to winners
         * @param ppLoser prestige points assigned to losers
         * @param minArtistsToWin minimum artists required to win the event
         * @param id event identifier
         * @param era event era
         */
        TestEvent(boolean isFinal, int ppWinner, int ppLoser, int minArtistsToWin, int id, Era era) {
            super(isFinal, ppWinner, ppLoser, minArtistsToWin, id, era);
        }

        /**
         * Returns a mocked event result because base-class tests only need a concrete subclass.
         *
         * @param players players involved in the event resolution
         * @return mocked game event
         */
        @Override
        public GameEventInterface resolveEvent(List<PlayerInterface> players) {
            return mock(GameEventInterface.class);
        }
    }

    @Nested
    @DisplayName("Common event state")
    class CommonEventStateTest {

        /**
         * Verifies that the constructor initializes all inherited and event-specific values.
         */
        @Test
        @DisplayName("constructor_WhenFinalEventIsCreated_InitializesAllValues")
        void constructor_WhenFinalEventIsCreated_InitializesAllValues() {
            // Arrange & Act
            Event event = new TestEvent(
                    true,
                    FINAL_WINNER_PP,
                    FINAL_LOSER_PP,
                    FINAL_MIN_ARTISTS_TO_WIN,
                    FINAL_EVENT_ID,
                    Era.II
            );

            // Assert
            assertEquals(FINAL_EVENT_ID, event.getId());
            assertEquals(Era.II, event.getEra());
            assertTrue(event.isFinal());
            assertEquals(FINAL_WINNER_PP, event.getPPWinner());
            assertEquals(FINAL_LOSER_PP, event.getPPLoser());
            assertEquals(FINAL_MIN_ARTISTS_TO_WIN, event.getMinArtistsToWin());
        }

        /**
         * Verifies that non-final events preserve all constructor values.
         */
        @Test
        @DisplayName("constructor_WhenNonFinalEventIsCreated_PreservesAllValues")
        void constructor_WhenNonFinalEventIsCreated_PreservesAllValues() {
            // Arrange & Act
            Event event = new TestEvent(
                    false,
                    NON_FINAL_WINNER_PP,
                    NON_FINAL_LOSER_PP,
                    NON_FINAL_MIN_ARTISTS_TO_WIN,
                    NON_FINAL_EVENT_ID,
                    Era.I
            );

            // Assert
            assertEquals(NON_FINAL_EVENT_ID, event.getId());
            assertEquals(Era.I, event.getEra());
            assertFalse(event.isFinal());
            assertEquals(NON_FINAL_WINNER_PP, event.getPPWinner());
            assertEquals(NON_FINAL_LOSER_PP, event.getPPLoser());
            assertEquals(NON_FINAL_MIN_ARTISTS_TO_WIN, event.getMinArtistsToWin());
        }
    }

    @Nested
    @DisplayName("Row interaction")
    class RowInteractionTest {

        /**
         * Verifies that {@link Event#addToRow(CardRowInterface)} delegates to
         * {@link CardRowInterface#addEventCard(EventInterface)}.
         */
        @Test
        @DisplayName("addToRow_WhenCalled_DelegatesToCardRow")
        void addToRow_WhenCalled_DelegatesToCardRow() {
            // Arrange
            Event event = new TestEvent(
                    false,
                    ROW_WINNER_PP,
                    ROW_LOSER_PP,
                    ROW_MIN_ARTISTS_TO_WIN,
                    ROW_EVENT_ID,
                    Era.III
            );
            CardRowInterface row = mock(CardRowInterface.class);

            // Act
            event.addToRow(row);

            // Assert
            verify(row).addEventCard(event);
            verifyNoMoreInteractions(row);
        }
    }
}