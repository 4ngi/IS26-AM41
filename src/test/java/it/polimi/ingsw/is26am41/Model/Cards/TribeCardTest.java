package it.polimi.ingsw.is26am41.Model.Cards;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TribeCardTest {

    private static class TestTribeCard extends TribeCard {

        TestTribeCard(int id, Era era) {
            super(id, era);
        }

        @Override
        public void addToRow(CardRowInterface cardRowInterface) {
            // Not relevant here: this test verifies only the common TribeCard state.
        }
    }

    @Nested
    @DisplayName("Common tribe card state")
    class CommonTribeCardStateTest {

        @Test
        @DisplayName("Constructor preserves id and era")
        void constructorPreservesIdAndEra() {
            TribeCard card = new TestTribeCard(10, Era.I);

            assertEquals(10, card.getId());
            assertEquals(Era.I, card.getEra());
        }

        @Test
        @DisplayName("Different cards preserve their own id and era independently")
        void differentCardsPreserveTheirOwnIdAndEra() {
            TribeCard first = new TestTribeCard(1, Era.I);
            TribeCard second = new TestTribeCard(2, Era.II);
            TribeCard third = new TestTribeCard(3, Era.III);

            assertEquals(1, first.getId());
            assertEquals(Era.I, first.getEra());

            assertEquals(2, second.getId());
            assertEquals(Era.II, second.getEra());

            assertEquals(3, third.getId());
            assertEquals(Era.III, third.getEra());
        }
    }
}