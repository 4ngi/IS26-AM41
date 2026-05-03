package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HunterTest {

    @Nested
    @DisplayName("Initialization")
    class InitializationTest {

        @Test
        @DisplayName("Constructor initializes hunter with ham")
        void constructorInitializesHunterWithHam() {
            Hunter hunter = new Hunter(31, Era.I, true, 2);

            assertEquals(31, hunter.getId());
            assertEquals(Era.I, hunter.getEra());
            assertEquals(2, hunter.getMinPlayers());
            assertTrue(hunter.hasHam());
        }

        @Test
        @DisplayName("Constructor initializes hunter without ham")
        void constructorInitializesHunterWithoutHam() {
            Hunter hunter = new Hunter(32, Era.II, false, 4);

            assertEquals(32, hunter.getId());
            assertEquals(Era.II, hunter.getEra());
            assertEquals(4, hunter.getMinPlayers());
            assertFalse(hunter.hasHam());
        }
    }

    @Nested
    @DisplayName("Tribe effect")
    class TribeEffectTest {

        @Test
        @DisplayName("addToTribe increments total count and hunter count")
        void addToTribeAlwaysIncrementsTotalCountAndHunterCount() {
            PlayerInterface player = mock(PlayerInterface.class);
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            Hunter hunter = new Hunter(33, Era.I, false, 2);

            when(player.getTribe()).thenReturn(tribe);

            hunter.addToTribe(player);

            verify(player).getTribe();
            verify(tribe).incrementTotCount();
            verify(tribe).incrementHunterCount();
            verify(tribe, never()).getHunterCount();
            verify(player, never()).addFood(anyInt());
            verifyNoMoreInteractions(tribe);
        }

        @Test
        @DisplayName("addToTribe adds food equal to updated hunter count when hunter has ham")
        void addToTribeAddsFoodWhenHunterHasHam() {
            PlayerInterface player = mock(PlayerInterface.class);
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            Hunter hunter = new Hunter(34, Era.II, true, 3);

            when(player.getTribe()).thenReturn(tribe);
            when(tribe.getHunterCount()).thenReturn(4);

            hunter.addToTribe(player);

            InOrder tribeOrder = inOrder(tribe);
            tribeOrder.verify(tribe).incrementTotCount();
            tribeOrder.verify(tribe).incrementHunterCount();
            tribeOrder.verify(tribe).getHunterCount();

            verify(player).getTribe();
            verify(player).addFood(4);
            verifyNoMoreInteractions(tribe);
        }

        @Test
        @DisplayName("addToTribe adds zero food if updated hunter count is zero")
        void addToTribeAddsZeroFoodWhenHunterCountIsZero() {
            PlayerInterface player = mock(PlayerInterface.class);
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            Hunter hunter = new Hunter(35, Era.III, true, 5);

            when(player.getTribe()).thenReturn(tribe);
            when(tribe.getHunterCount()).thenReturn(0);

            hunter.addToTribe(player);

            verify(player).getTribe();
            verify(tribe).incrementTotCount();
            verify(tribe).incrementHunterCount();
            verify(tribe).getHunterCount();
            verify(player).addFood(0);
            verifyNoMoreInteractions(tribe);
        }
    }
}