package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Cards.EventStrategies.EventStrategy;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EventCardTest {

    private EventStrategy eventStrategy;
    private EventCard eventCard;
    private CardRowInterface cardRow;

    @BeforeEach
    void setUp() {
        eventStrategy = mock(EventStrategy.class);
        cardRow = mock(CardRowInterface.class);

        eventCard = new EventCard(
                false,
                eventStrategy,
                5,
                3,
                2,
                84,
                Era.FIRST,
                2
        );
    }

    @Test
    void constructorShouldSetFieldsCorrectly() {
        assertFalse(eventCard.isFinal());
        assertEquals(5, eventCard.getPPWinner());
        assertEquals(3, eventCard.getPPLoser());
        assertEquals(2, eventCard.getMinArtistsToWin());
        assertEquals(Era.FIRST, eventCard.getEra());
        assertEquals(2, eventCard.getMinPlayers());
    }

    @Test
    void isFinalShouldReturnTrueForFinalEvent() {
        EventCard finalEventCard = new EventCard(
                true,
                eventStrategy,
                15,
                7,
                -1,
                95,
                Era.THIRD,
                2
        );

        assertTrue(finalEventCard.isFinal());
    }

    @Test
    void isFinalShouldReturnFalseForNonFinalEvent() {
        assertFalse(eventCard.isFinal());
    }

    @Test
    void addToRowShouldAddThisEventCardToCardRow() {
        eventCard.addToRow(cardRow);

        verify(cardRow, times(1)).addEventCard(eventCard);
    }

    @Test
    void addToRowShouldNotCallOtherMethodsOnCardRow() {
        eventCard.addToRow(cardRow);

        verify(cardRow).addEventCard(eventCard);
        verifyNoMoreInteractions(cardRow);
    }

    @Test
    void resolveEventShouldDelegateToStrategy() {
        List<PlayerInterface> players = List.of(
                mock(PlayerInterface.class),
                mock(PlayerInterface.class)
        );

        eventCard.resolveEvent(eventCard, players);

        verify(eventStrategy, times(1)).resolve(eventCard, players);
    }

    @Test
    void resolveEventShouldDelegateToStrategyWithPassedEventCardInterface() {
        EventCardInterface anotherEventCard = mock(EventCardInterface.class);
        List<PlayerInterface> players = List.of(mock(PlayerInterface.class));

        eventCard.resolveEvent(anotherEventCard, players);

        verify(eventStrategy).resolve(anotherEventCard, players);
    }
}