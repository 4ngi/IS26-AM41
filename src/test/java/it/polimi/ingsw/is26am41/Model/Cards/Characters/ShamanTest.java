package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ShamanTest {

    @Nested
    @DisplayName("Initialization")
    class InitializationTest {

        @Test
        @DisplayName("Constructor initializes common and shaman-specific values")
        void constructorInitializesShaman() {
            Shaman shaman = new Shaman(51, Era.I, 2, 3);

            assertEquals(51, shaman.getId());
            assertEquals(Era.I, shaman.getEra());
            assertEquals(3, shaman.getMinPlayers());
            assertEquals(2, shaman.getStars());
        }

        @Test
        @DisplayName("Shaman can have zero stars")
        void shamanCanHaveZeroStars() {
            Shaman shaman = new Shaman(52, Era.II, 0, 2);

            assertEquals(0, shaman.getStars());
            assertEquals(2, shaman.getMinPlayers());
        }
    }

    @Nested
    @DisplayName("Tribe effect")
    class TribeEffectTest {

        @Test
        @DisplayName("addToTribe increments total count, adds stars and increments shaman count")
        void addToTribeAppliesShamanEffects() {
            PlayerInterface player = mock(PlayerInterface.class);
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            Shaman shaman = new Shaman(53, Era.III, 4, 5);

            when(player.getTribe()).thenReturn(tribe);

            shaman.addToTribe(player);

            verify(player).getTribe();
            verify(tribe).incrementTotCount();
            verify(tribe).addShamanStars(4);
            verify(tribe).incrementShamanCount();
            verifyNoMoreInteractions(tribe);
        }

        @Test
        @DisplayName("addToTribe propagates zero stars as an explicit effect")
        void addToTribePropagatesZeroStars() {
            PlayerInterface player = mock(PlayerInterface.class);
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            Shaman shaman = new Shaman(54, Era.I, 0, 2);

            when(player.getTribe()).thenReturn(tribe);

            shaman.addToTribe(player);

            verify(player).getTribe();
            verify(tribe).incrementTotCount();
            verify(tribe).addShamanStars(0);
            verify(tribe).incrementShamanCount();
            verifyNoMoreInteractions(tribe);
        }
    }
}