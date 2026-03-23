package it.polimi.ingsw.is26am41.Player;

import it.polimi.ingsw.is26am41.Cards.InventorIconType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Player")
class PlayerTest {

    private Player player;

    @BeforeEach
    void setUp() {
        player = new Player("Alice", Totem.RED);
    }

    // ── Construction ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Construction")
    class Construction {

        @Test
        @DisplayName("getNickname() returns the name passed to constructor")
        void getNicknameReturnsCorrectName() {
            assertEquals("Alice", player.getNickname());
        }

        @Test
        @DisplayName("getTotem() returns the totem passed to constructor")
        void getTotemReturnsCorrectTotem() {
            assertEquals(Totem.RED, player.getTotem());
        }

        @Test
        @DisplayName("initial food is 0")
        void initialFoodIsZero() {
            assertEquals(0, player.getFood());
        }

        @Test
        @DisplayName("initial PP is 0")
        void initialPPIsZero() {
            assertEquals(0, player.getPP());
        }

        @Test
        @DisplayName("getTribe() returns a non-null MyTribe instance")
        void getTribeReturnsNonNull() {
            assertNotNull(player.getTribe());
        }

        @Test
        @DisplayName("getTribe() always returns the same instance (composition, not new object each call)")
        void getTribeReturnsSameInstance() {
            assertSame(player.getTribe(), player.getTribe());
        }

        @Test
        @DisplayName("two players with different totems are fully independent")
        void twoPlayersAreIndependent() {
            Player other = new Player("Bob", Totem.BLUE);
            other.addFood(5);
            other.addPP(10);
            assertEquals(0, player.getFood());
            assertEquals(0, player.getPP());
        }

        @Test
        @DisplayName("two players have distinct MyTribe instances")
        void twoPlayersHaveDistinctTribes() {
            Player other = new Player("Bob", Totem.BLUE);
            assertNotSame(player.getTribe(), other.getTribe());
        }

        @Test
        @DisplayName("all Totem values are accepted without error")
        void allTotemValuesAccepted() {
            for (Totem t : Totem.values()) {
                Player p = new Player("test", t);
                assertEquals(t, p.getTotem());
            }
        }
    }

    // ── addFood() ─────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("addFood()")
    class AddFood {

        @Test
        @DisplayName("positive amount increases food")
        void positiveAmountIncreasesFood() {
            player.addFood(3);
            assertEquals(3, player.getFood());
        }

        @Test
        @DisplayName("multiple positive calls are cumulative")
        void multipleCumulativePositiveCalls() {
            player.addFood(2);
            player.addFood(3);
            assertEquals(5, player.getFood());
        }

        @Test
        @DisplayName("negative amount decreases food")
        void negativeAmountDecreasesFood() {
            player.addFood(5);
            player.addFood(-2);
            assertEquals(3, player.getFood());
        }

        @Test
        @DisplayName("food is clamped to 0 when negative delta exceeds current food")
        void foodClampedToZeroOnOverdraw() {
            player.addFood(2);
            player.addFood(-10);
            assertEquals(0, player.getFood());
        }

        @Test
        @DisplayName("addFood(0) has no effect")
        void addFoodZeroHasNoEffect() {
            player.addFood(5);
            player.addFood(0);
            assertEquals(5, player.getFood());
        }

        @Test
        @DisplayName("addFood(-N) on zero food stays at 0 (clamped, not negative)")
        void addFoodNegativeOnZeroFoodStaysZero() {
            player.addFood(-5);
            assertEquals(0, player.getFood());
        }

        @Test
        @DisplayName("food reduced exactly to 0 when delta equals current food")
        void foodReducedExactlyToZero() {
            player.addFood(3);
            player.addFood(-3);
            assertEquals(0, player.getFood());
        }

        @Test
        @DisplayName("Game.init() first player distribution: addFood(2) gives 2")
        void firstPlayerInitialFoodDistribution() {
            player.addFood(2);
            assertEquals(2, player.getFood());
        }

        @Test
        @DisplayName("Game.init() fourth player distribution: addFood(4) gives 4")
        void fourthPlayerInitialFoodDistribution() {
            player.addFood(4);
            assertEquals(4, player.getFood());
        }
    }

    // ── addPP() ───────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("addPP()")
    class AddPP {

        @Test
        @DisplayName("positive amount increases PP")
        void positiveAmountIncreasesPP() {
            player.addPP(5);
            assertEquals(5, player.getPP());
        }

        @Test
        @DisplayName("multiple calls are cumulative")
        void multipleCumulativeCalls() {
            player.addPP(3);
            player.addPP(4);
            assertEquals(7, player.getPP());
        }

        @Test
        @DisplayName("negative amount decreases PP (no floor — PP can go negative)")
        void negativeAmountDecreasesPP() {
            player.addPP(-2);
            assertEquals(-2, player.getPP());
        }

        @Test
        @DisplayName("addPP(0) has no effect")
        void addPPZeroHasNoEffect() {
            player.addPP(5);
            player.addPP(0);
            assertEquals(5, player.getPP());
        }

        @Test
        @DisplayName("last-slot penalty of -2 is applied correctly")
        void lastSlotPenaltyMinusTwoApplied() {
            player.addPP(10);
            player.addPP(-2);
            assertEquals(8, player.getPP());
        }

        @Test
        @DisplayName("PP can go deeply negative with no clamping")
        void ppCanGoDeeplyNegative() {
            player.addPP(-100);
            assertEquals(-100, player.getPP());
        }

        @Test
        @DisplayName("PP and food are fully independent counters")
        void ppAndFoodAreIndependent() {
            player.addFood(3);
            player.addPP(7);
            assertEquals(3, player.getFood());
            assertEquals(7, player.getPP());
        }
    }

    // ── canAfford() ───────────────────────────────────────────────────────────

    @Nested
    @DisplayName("canAfford()")
    class CanAfford {

        @Test
        @DisplayName("returns true when food equals cost (exact match)")
        void trueWhenFoodEqualsCost() {
            player.addFood(3);
            assertTrue(player.canAfford(3));
        }

        @Test
        @DisplayName("returns true when food exceeds cost")
        void trueWhenFoodExceedsCost() {
            player.addFood(5);
            assertTrue(player.canAfford(3));
        }

        @Test
        @DisplayName("returns false when food is less than cost")
        void falseWhenFoodLessThanCost() {
            player.addFood(2);
            assertFalse(player.canAfford(3));
        }

        @Test
        @DisplayName("returns true for cost 0 regardless of food")
        void trueForCostZeroRegardlessOfFood() {
            assertTrue(player.canAfford(0));
        }

        @Test
        @DisplayName("returns false when food is 0 and cost is positive")
        void falseWhenFoodZeroAndCostPositive() {
            assertFalse(player.canAfford(1));
        }

        @Test
        @DisplayName("canAfford reflects food state after addFood changes")
        void reflectsFoodStateAfterChanges() {
            assertFalse(player.canAfford(3));
            player.addFood(3);
            assertTrue(player.canAfford(3));
            player.addFood(-3);
            assertFalse(player.canAfford(3));
        }
    }
}