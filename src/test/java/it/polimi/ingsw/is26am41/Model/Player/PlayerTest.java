package it.polimi.ingsw.is26am41.Model.Player;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    private Totem firstTotem() {
        return Totem.values()[0];
    }

    @Nested
    @DisplayName("Initialization")
    class InitializationTest {

        @Test
        @DisplayName("Constructor initializes nickname, totem, food, PP and tribe")
        void constructorInitializesPlayerState() {
            Totem totem = firstTotem();

            Player player = new Player("Alice", totem);

            assertEquals("Alice", player.getNickname());
            assertEquals(totem, player.getTotem());
            assertEquals(0, player.getFood());
            assertEquals(0, player.getPP());
            assertInstanceOf(MyTribe.class, player.getTribe());
        }

        @Test
        @DisplayName("getTribe returns the same tribe instance across calls")
        void getTribeReturnsSameInstanceAcrossCalls() {
            Player player = new Player("Bob", firstTotem());

            MyTribeInterface firstCall = player.getTribe();
            MyTribeInterface secondCall = player.getTribe();

            assertSame(firstCall, secondCall);
        }
    }

    @Nested
    @DisplayName("Food management")
    class FoodManagementTest {

        @Test
        @DisplayName("addFood increases food when amount is positive")
        void addFoodIncreasesFood() {
            Player player = new Player("Alice", firstTotem());

            player.addFood(5);
            player.addFood(3);

            assertEquals(8, player.getFood());
        }

        @Test
        @DisplayName("addFood decreases food when amount is negative")
        void addFoodCanDecreaseFood() {
            Player player = new Player("Alice", firstTotem());

            player.addFood(10);
            player.addFood(-4);

            assertEquals(6, player.getFood());
        }

        @Test
        @DisplayName("addFood never lets food go below zero")
        void addFoodNeverGoesBelowZero() {
            Player player = new Player("Alice", firstTotem());

            player.addFood(3);
            player.addFood(-10);

            assertEquals(0, player.getFood());
        }

        @Test
        @DisplayName("addFood with zero leaves food unchanged")
        void addFoodWithZeroLeavesFoodUnchanged() {
            Player player = new Player("Alice", firstTotem());

            player.addFood(4);
            player.addFood(0);

            assertEquals(4, player.getFood());
        }

        @Test
        @DisplayName("canAfford returns true when food is greater than or equal to cost")
        void canAffordReturnsTrueWhenFoodIsEnough() {
            Player player = new Player("Alice", firstTotem());

            player.addFood(5);

            assertTrue(player.canAfford(5));
            assertTrue(player.canAfford(3));
        }

        @Test
        @DisplayName("canAfford returns false when food is lower than cost")
        void canAffordReturnsFalseWhenFoodIsNotEnough() {
            Player player = new Player("Alice", firstTotem());

            player.addFood(4);

            assertFalse(player.canAfford(5));
        }

        @Test
        @DisplayName("canAfford zero cost is true")
        void canAffordZeroCostIsTrue() {
            Player player = new Player("Alice", firstTotem());

            assertTrue(player.canAfford(0));
        }
    }

    @Nested
    @DisplayName("Prestige points management")
    class PrestigePointsManagementTest {

        @Test
        @DisplayName("addPP increases prestige points")
        void addPPIncreasesPrestigePoints() {
            Player player = new Player("Alice", firstTotem());

            player.addPP(7);
            player.addPP(3);

            assertEquals(10, player.getPP());
        }

        @Test
        @DisplayName("addPP can decrease prestige points according to current implementation")
        void addPPCanDecreasePrestigePoints() {
            Player player = new Player("Alice", firstTotem());

            player.addPP(10);
            player.addPP(-4);

            assertEquals(6, player.getPP());
        }

        @Test
        @DisplayName("addPP with zero leaves prestige points unchanged")
        void addPPWithZeroLeavesPrestigePointsUnchanged() {
            Player player = new Player("Alice", firstTotem());

            player.addPP(6);
            player.addPP(0);

            assertEquals(6, player.getPP());
        }
    }
}