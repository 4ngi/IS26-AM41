//package it.polimi.ingsw.is26am41.Cards;
//
//import it.polimi.ingsw.is26am41.Board.CardRowInterface;
//import it.polimi.ingsw.is26am41.Cards.EventStrategies.EventStrategy;
//import it.polimi.ingsw.is26am41.Cards.Events.EventCard;
//import it.polimi.ingsw.is26am41.Enums.Era;
//import it.polimi.ingsw.is26am41.Player.PlayerInterface;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//class EventCardTest {
//
//    private EventStrategy eventStrategy;
//    private CardRowInterface cardRow;
//    private EventCard eventCard;
//
//    @BeforeEach
//    void setUp() {
//        eventStrategy = mock(EventStrategy.class);
//        cardRow = mock(CardRowInterface.class);
//
//        eventCard = new EventCard(
//                false,
//                eventStrategy,
//                5,
//                3,
//                2,
//                84,
//                Era.FIRST,
//                2
//        );
//    }
//
//    @Test
//    void constructorShouldSetAllFieldsCorrectly() {
//        assertFalse(eventCard.isFinal());
//        assertEquals(5, eventCard.getPPWinner());
//        assertEquals(3, eventCard.getPPLoser());
//        assertEquals(2, eventCard.getMinArtistsToWin());
//        assertEquals(84, eventCard.getId());
//        assertEquals(Era.FIRST, eventCard.getEra());
//        assertEquals(2, eventCard.getMinPlayers());
//    }
//
//    @Test
//    void isFinalShouldReturnTrueForFinalCard() {
//        EventCard finalCard = new EventCard(
//                true,
//                eventStrategy,
//                15,
//                7,
//                -1,
//                95,
//                Era.THIRD,
//                5
//        );
//
//        assertTrue(finalCard.isFinal());
//        assertEquals(15, finalCard.getPPWinner());
//        assertEquals(7, finalCard.getPPLoser());
//        assertEquals(-1, finalCard.getMinArtistsToWin());
//        assertEquals(95, finalCard.getId());
//        assertEquals(Era.THIRD, finalCard.getEra());
//        assertEquals(5, finalCard.getMinPlayers());
//    }
//
//    @Test
//    void resolveEventShouldDelegateToStrategy() {
//        List<PlayerInterface> players = List.of(
//                mock(PlayerInterface.class),
//                mock(PlayerInterface.class)
//        );
//
//        eventCard.resolveEvent(players);
//
//        verify(eventStrategy).resolve(eventCard, players);
//    }
//
//    /*@Test
//    void resolveEventShouldDelegatePassedEventInterfaceToStrategy() {
//        EventCardInterface anotherEvent = mock(EventCardInterface.class);
//        List<PlayerInterface> players = List.of(mock(PlayerInterface.class));
//
//        eventCard.resolveEvent(anotherEvent, players);
//
//        verify(eventStrategy).resolve(anotherEvent, players);
//    }*/
//
//    @Test
//    void addToRowShouldAddThisCardToEventRow() {
//        eventCard.addToRow(cardRow);
//
//        verify(cardRow).addEventCard(eventCard);
//        verifyNoMoreInteractions(cardRow);
//    }
//}