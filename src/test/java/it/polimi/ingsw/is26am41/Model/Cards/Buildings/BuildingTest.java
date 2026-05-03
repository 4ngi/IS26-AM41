package it.polimi.ingsw.is26am41.Model.Cards.Buildings;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BuildingTest {

    private static class TestBuilding extends Building {

        private boolean additionEffectCalled = false;
        private PlayerInterface playerReceivedByAdditionEffect;

        TestBuilding(Era era, int id, int foodCost, int pp) {
            super(era, id, foodCost, pp);
        }

        @Override
        public void onAdditionToTribe(PlayerInterface player) {
            this.additionEffectCalled = true;
            this.playerReceivedByAdditionEffect = player;
        }

        boolean wasAdditionEffectCalled() {
            return additionEffectCalled;
        }

        PlayerInterface getPlayerReceivedByAdditionEffect() {
            return playerReceivedByAdditionEffect;
        }
    }

    @Nested
    @DisplayName("Initialization")
    class InitializationTest {

        @Test
        @DisplayName("Constructor initializes era, id, food cost and prestige points")
        void constructorInitializesBuildingState() {
            Building building = new TestBuilding(Era.II, 101, 4, 7);

            assertEquals(Era.II, building.getEra());
            assertEquals(101, building.getId());
            assertEquals(4, building.getFoodCost());
            assertEquals(7, building.getPP());
        }

        @Test
        @DisplayName("Building can have zero food cost and zero prestige points")
        void buildingCanHaveZeroCostAndZeroPrestigePoints() {
            Building building = new TestBuilding(Era.I, 102, 0, 0);

            assertEquals(Era.I, building.getEra());
            assertEquals(102, building.getId());
            assertEquals(0, building.getFoodCost());
            assertEquals(0, building.getPP());
        }
    }

    @Nested
    @DisplayName("Adding to tribe")
    class AddToTribeTest {

        @Test
        @DisplayName("addToTribe pays discounted cost, stores building and applies addition effect")
        void addToTribePaysDiscountedCostStoresBuildingAndAppliesEffect() throws PickCardException {
            PlayerInterface player = mock(PlayerInterface.class);
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            TestBuilding building = new TestBuilding(Era.I, 201, 5, 2);

            when(player.getTribe()).thenReturn(tribe);
            when(tribe.getBuildersDiscount()).thenReturn(2);
            when(player.getFood()).thenReturn(3);

            building.addToTribe(player);

            verify(player).addFood(-3);
            verify(tribe).addBuilding(building);

            assertTrue(building.wasAdditionEffectCalled());
            assertSame(player, building.getPlayerReceivedByAdditionEffect());
        }

        @Test
        @DisplayName("addToTribe uses zero as minimum discounted cost")
        void addToTribeDoesNotCreateNegativeDiscountedCost() throws PickCardException {
            PlayerInterface player = mock(PlayerInterface.class);
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            TestBuilding building = new TestBuilding(Era.II, 202, 4, 3);

            when(player.getTribe()).thenReturn(tribe);
            when(tribe.getBuildersDiscount()).thenReturn(10);
            when(player.getFood()).thenReturn(0);

            building.addToTribe(player);

            verify(player).addFood(0);
            verify(tribe).addBuilding(building);

            assertTrue(building.wasAdditionEffectCalled());
            assertSame(player, building.getPlayerReceivedByAdditionEffect());
        }

        @Test
        @DisplayName("addToTribe accepts exact available food after discount")
        void addToTribeAcceptsExactFoodAfterDiscount() throws PickCardException {
            PlayerInterface player = mock(PlayerInterface.class);
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            TestBuilding building = new TestBuilding(Era.III, 203, 6, 4);

            when(player.getTribe()).thenReturn(tribe);
            when(tribe.getBuildersDiscount()).thenReturn(1);
            when(player.getFood()).thenReturn(5);

            building.addToTribe(player);

            verify(player).addFood(-5);
            verify(tribe).addBuilding(building);
            assertTrue(building.wasAdditionEffectCalled());
        }

        @Test
        @DisplayName("addToTribe throws when player cannot afford discounted cost")
        void addToTribeThrowsWhenPlayerCannotAffordDiscountedCost() {
            PlayerInterface player = mock(PlayerInterface.class);
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            TestBuilding building = new TestBuilding(Era.I, 204, 6, 1);

            when(player.getTribe()).thenReturn(tribe);
            when(tribe.getBuildersDiscount()).thenReturn(2);
            when(player.getFood()).thenReturn(3);

            PickCardException exception = assertThrows(
                    PickCardException.class,
                    () -> building.addToTribe(player)
            );

            assertEquals("You cannot afford this building", exception.getMessage());

            verify(player, never()).addFood(anyInt());
            verify(tribe, never()).addBuilding(any());
            assertFalse(building.wasAdditionEffectCalled());
        }
    }

    @Nested
    @DisplayName("Row interaction")
    class RowInteractionTest {

        @Test
        @DisplayName("removeFromRow delegates to CardRowInterface.removeBuildingCard with itself")
        void removeFromRowDelegatesToCardRow() {
            Building building = new TestBuilding(Era.I, 301, 2, 1);
            CardRowInterface row = mock(CardRowInterface.class);

            building.removeFromRow(row);

            verify(row).removeBuildingCard(building);
        }
    }
}