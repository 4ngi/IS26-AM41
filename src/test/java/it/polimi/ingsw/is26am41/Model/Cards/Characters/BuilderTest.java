package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BuilderTest {

    @Nested
    @DisplayName("Initialization")
    class InitializationTest {

        @Test
        @DisplayName("Constructor initializes common and builder-specific values")
        void constructorInitializesBuilder() {
            Builder builder = new Builder(10, Era.II, 2, 5, 3);

            assertEquals(10, builder.getId());
            assertEquals(Era.II, builder.getEra());
            assertEquals(3, builder.getMinPlayers());
            assertEquals(2, builder.getDiscount());
            assertEquals(5, builder.getEndGamePP());
        }

        @Test
        @DisplayName("Builder can have zero discount and zero end-game points")
        void builderCanHaveZeroValues() {
            Builder builder = new Builder(11, Era.I, 0, 0, 2);

            assertEquals(0, builder.getDiscount());
            assertEquals(0, builder.getEndGamePP());
            assertEquals(2, builder.getMinPlayers());
        }
    }

    @Nested
    @DisplayName("Tribe effect")
    class TribeEffectTest {

        @Test
        @DisplayName("addToTribe increments total count, applies discount, applies PP and increments builder count")
        void addToTribeAppliesBuilderEffects() {
            PlayerInterface player = mock(PlayerInterface.class);
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            Builder builder = new Builder(12, Era.III, 3, 7, 4);

            when(player.getTribe()).thenReturn(tribe);

            builder.addToTribe(player);

            verify(player).getTribe();
            verify(tribe).incrementTotCount();
            verify(tribe).addBuildersDiscount(3);
            verify(tribe).addBuildersPP(7);
            verify(tribe).incrementBuilderCount();
            verifyNoMoreInteractions(tribe);
        }

        @Test
        @DisplayName("addToTribe propagates zero discount and zero PP as explicit effects")
        void addToTribePropagatesZeroValues() {
            PlayerInterface player = mock(PlayerInterface.class);
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            Builder builder = new Builder(13, Era.I, 0, 0, 2);

            when(player.getTribe()).thenReturn(tribe);

            builder.addToTribe(player);

            verify(player).getTribe();
            verify(tribe).incrementTotCount();
            verify(tribe).addBuildersDiscount(0);
            verify(tribe).addBuildersPP(0);
            verify(tribe).incrementBuilderCount();
            verifyNoMoreInteractions(tribe);
        }
    }
}