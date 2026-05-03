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

class EventTest {

    private static class TestEvent extends Event {

        TestEvent(boolean isFinal, int ppWinner, int ppLoser, int minArtistsToWin, int id, Era era) {
            super(isFinal, ppWinner, ppLoser, minArtistsToWin, id, era);
        }

        @Override
        public GameEventInterface resolveEvent(List<PlayerInterface> players) {
            return mock(GameEventInterface.class);
        }
    }

    @Nested
    @DisplayName("Common event state")
    class CommonEventStateTest {

        @Test
        @DisplayName("Constructor initializes inherited and event-specific values")
        void constructorInitializesInheritedAndEventSpecificValues() {
            Event event = new TestEvent(true, 5, -2, 3, 40, Era.II);

            assertEquals(40, event.getId());
            assertEquals(Era.II, event.getEra());
            assertTrue(event.isFinal());
            assertEquals(5, event.getPPWinner());
            assertEquals(-2, event.getPPLoser());
            assertEquals(3, event.getMinArtistsToWin());
        }

        @Test
        @DisplayName("Non-final events preserve their values")
        void nonFinalEventsPreserveTheirValues() {
            Event event = new TestEvent(false, 2, -1, 0, 41, Era.I);

            assertEquals(41, event.getId());
            assertEquals(Era.I, event.getEra());
            assertFalse(event.isFinal());
            assertEquals(2, event.getPPWinner());
            assertEquals(-1, event.getPPLoser());
            assertEquals(0, event.getMinArtistsToWin());
        }
    }

    @Nested
    @DisplayName("Row interaction")
    class RowInteractionTest {

        @Test
        @DisplayName("addToRow delegates to CardRowInterface.addEventCard")
        void addToRowDelegatesToEventRow() {
            Event event = new TestEvent(false, 4, -1, 2, 42, Era.III);
            CardRowInterface row = mock(CardRowInterface.class);

            event.addToRow(row);

            verify(row).addEventCard(event);
            verifyNoMoreInteractions(row);
        }
    }
}