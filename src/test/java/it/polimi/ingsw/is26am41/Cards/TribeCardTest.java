//package it.polimi.ingsw.is26am41.Cards;
//
//import it.polimi.ingsw.is26am41.Board.CardRowInterface;
//import it.polimi.ingsw.is26am41.Enums.Era;
//import org.junit.jupiter.api.Test;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class TribeCardTest {
//
//    private static class FakeTribeCard extends TribeCard {
//        public FakeTribeCard(int id, Era era, int minPlayers) {
//            super(id, era, minPlayers);
//        }
//
//        @Override
//        public void addToRow(CardRowInterface cardRowInterface) {
//            // not needed for TribeCard tests
//        }
//    }
//
//    @Test
//    void constructorShouldSetAllFieldsCorrectly() {
//        FakeTribeCard card = new FakeTribeCard(10, Era.II, 3);
//
//        assertEquals(10, card.getId());
//        assertEquals(Era.II, card.getEra());
//        assertEquals(3, card.getMinPlayers());
//    }
//
//    @Test
//    void differentCardsShouldStoreDifferentValuesCorrectly() {
//        FakeTribeCard firstCard = new FakeTribeCard(1, Era.I, 2);
//        FakeTribeCard secondCard = new FakeTribeCard(99, Era.III, 5);
//
//        assertEquals(1, firstCard.getId());
//        assertEquals(Era.I, firstCard.getEra());
//        assertEquals(2, firstCard.getMinPlayers());
//
//        assertEquals(99, secondCard.getId());
//        assertEquals(Era.III, secondCard.getEra());
//        assertEquals(5, secondCard.getMinPlayers());
//    }
//}