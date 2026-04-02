package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRow;
import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.Totem;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class CharacterCardTest {

    @Test
    void testAddHunterWithoutHamToTribe() {
        CharacterCard card = new CharacterCard(
                CharacterType.HUNTER,
                null,
                0,
                0,
                0,
                false
        );

        Player player = new Player("Mario", Totem.BLUE);

        card.addToTribe(player);

        assertEquals(1, player.getTribe().getTotCount());
        assertEquals(1, player.getTribe().getHunterCount());
        assertEquals(0, player.getFood());
    }

    @Test
    void testAddHunterWithHamToTribe() {
        CharacterCard card = new CharacterCard(
                CharacterType.HUNTER,
                null,
                0,
                0,
                0,
                true
        );

        Player player = new Player("Mario", Totem.BLUE);

        card.addToTribe(player);

        assertEquals(1, player.getTribe().getTotCount());
        assertEquals(1, player.getTribe().getHunterCount());
        assertEquals(1, player.getFood());
    }

    @Test
    void testAddShamanToTribe() {
        CharacterCard card = new CharacterCard(
                CharacterType.SHAMAN,
                null,
                3,
                0,
                0,
                false
        );

        Player player = new Player("Mario", Totem.BLUE);

        card.addToTribe(player);

        assertEquals(1, player.getTribe().getTotCount());
        assertEquals(3, player.getTribe().getShamanStars());
    }

    @Test
    void testAddArtistToTribe() {
        CharacterCard card = new CharacterCard(
                CharacterType.ARTIST,
                null,
                0,
                0,
                0,
                false
        );

        Player player = new Player("Mario", Totem.BLUE);

        card.addToTribe(player);

        assertEquals(1, player.getTribe().getTotCount());
        assertEquals(1, player.getTribe().getArtistCount());
    }

    @Test
    void testAddBuilderToTribe() {
        CharacterCard card = new CharacterCard(
                CharacterType.BUILDER,
                null,
                0,
                2,
                5,
                false
        );

        Player player = new Player("Mario", Totem.BLUE);

        card.addToTribe(player);

        assertEquals(1, player.getTribe().getTotCount());
        assertEquals(2, player.getTribe().getBuildersDiscount());
        assertEquals(5, player.getTribe().getBuildersPP());
    }

    @Test
    void testAddInventorToTribe() {
        CharacterCard card = new CharacterCard(
                CharacterType.INVENTOR,
                InventorIconType.values()[0],
                0,
                0,
                0,
                false
        );

        Player player = new Player("Mario", Totem.BLUE);

        card.addToTribe(player);

        assertEquals(1, player.getTribe().getTotCount());
        assertEquals(1, player.getTribe().getInventorCount());
        assertEquals(1, player.getTribe().getDistinctInventorIconCount());
    }

    @Test
    void testAddGathererToTribe() {
        CharacterCard card = new CharacterCard(
                CharacterType.GATHERER,
                null,
                0,
                0,
                0,
                false
        );

        Player player = new Player("Mario", Totem.BLUE);

        card.addToTribe(player);

        assertEquals(1, player.getTribe().getTotCount());
        assertEquals(1, player.getTribe().getGathererCount());
        assertEquals(3, player.getTribe().getGatherersDiscount());
    }

    @Test
    void testAddToRow() {
        CharacterCard card = new CharacterCard(
                CharacterType.ARTIST,
                null,
                0,
                0,
                0,
                false
        );

        class FakeCardRow implements CardRowInterface {
            boolean called = false;
            CharacterCardInterface addedCard = null;

            @Override
            public void addCharacterCard(CharacterCardInterface characterCardInterface) {
                called = true;
                addedCard = characterCardInterface;
            }

            @Override public ArrayList<EventCardInterface> getEventRow() { return new ArrayList<>(); }
            @Override public boolean isUpperRow() { return false; }
            @Override public void addEventCard(EventCardInterface eventCardInterface) {}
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

            @Override
            public void addCharacters(ArrayList<CharacterCardInterface> characterRow) {

            }

            @Override
            public void addEvents(ArrayList<EventCardInterface> eventRow) {

            }

            @Override
            public void addBuildings(ArrayList<BuildingCardInterface> buildingRow) {

            }
        }

        FakeCardRow row = new FakeCardRow();

        card.addToRow(row);

        assertTrue(row.called);
        assertEquals(card, row.addedCard);
    }

    @Test
    void testRemoveFromRow() {
        CharacterCard card = new CharacterCard(
                CharacterType.ARTIST,
                null,
                0,
                0,
                0,
                false
        );

        class FakeCardRow implements CardRowInterface {
            boolean called = false;
            CharacterCardInterface removedCard = null;

            @Override
            public void removeCharacterCard(CharacterCardInterface characterCardInterface) {
                called = true;
                removedCard = characterCardInterface;
            }

            @Override public ArrayList<EventCardInterface> getEventRow() { return new ArrayList<>(); }
            @Override public boolean isUpperRow() { return false; }
            @Override public void addCharacterCard(CharacterCardInterface characterCardInterface) {}
            @Override public void addEventCard(EventCardInterface eventCardInterface) {}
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

            @Override
            public void addCharacters(ArrayList<CharacterCardInterface> characterRow) {

            }

            @Override
            public void addEvents(ArrayList<EventCardInterface> eventRow) {

            }

            @Override
            public void addBuildings(ArrayList<BuildingCardInterface> buildingRow) {

            }
        }

        FakeCardRow row = new FakeCardRow();

        card.removeFromRow(row);

        assertTrue(row.called);
        assertEquals(card, row.removedCard);
    }
}