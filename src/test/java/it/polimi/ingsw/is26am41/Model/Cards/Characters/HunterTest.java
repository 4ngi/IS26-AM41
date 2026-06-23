package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit test suite for {@link Hunter}.
 *
 * <p>Verifies that the hunter character correctly preserves the common character
 * values and the hunter-specific ham flag received at construction time. The
 * tests also verify that adding a hunter to a player's tribe updates the total
 * character count, hunter count, and, when applicable, grants food according to
 * the updated hunter count.</p>
 *
 * <p>The player and tribe are mocked so that the tests isolate {@code Hunter}
 * behavior from the concrete player and tribe implementations.</p>
 */
@DisplayName("Hunter")
class HunterTest {

    /** Identifier assigned to the hunter with ham used in constructor tests. */
    private static final int HUNTER_WITH_HAM_ID = 31;

    /** Identifier assigned to the hunter without ham used in constructor tests. */
    private static final int HUNTER_WITHOUT_HAM_ID = 32;

    /** Identifier assigned to the hunter used in the standard tribe-effect test. */
    private static final int TRIBE_EFFECT_HUNTER_ID = 33;

    /** Identifier assigned to the hunter with ham used in food-bonus tests. */
    private static final int FOOD_BONUS_HUNTER_ID = 34;

    /** Identifier assigned to the hunter with ham used in zero-food tests. */
    private static final int ZERO_FOOD_HUNTER_ID = 35;

    /** Minimum player count assigned to the hunter with ham. */
    private static final int HUNTER_WITH_HAM_MIN_PLAYERS = 2;

    /** Minimum player count assigned to the hunter without ham. */
    private static final int HUNTER_WITHOUT_HAM_MIN_PLAYERS = 4;

    /** Minimum player count assigned to the hunter used in food-bonus tests. */
    private static final int FOOD_BONUS_MIN_PLAYERS = 3;

    /** Minimum player count assigned to the hunter used in zero-food tests. */
    private static final int ZERO_FOOD_MIN_PLAYERS = 5;

    /** Updated hunter count used to compute the ham food bonus. */
    private static final int UPDATED_HUNTER_COUNT = 4;

    /** Hunter count used to verify explicit zero-food handling. */
    private static final int ZERO_HUNTER_COUNT = 0;

    // =========================================================================
    // Initialization
    // =========================================================================

    /**
     * Tests constructor behavior and hunter-specific values.
     */
    @Nested
    @DisplayName("Initialization")
    class InitializationTest {

        /**
         * Verifies that {@link Hunter#Hunter(int, Era, boolean, int)} initializes
         * the common character values and stores {@code true} for the ham flag.
         *
         * <p>Component under test: {@code Hunter} — constructor, inherited
         * character values, and positive ham flag preservation.</p>
         */
        @Test
        @DisplayName("constructor — initializes hunter with ham")
        void constructor_WhenHunterHasHam_InitializesHunterWithHam() {
            // Arrange & Act
            Hunter hunter = new Hunter(
                    HUNTER_WITH_HAM_ID,
                    Era.I,
                    true,
                    HUNTER_WITH_HAM_MIN_PLAYERS
            );

            // Assert
            assertEquals(HUNTER_WITH_HAM_ID, hunter.getId());
            assertEquals(Era.I, hunter.getEra());
            assertEquals(HUNTER_WITH_HAM_MIN_PLAYERS, hunter.getMinPlayers());
            assertTrue(hunter.hasHam());
        }

        /**
         * Verifies that {@link Hunter#Hunter(int, Era, boolean, int)} initializes
         * the common character values and stores {@code false} for the ham flag.
         *
         * <p>Component under test: {@code Hunter} — constructor, inherited
         * character values, and negative ham flag preservation.</p>
         */
        @Test
        @DisplayName("constructor — initializes hunter without ham")
        void constructor_WhenHunterHasNoHam_InitializesHunterWithoutHam() {
            // Arrange & Act
            Hunter hunter = new Hunter(
                    HUNTER_WITHOUT_HAM_ID,
                    Era.II,
                    false,
                    HUNTER_WITHOUT_HAM_MIN_PLAYERS
            );

            // Assert
            assertEquals(HUNTER_WITHOUT_HAM_ID, hunter.getId());
            assertEquals(Era.II, hunter.getEra());
            assertEquals(HUNTER_WITHOUT_HAM_MIN_PLAYERS, hunter.getMinPlayers());
            assertFalse(hunter.hasHam());
        }
    }

