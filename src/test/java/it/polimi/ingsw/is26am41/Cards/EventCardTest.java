package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRow;
import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Cards.EventStrategies.EventStrategy;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EventCardTest {

    @Test
    void testIsFinal() {
        EventCard card = new EventCard(true, 10, 5, 2);

        assertTrue(card.isFinal());
    }

    @Test
    void testGetPPWinner() {
        EventCard card = new EventCard(true, 10, 5, 2);

        assertEquals(10, card.getPPWinner());
    }

    @Test
    void testGetPPLoser() {
        EventCard card = new EventCard(true, 10, 5, 2);

        assertEquals(5, card.getPPLoser());
    }

    @Test
    void testGetMinArtistsToWin() {
        EventCard card = new EventCard(true, 10, 5, 2);

        assertEquals(2, card.getMinArtistsToWin());
    }

    @Test
    void testAddToRow() {
        EventCard card = new EventCard(false, 8, 3, 1);

        class FakeCardRow implements CardRowInterface {
            boolean called = false;
            EventCardInterface addedCard = null;

            @Override
            public void addEventCard(EventCardInterface eventCardInterface) {
                called = true;
                addedCard = eventCardInterface;
            }

            @Override public ArrayList<EventCardInterface> getEventRow() { return new ArrayList<>(); }
            @Override public boolean isUpperRow() { return false; }
            @Override public void addCharacterCard(CharacterCardInterface characterCardInterface) {}
            @Override public void removeCharacterCard(CharacterCardInterface characterCardInterface) {}
            @Override public void removeBuildingCard(BuildingCardInterface buildingCardInterface) {}
            @Override public void shiftRows(CardRowInterface lowerRow) {}
            @Override public void clearLowerRowPickables() {}
            @Override public void refill(ArrayList<TribeCardInterface> drawnCards) {}
            @Override public void shiftBuildings(CardRowInterface lowerRow) {}
            @Override public void refillBuildings(ArrayList<BuildingCardInterface> buildingsEra) {}

            @Override
            public int getCharacterCount() {
                return 0;
            }

            @Override
            public int getEventCount() {
                return 0;
            }

            @Override
            public int getPickableCount() {
                return 0;
            }

            @Override public boolean isEmpty() { return false; }
            @Override public void clearLowerRowBuildings() {}

            @Override public void addCharacters(ArrayList<CharacterCardInterface> characterRow) {}
            @Override public void addEvents(ArrayList<EventCardInterface> eventRow) {}
            @Override public void addBuildings(ArrayList<BuildingCardInterface> buildingRow) {}
        }

        FakeCardRow row = new FakeCardRow();

        card.addToRow(row);

        assertTrue(row.called);
        assertEquals(card, row.addedCard);
    }

    @Test
    void testResolveEvent() throws Exception {
        EventCard card = new EventCard(false, 8, 3, 1);

        class FakeStrategy implements EventStrategy {
            boolean called = false;
            EventCardInterface receivedCard = null;
            List<PlayerInterface> receivedPlayers = null;

            @Override
            public void resolve(EventCardInterface eventCardInterface, List<PlayerInterface> playerInterfaces) {
                called = true;
                receivedCard = eventCardInterface;
                receivedPlayers = playerInterfaces;
            }

            @Override
            public boolean isLast() {
                return false;
            }
        }

        FakeStrategy fakeStrategy = new FakeStrategy();

        Field field = EventCard.class.getDeclaredField("eventStrategy");
        field.setAccessible(true);
        field.set(card, fakeStrategy);

        List<PlayerInterface> players = new ArrayList<>();

        card.resolveEvent(card, players);

        assertTrue(fakeStrategy.called);
        assertEquals(card, fakeStrategy.receivedCard);
        assertEquals(players, fakeStrategy.receivedPlayers);
    }
}