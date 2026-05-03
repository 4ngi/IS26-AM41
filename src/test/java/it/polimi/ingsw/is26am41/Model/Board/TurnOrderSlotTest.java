package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class TurnOrderSlotTest {

    @Nested
    @DisplayName("Initialization")
    class InitializationTest {

        @Test
        @DisplayName("Constructor initializes fixed values and free state")
        void constructorInitializesSlotCorrectly() {
            TurnOrderSlot slot = new TurnOrderSlot(1, 2, 3);

            assertEquals(1, slot.getPosition());
            assertEquals(2, slot.getHam());
            assertEquals(3, slot.getPP());

            assertFalse(slot.isBusy());
            assertNull(slot.getPlayer());
        }
    }

    @Nested
    @DisplayName("Player placement")
    class PlayerPlacementTest {

        @Test
        @DisplayName("setPlayer stores player and marks slot as busy")
        void setPlayerOccupiesSlot() {
            TurnOrderSlot slot = new TurnOrderSlot(2, 0, 1);
            PlayerInterface player = mock(PlayerInterface.class);

            slot.setPlayer(player);

            assertTrue(slot.isBusy());
            assertSame(player, slot.getPlayer());
        }

        @Test
        @DisplayName("setPlayer can replace the current player")
        void setPlayerReplacesCurrentPlayer() {
            TurnOrderSlot slot = new TurnOrderSlot(3, 1, 0);
            PlayerInterface firstPlayer = mock(PlayerInterface.class);
            PlayerInterface secondPlayer = mock(PlayerInterface.class);

            slot.setPlayer(firstPlayer);
            slot.setPlayer(secondPlayer);

            assertTrue(slot.isBusy());
            assertSame(secondPlayer, slot.getPlayer());
        }

        @Test
        @DisplayName("clearOrderSlot removes player and frees slot")
        void clearOrderSlotFreesSlot() {
            TurnOrderSlot slot = new TurnOrderSlot(4, 1, 2);
            PlayerInterface player = mock(PlayerInterface.class);

            slot.setPlayer(player);
            slot.clearOrderSlot();

            assertFalse(slot.isBusy());
            assertNull(slot.getPlayer());
        }

        @Test
        @DisplayName("clearOrderSlot on already free slot keeps slot free")
        void clearOrderSlotOnFreeSlotKeepsSlotFree() {
            TurnOrderSlot slot = new TurnOrderSlot(5, 0, 0);

            slot.clearOrderSlot();

            assertFalse(slot.isBusy());
            assertNull(slot.getPlayer());
        }
    }

    @Nested
    @DisplayName("Copy")
    class CopyTest {

        @Test
        @DisplayName("copy returns a free slot with same position and rewards")
        void copyReturnsFreshSlotWithSameConfiguration() {
            TurnOrderSlot original = new TurnOrderSlot(6, 2, 5);
            PlayerInterface player = mock(PlayerInterface.class);

            original.setPlayer(player);

            TurnOrderSlotInterface copy = original.copy();

            assertNotSame(original, copy);

            assertEquals(6, copy.getPosition());
            assertEquals(2, copy.getHam());
            assertEquals(5, copy.getPP());

            assertFalse(copy.isBusy());
            assertNull(copy.getPlayer());
        }
    }
}