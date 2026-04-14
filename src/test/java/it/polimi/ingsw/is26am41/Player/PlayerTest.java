package it.polimi.ingsw.is26am41.Player;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Player.MyTribe;
import it.polimi.ingsw.is26am41.Model.Player.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Player")
class PlayerTest {

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    /** Player under test, re-created fresh before every test. */
    private Player player;

    @BeforeEach
    void setUp() {
        // Totem.RED is used as a representative value; any enum constant works.
        player = new Player("Alice", Totem.RED);
    }

    // =========================================================================
    // Constructor & simple getters
    // =========================================================================

    @Nested
    @DisplayName("Constructor and getters")
    class ConstructorTests {

        @Test
        @DisplayName("getNickname returns the name passed at construction")
        void getNickname_returnsCorrectName() {
            assertEquals("Alice", player.getNickname());
        }

        @Test
        @DisplayName("getTotem returns the totem passed at construction")
        void getTotem_returnsCorrectTotem() {
            assertEquals(Totem.RED, player.getTotem());
        }

        @Test
        @DisplayName("Initial food is 0")
        void initialFood_isZero() {
            assertEquals(0, player.getFood());
        }

        @Test
        @DisplayName("Initial PP is 0")
        void initialPP_isZero() {
            assertEquals(0, player.getPP());
        }

        @Test
        @DisplayName("getTribe returns a non-null MyTribe instance")
        void getTribe_notNull() {
            assertNotNull(player.getTribe());
            assertInstanceOf(MyTribe.class, player.getTribe());
        }

        @Test
        @DisplayName("Different players created with different totems carry the correct totem")
        void constructor_differentTotems() {
            Player blue  = new Player("Bob",  Totem.BLUE);
            Player white = new Player("Carol", Totem.WHITE);
            assertEquals(Totem.BLUE,  blue.getTotem());
            assertEquals(Totem.WHITE, white.getTotem());
        }
    }

    // =========================================================================
    // addFood
    // =========================================================================

    @Nested
    @DisplayName("addFood")
    class AddFoodTests {

        // --- branch: result >= 0 (no clamping needed) ---

        @Test
        @DisplayName("Adding a positive amount increases food")
        void addFood_positiveAmount_increases() {
            player.addFood(5);
            assertEquals(5, player.getFood());
        }

        @Test
        @DisplayName("Adding zero leaves food unchanged")
        void addFood_zero_noChange() {
            player.addFood(3);
            player.addFood(0);
            assertEquals(3, player.getFood());
        }

        @Test
        @DisplayName("Multiple successive additions accumulate correctly")
        void addFood_multipleAdditions_accumulate() {
            player.addFood(2);
            player.addFood(3);
            player.addFood(4);
            assertEquals(9, player.getFood());
        }

        @Test
        @DisplayName("Subtracting an amount smaller than current food reduces food (result > 0)")
        void addFood_negativeSmall_reducesFood() {
            player.addFood(10);
            player.addFood(-3);
            assertEquals(7, player.getFood());
        }

        @Test
        @DisplayName("Subtracting exactly the current food leaves food at 0 (result == 0)")
        void addFood_negativeExact_reachesZero() {
            player.addFood(5);
            player.addFood(-5);
            assertEquals(0, player.getFood());
        }

        // --- branch: result < 0 (Math.max clamps to 0) ---

        @Test
        @DisplayName("Subtracting more than current food clamps to 0, never negative")
        void addFood_negativeExcessive_clampsToZero() {
            player.addFood(3);
            player.addFood(-10);
            assertEquals(0, player.getFood());
        }

        @Test
        @DisplayName("Subtracting from 0 food stays at 0 (clamped)")
        void addFood_negativeFromZero_staysAtZero() {
            player.addFood(-7);
            assertEquals(0, player.getFood());
        }

        @Test
        @DisplayName("Subtracting exactly 1 more than balance clamps to 0 (boundary -1)")
        void addFood_oneBelowZero_clampsToZero() {
            player.addFood(4);
            player.addFood(-5); // 4 - 5 = -1 → clamped to 0
            assertEquals(0, player.getFood());
        }

        // --- game-rule scenarios ---

        @Test
        @DisplayName("Rule – 1st player starts with 2 food (setup step 10)")
        void startingFood_firstPlayer() {
            player.addFood(2);
            assertEquals(2, player.getFood());
        }

        @Test
        @DisplayName("Rule – 4th/5th player starts with 4 food (setup step 10)")
        void startingFood_fourthFifthPlayer() {
            player.addFood(4);
            assertEquals(4, player.getFood());
        }

        @Test
        @DisplayName("Rule – last-slot player pays 1 food; food decreases by 1")
        void lastSlot_paysOneFood() {
            player.addFood(3);
            player.addFood(-1); // pay last-slot cost
            assertEquals(2, player.getFood());
        }
    }

    // =========================================================================
    // addPP
    // =========================================================================

    @Nested
    @DisplayName("addPP")
    class AddPPTests {

        @Test
        @DisplayName("Adding positive PP increases PP")
        void addPP_positive_increases() {
            player.addPP(10);
            assertEquals(10, player.getPP());
        }

        @Test
        @DisplayName("Adding zero PP leaves PP unchanged")
        void addPP_zero_noChange() {
            player.addPP(5);
            player.addPP(0);
            assertEquals(5, player.getPP());
        }