    // =========================================================================
    // Tribe effect
    // =========================================================================

    /**
     * Tests the effect applied when a hunter is added to a player's tribe.
     */
    @Nested
    @DisplayName("Tribe effect")
    class TribeEffectTest {

        /**
         * Verifies that {@link Hunter#addToTribe(PlayerInterface)} always
         * retrieves the player's tribe, increments the total character count, and
         * increments the hunter-specific count.
         *
         * <p>When the hunter has no ham, the method must not read the hunter count
         * for food computation and must not add food to the player.</p>
         *
         * <p>Component under test: {@code Hunter} — tribe update without ham food
         * bonus.</p>
         */
        @Test
        @DisplayName("addToTribe — hunter without ham increments counts and adds no food")
        void addToTribe_WhenHunterHasNoHam_IncrementsCountsWithoutAddingFood() {
            // Arrange
            PlayerInterface player = mock(PlayerInterface.class);
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            Hunter hunter = new Hunter(
                    TRIBE_EFFECT_HUNTER_ID,
                    Era.I,
                    false,
                    HUNTER_WITH_HAM_MIN_PLAYERS
            );

            when(player.getTribe()).thenReturn(tribe);

            // Act
            hunter.addToTribe(player);

            // Assert
            verify(player).getTribe();
            verify(tribe).incrementTotCount();
            verify(tribe).incrementHunterCount();
            verify(tribe, never()).getHunterCount();
            verify(player, never()).addFood(anyInt());
            verifyNoMoreInteractions(tribe);
        }

        /**
         * Verifies that {@link Hunter#addToTribe(PlayerInterface)} increments the
         * total and hunter-specific counts before reading the updated hunter count,
         * then grants food equal to that updated count when the hunter has ham.
         *
         * <p>Component under test: {@code Hunter} — ham food bonus based on updated
         * hunter count.</p>
         */
        @Test
        @DisplayName("addToTribe — hunter with ham adds food equal to updated hunter count")
        void addToTribe_WhenHunterHasHam_AddsFoodEqualToUpdatedHunterCount() {
            // Arrange
            PlayerInterface player = mock(PlayerInterface.class);
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            Hunter hunter = new Hunter(
                    FOOD_BONUS_HUNTER_ID,
                    Era.II,
                    true,
                    FOOD_BONUS_MIN_PLAYERS
            );

            when(player.getTribe()).thenReturn(tribe);
            when(tribe.getHunterCount()).thenReturn(UPDATED_HUNTER_COUNT);

            // Act
            hunter.addToTribe(player);

            // Assert
            InOrder tribeOrder = inOrder(tribe);
            tribeOrder.verify(tribe).incrementTotCount();
            tribeOrder.verify(tribe).incrementHunterCount();
            tribeOrder.verify(tribe).getHunterCount();

            verify(player).getTribe();
            verify(player).addFood(UPDATED_HUNTER_COUNT);
            verifyNoMoreInteractions(tribe);
        }

        /**
         * Verifies that {@link Hunter#addToTribe(PlayerInterface)} explicitly adds
         * zero food when the hunter has ham but the updated hunter count is zero.
         *
         * <p>Component under test: {@code Hunter} — ham food bonus with zero
         * updated hunter count.</p>
         */
        @Test
        @DisplayName("addToTribe — hunter with ham adds zero food when updated hunter count is zero")
        void addToTribe_WhenHunterHasHamAndUpdatedHunterCountIsZero_AddsZeroFood() {
            // Arrange
            PlayerInterface player = mock(PlayerInterface.class);
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            Hunter hunter = new Hunter(
                    ZERO_FOOD_HUNTER_ID,
                    Era.III,
                    true,
                    ZERO_FOOD_MIN_PLAYERS
            );

            when(player.getTribe()).thenReturn(tribe);
            when(tribe.getHunterCount()).thenReturn(ZERO_HUNTER_COUNT);

            // Act
            hunter.addToTribe(player);

            // Assert
            verify(player).getTribe();
            verify(tribe).incrementTotCount();
            verify(tribe).incrementHunterCount();
            verify(tribe).getHunterCount();
            verify(player).addFood(ZERO_HUNTER_COUNT);
            verifyNoMoreInteractions(tribe);
        }
    }
}