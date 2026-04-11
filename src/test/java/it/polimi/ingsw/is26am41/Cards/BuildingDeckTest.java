//package it.polimi.ingsw.is26am41.Cards;
//
//import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCard;
//import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCardInterface;
//import it.polimi.ingsw.is26am41.Cards.Decks.BuildingDeck;
//import it.polimi.ingsw.is26am41.Enums.Era;
//import org.junit.jupiter.api.Test;
//
//import java.util.ArrayList;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class BuildingDeckTest {
//
//    @Test
//    void testRevealEra() {
//        BuildingCard card1 = new BuildingCard(Era.FIRST, 96, 4, 3, null);
//        BuildingCard card2 = new BuildingCard( Era.SECOND,102, 7, 0, null);
//        BuildingCard card3 = new BuildingCard(Era.THIRD,109,  7, 4, null);
//
//        ArrayList<BuildingCardInterface> era1 = new ArrayList<>();
//        ArrayList<BuildingCardInterface> era2 = new ArrayList<>();
//        ArrayList<BuildingCardInterface> era3 = new ArrayList<>();
//
//        era1.add(card1);
//        era2.add(card2);
//        era3.add(card3);
//
//        BuildingDeck deck = new BuildingDeck(era1, era2, era3);
//
//        assertEquals(era1, deck.revealEra(Era.FIRST));
//        assertEquals(era2, deck.revealEra(Era.SECOND));
//        assertEquals(era3, deck.revealEra(Era.THIRD));
//    }
//
//    @Test
//    void testRevealEraReturnsCopy() {
//        BuildingCard card1 = new BuildingCard( Era.FIRST, 96, 4, 3, null);
//
//        ArrayList<BuildingCardInterface> era1 = new ArrayList<>();
//        ArrayList<BuildingCardInterface> era2 = new ArrayList<>();
//        ArrayList<BuildingCardInterface> era3 = new ArrayList<>();
//
//        era1.add(card1);
//
//        BuildingDeck deck = new BuildingDeck(era1, era2, era3);
//
//        ArrayList<BuildingCardInterface> revealed = deck.revealEra(Era.FIRST);
//        revealed.clear();
//
//        assertEquals(1, deck.revealEra(Era.FIRST).size());
//    }
//}