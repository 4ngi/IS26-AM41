package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Enums.InventorIconType;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InventorTest {

    @Nested
    @DisplayName("Initialization")
    class InitializationTest {

        @Test
        @DisplayName("Constructor initializes common character values")
        void constructorInitializesInventor() {
            InventorIconType iconType = InventorIconType.values()[0];
            Inventor inventor = new Inventor(41, Era.I, iconType, 2);

            assertEquals(41, inventor.getId());
            assertEquals(Era.I, inventor.getEra());
            assertEquals(2, inventor.getMinPlayers());
        }
    }

    @Nested
    @DisplayName("Tribe effect")
    class TribeEffectTest {

        @Test
        @DisplayName("addToTribe increments total count and adds inventor icon")
        void addToTribeIncrementsTotalCountAndAddsIcon() {
            PlayerInterface player = mock(PlayerInterface.class);
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            InventorIconType iconType = InventorIconType.values()[0];
            Inventor inventor = new Inventor(42, Era.II, iconType, 3);

            when(player.getTribe()).thenReturn(tribe);

            inventor.addToTribe(player);

            verify(player).getTribe();
            verify(tribe).incrementTotCount();
            verify(tribe).addInventorIcon(iconType);
            verifyNoMoreInteractions(tribe);
        }

        @Test
        @DisplayName("Different inventor icons are passed to tribe without being altered")
        void differentInventorIconsArePassedToTribe() {
            InventorIconType[] iconTypes = InventorIconType.values();

            if (iconTypes.length < 2) {
                return;
            }

            PlayerInterface player = mock(PlayerInterface.class);
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            InventorIconType iconType = iconTypes[1];
            Inventor inventor = new Inventor(43, Era.III, iconType, 4);

            when(player.getTribe()).thenReturn(tribe);

            inventor.addToTribe(player);

            verify(player).getTribe();
            verify(tribe).incrementTotCount();
            verify(tribe).addInventorIcon(iconType);
            verifyNoMoreInteractions(tribe);
        }
    }
}