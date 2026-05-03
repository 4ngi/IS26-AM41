package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GathererTest {

    @Nested
    @DisplayName("Initialization")
    class InitializationTest {

        @Test
        @DisplayName("Constructor initializes common character values")
        void constructorInitializesGatherer() {
            Gatherer gatherer = new Gatherer(21, Era.I, 2);

            assertEquals(21, gatherer.getId());
            assertEquals(Era.I, gatherer.getEra());
            assertEquals(2, gatherer.getMinPlayers());
        }
    }

    @Nested
    @DisplayName("Tribe effect")
    class TribeEffectTest {

        @Test
        @DisplayName("addToTribe increments total character count and gatherer count")
        void addToTribeIncrementsTotalCountAndGathererCount() {
            PlayerInterface player = mock(PlayerInterface.class);
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            Gatherer gatherer = new Gatherer(22, Era.II, 3);

            when(player.getTribe()).thenReturn(tribe);

            gatherer.addToTribe(player);

            verify(player).getTribe();
            verify(tribe).incrementTotCount();
            verify(tribe).incrementGathererCount();
            verifyNoMoreInteractions(tribe);
        }
    }
}