        @Test
        @DisplayName("Multiple positive additions accumulate correctly")
        void addPP_multiplePositive_accumulate() {
            player.addPP(5);
            player.addPP(3);
            player.addPP(2);
            assertEquals(10, player.getPP());
        }

        @Test
        @DisplayName("Adding negative PP reduces PP (event penalty)")
        void addPP_negative_reducesPP() {
            player.addPP(10);
            player.addPP(-3);
            assertEquals(7, player.getPP());
        }

        @Test
        @DisplayName("PP can go below zero (negative PP is valid per rulebook)")
        void addPP_canGoBelowZero() {
            player.addPP(-5);
            assertEquals(-5, player.getPP());
        }

        @Test
        @DisplayName("PP mixed: bonuses and penalties cancel correctly")
        void addPP_mixedBonusAndPenalty() {
            player.addPP(15);  // Hunt win + Cave art
            player.addPP(-7);  // Shaman loss
            player.addPP(4);   // Building bonus
            player.addPP(-2);  // Last-slot penalty (no food scenario)
            assertEquals(10, player.getPP());
        }

        // --- rule-specific scenarios ---

        @Test
        @DisplayName("Rule – Shaman winner gains 5 PP (Era I)")
        void shamanWin_era1() {
            player.addPP(5);
            assertEquals(5, player.getPP());
        }

        @Test
        @DisplayName("Rule – Shaman loser loses 3 PP (Era I)")
        void shamanLoss_era1() {
            player.addPP(10); // some existing PP
            player.addPP(-3);
            assertEquals(7, player.getPP());
        }

        @Test
        @DisplayName("Rule – Hunt winner gains 1 PP per hunter (Era I)")
        void huntWin_era1_perHunter() {
            int hunters = 3;
            player.addPP( hunters);
            assertEquals(3, player.getPP());
        }

        @Test
        @DisplayName("Rule – last-slot player with no food loses 2 PP instead of paying food")
        void lastSlot_noFood_loses2PP() {
            // player has 0 food → game applies -2 PP penalty
            player.addPP(-2);
            assertEquals(-2, player.getPP());
            assertEquals(0, player.getFood()); // food unchanged
        }
    }

    // =========================================================================
    // canAfford
    // =========================================================================

    @Nested
    @DisplayName("canAfford")
    class CanAffordTests {

        // --- branch: food >= cost → true ---

        @Test
        @DisplayName("Returns true when food equals cost exactly (boundary)")
        void canAfford_foodEqualsCoast_true() {
            player.addFood(4);
            assertTrue(player.canAfford(4));
        }

        @Test
        @DisplayName("Returns true when food exceeds cost")
        void canAfford_foodExceedsCost_true() {
            player.addFood(7);
            assertTrue(player.canAfford(3));
        }

        @Test
        @DisplayName("Returns true when cost is 0 (free card), even with 0 food")
        void canAfford_zeroCost_alwaysTrue() {
            assertTrue(player.canAfford(0));
        }

        @Test
        @DisplayName("Returns true when cost is 0 and player has food")
        void canAfford_zeroCostWithFood_true() {
            player.addFood(5);
            assertTrue(player.canAfford(0));
        }

        // --- branch: food < cost → false ---

        @Test
        @DisplayName("Returns false when food is one less than cost (boundary -1)")
        void canAfford_oneShort_false() {
            player.addFood(3);
            assertFalse(player.canAfford(4));
        }

        @Test
        @DisplayName("Returns false when food is 0 and cost > 0")
        void canAfford_zeroFoodPositiveCost_false() {
            assertFalse(player.canAfford(1));
        }

        @Test
        @DisplayName("Returns false when food is much less than cost")
        void canAfford_farShort_false() {
            player.addFood(2);
            assertFalse(player.canAfford(10));
        }

        // --- game-rule scenarios ---

        @Test
        @DisplayName("Rule – builder discount may reduce building cost: player can afford after discount")
        void builderDiscount_playerCanAfford() {
            player.addFood(2);
            int rawCost    = 4;
            int discount   = 3; // e.g. two builders with discount 1+2
            int effectiveCost = Math.max(0, rawCost - discount); // = 1
            assertTrue(player.canAfford(effectiveCost));
        }

        @Test
        @DisplayName("Rule – building costs floor at 0: player can always afford a free building")
        void builderDiscount_exceedsCost_flooredAtZero() {
            // 0 food, but cost is floored to 0 by discount logic
            assertTrue(player.canAfford(0));
        }
    }

    // =========================================================================
    // getTribe – mutation persistence
    // =========================================================================

    @Nested
    @DisplayName("getTribe – shared-reference mutations")
    class GetTribeTests {

        @Test
        @DisplayName("Mutations through getTribe() persist on subsequent calls")
        void getTribe_mutationPersists() {
            player.getTribe().incrementHunterCount();
            assertEquals(1, player.getTribe().getHunterCount());
        }

        @Test
        @DisplayName("Both Player instances hold independent Tribe objects")
        void twoPlayers_independentTribes() {
            Player other = new Player("Bob", Totem.BLUE);
            player.getTribe().incrementHunterCount();
            assertEquals(1, player.getTribe().getHunterCount());
            assertEquals(0, other.getTribe().getHunterCount());
        }
    }
}