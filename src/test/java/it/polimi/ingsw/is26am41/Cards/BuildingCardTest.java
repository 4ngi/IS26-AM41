//package it.polimi.ingsw.is26am41.Cards;
//
//import it.polimi.ingsw.is26am41.Board.CardRowInterface;
//import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCard;
//import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCardInterface;
//import it.polimi.ingsw.is26am41.Cards.Characters.CharacterCardInterface;
//import it.polimi.ingsw.is26am41.Cards.Events.EventCardInterface;
//import it.polimi.ingsw.is26am41.Enums.Era;
//import it.polimi.ingsw.is26am41.Player.Player;
//import it.polimi.ingsw.is26am41.Enums.Totem;
//import org.junit.jupiter.api.Test;
//
//import java.util.ArrayList;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class BuildingCardTest {
//
//    @Test
//    void testGetFoodCost() {
//        BuildingCard card = new BuildingCard(Era.FIRST, 90,5, 10, null);
//
//        assertEquals(5, card.getFoodCost());
//    }
//
//    @Test
//    void testGetPP() {
//        BuildingCard card = new BuildingCard(Era.FIRST, 90,5, 10, null);
//
//        assertEquals(10, card.getPP());
//    }
//
//    @Test
//    void testAddToTribeWithoutDiscount() {
//        BuildingCard card = new BuildingCard(Era.FIRST, 90,5, 10, null);
//        Player player = new Player("Mario", Totem.BLUE);
//
//        player.addFood(10);
//        card.addToTribe(player);
//
//        assertEquals(5, player.getFood());
//        assertTrue(player.getTribe().getBuildings().contains(card));
//    }
//
//    @Test
//    void testAddToTribeWithDiscount() {
//        BuildingCard card = new BuildingCard(Era.FIRST, 90,5, 10, null);
//        Player player = new Player("Mario", Totem.BLUE);
//
//        player.addFood(10);
//        player.getTribe().addBuildersDiscount(2);
//
//        card.addToTribe(player);
//
//        assertEquals(7, player.getFood());
//        assertTrue(player.getTribe().getBuildings().contains(card));
//    }
//
//    @Test
//    void testAddToTribeDiscountGreaterThanCost() {
//        BuildingCard card = new BuildingCard(Era.FIRST, 90,3, 10, null);
//        Player player = new Player("Mario", Totem.BLUE);
//
//        player.addFood(10);
//        player.getTribe().addBuildersDiscount(10);
//
//        card.addToTribe(player);
//
//        assertEquals(10, player.getFood());
//        assertTrue(player.getTribe().getBuildings().contains(card));
//    }
//
//    @Test
//    void testRemoveFromRow() {
//        BuildingCard card = new BuildingCard(Era.FIRST, 90, 4, 8, null);
//
//        class FakeCardRow implements CardRowInterface {
//            boolean called = false;
//            BuildingCardInterface removedCard = null;
//
//            @Override
//            public void removeBuildingCard(BuildingCardInterface buildingCardInterface) {
//                called = true;
//                removedCard = buildingCardInterface;
//            }
//
//            @Override
//            public java.util.ArrayList<EventCardInterface> getEventRow() {
//                return new java.util.ArrayList<>();
//            }
//
//            @Override
//            public ArrayList<EventCardInterface> getSustenanceRow() {
//                return null;
//            }
//
//            @Override
//            public boolean isUpperRow() {
//                return false;
//            }
//
//            @Override
//            public void addCharacterCard(CharacterCardInterface characterCardInterface) {}
//
//            @Override
//            public void addEventCard(EventCardInterface eventCardInterface) {}
//
//            @Override
//            public void addSustenanceCard(EventCardInterface e) {
//
//            }
//
//            @Override
//            public void removeCharacterCard(CharacterCardInterface characterCardInterface) {}
//
//            @Override
//            public void clearLowerRowTribeCards() {}
//
//            @Override
//            public void refill(java.util.ArrayList<TribeCardInterface> drawnCards) {}
//
//            @Override
//            public void shiftBuildings(it.polimi.ingsw.is26am41.Board.CardRowInterface lowerRow) {}
//
//            @Override
//            public void refillBuildings(java.util.ArrayList<BuildingCardInterface> buildingsEra) {}
//
//            @Override
//            public int getCharacterCount() {
//                return 0;
//            }
//
//            @Override
//            public boolean isEmpty() {
//                return false;
//            }
//
//            @Override
//            public void clearLowerRowBuildings() {}
//
//            @Override
//            public void addCharacters(ArrayList<CharacterCardInterface> characterRow) {
//
//            }
//
//            @Override
//            public void addEvents(ArrayList<EventCardInterface> eventRow) {
//
//            }
//
//            @Override
//            public void addBuildings(ArrayList<BuildingCardInterface> buildingRow) {
//
//            }
//
//            @Override
//            public void shiftRow(CardRowInterface lowerRow) {
//
//            }
//        }
//
//        FakeCardRow row = new FakeCardRow();
//
//        card.removeFromRow(row);
//
//        assertTrue(row.called);
//        assertEquals(card, row.removedCard);
//    }
//}