package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit test suite for {@link Builder}.
 *
 * <p>Verifies that the builder character correctly preserves both common
 * character values and builder-specific values received at construction time.
 * The tests also verify that adding a builder to a player's tribe updates the
 * tribe with the expected total character count, builder discount, builder
 * end-game prestige points, and builder count.</p>
 *
 * <p>The player and tribe are mocked so that the tests isolate {@code Builder}
 * behavior from the concrete player and tribe implementations.</p>
 */
@DisplayName("Builder")
class BuilderTest {

    /** Identifier assigned to the builder used in the standard constructor test. */
    private static final int BUILDER_ID = 10;

    /** Identifier assigned to the builder used in the zero-value constructor test. */
    private static final int ZERO_VALUE_BUILDER_ID = 11;

    /** Identifier assigned to the builder used in the standard tribe-effect test. */
    private static final int TRIBE_EFFECT_BUILDER_ID = 12;

    /** Identifier assigned to the builder used in the zero-value tribe-effect test. */
    private static final int ZERO_EFFECT_BUILDER_ID = 13;

    /** Era assigned to the standard builder used in constructor and effect tests. */
    private static final Era STANDARD_BUILDER_ERA = Era.II;

    /** Era assigned to the zero-value builder used in constructor and effect tests. */
    private static final Era ZERO_VALUE_BUILDER_ERA = Era.I;

    /** Discount assigned to the standard builder used in constructor tests. */
    private static final int STANDARD_DISCOUNT = 2;

    /** End-game prestige points assigned to the standard builder used in constructor tests. */
    private static final int STANDARD_END_GAME_PP = 5;

    /** Minimum player count assigned to the standard builder used in constructor tests. */
    private static final int STANDARD_MIN_PLAYERS = 3;

    /** Discount assigned to the builder used in the standard tribe-effect test. */
    private static final int EFFECT_DISCOUNT = 3;

    /** End-game prestige points assigned to the builder used in the standard tribe-effect test. */
    private static final int EFFECT_END_GAME_PP = 7;

    /** Minimum player count assigned to the builder used in the standard tribe-effect test. */
    private static final int EFFECT_MIN_PLAYERS = 4;

    /** Zero discount used to verify explicit zero-value handling. */
    private static final int ZERO_DISCOUNT = 0;

    /** Zero end-game prestige points used to verify explicit zero-value handling. */
    private static final int ZERO_END_GAME_PP = 0;

    /** Minimum player count assigned to zero-value builders. */
    private static final int ZERO_VALUE_MIN_PLAYERS = 2;

    // =========================================================================
    // Initialization
    // =========================================================================

    /**
     * Tests constructor behavior and inherited plus builder-specific values.
     */
    @Nested
    @DisplayName("Initialization")
    class InitializationTest {

        /**
         * Verifies that {@link Builder#Builder(int, Era, int, int, int)}
         * initializes both common character values and builder-specific values:
         * ID, era, minimum player count, building discount, and end-game prestige
         * points.
         *
         * <p>Component under test: {@code Builder} — constructor, inherited
         * character values, and builder-specific value preservation.</p>
         */
        @Test
        @DisplayName("constructor — initializes id, era, minPlayers, discount and end-game PP")
        void constructor_WhenCalled_InitializesCommonAndBuilderSpecificValues() {
            // Arrange & Act
            Builder builder = new Builder(
                    BUILDER_ID,
                    STANDARD_BUILDER_ERA,
                    STANDARD_DISCOUNT,
                    STANDARD_END_GAME_PP,
                    STANDARD_MIN_PLAYERS
            );

            // Assert
            assertEquals(BUILDER_ID, builder.getId());
            assertEquals(STANDARD_BUILDER_ERA, builder.getEra());
            assertEquals(STANDARD_MIN_PLAYERS, builder.getMinPlayers());
            assertEquals(STANDARD_DISCOUNT, builder.getDiscount());
            assertEquals(STANDARD_END_GAME_PP, builder.getEndGamePP());
        }

        /**
         * Verifies that {@link Builder#Builder(int, Era, int, int, int)} accepts
         * zero values for discount and end-game prestige points while preserving
         * the minimum player count.
         *
         * <p>Component under test: {@code Builder} — constructor handling of
         * zero builder-specific values.</p>
         */
        @Test
        @DisplayName("constructor — supports zero discount and zero end-game PP")
        void constructor_WhenDiscountAndEndGamePPAreZero_InitializesZeroValues() {
            // Arrange & Act
            Builder builder = new Builder(
                    ZERO_VALUE_BUILDER_ID,
                    ZERO_VALUE_BUILDER_ERA,
                    ZERO_DISCOUNT,
                    ZERO_END_GAME_PP,
                    ZERO_VALUE_MIN_PLAYERS
            );

            // Assert
            assertEquals(ZERO_DISCOUNT, builder.getDiscount());
            assertEquals(ZERO_END_GAME_PP, builder.getEndGamePP());
            assertEquals(ZERO_VALUE_MIN_PLAYERS, builder.getMinPlayers());
        }
    }

    // =========================================================================
    // Tribe effect
    // =========================================================================

    /**
     * Tests the effect applied when a builder is added to a player's tribe.
     */
    @Nested
    @DisplayName("Tribe effect")
    class TribeEffectTest {

        /**
         * Verifies that {@link Builder#addToTribe(PlayerInterface)} retrieves the
         * player's tribe, increments the total character count, applies the
         * builder discount, applies builder end-game prestige points, and
         * increments the builder-specific count.
         *
         * <p>Component under test: {@code Builder} — tribe update performed when
         * the card is added to a player.</p>
         */
        @Test
        @DisplayName("addToTribe — increments total count, applies discount and PP, increments builder count")
        void addToTribe_WhenCalled_AppliesBuilderEffects() {
            // Arrange
            PlayerInterface player = mock(PlayerInterface.class);
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            Builder builder = new Builder(
                    TRIBE_EFFECT_BUILDER_ID,
                    Era.III,
                    EFFECT_DISCOUNT,
                    EFFECT_END_GAME_PP,
                    EFFECT_MIN_PLAYERS
            );

            when(player.getTribe()).thenReturn(tribe);

            // Act
            builder.addToTribe(player);

            // Assert
            verify(player).getTribe();
            verify(tribe).incrementTotCount();
            verify(tribe).addBuildersDiscount(EFFECT_DISCOUNT);
            verify(tribe).addBuildersPP(EFFECT_END_GAME_PP);
            verify(tribe).incrementBuilderCount();
            verifyNoMoreInteractions(tribe);
        }

        /**
         * Verifies that {@link Builder#addToTribe(PlayerInterface)} still forwards
         * zero discount and zero end-game prestige points to the tribe as explicit
         * builder effects.
         *
         * <p>Component under test: {@code Builder} — explicit propagation of
         * zero builder-specific effects.</p>
         */
        @Test
        @DisplayName("addToTribe — propagates zero discount and zero end-game PP")
        void addToTribe_WhenDiscountAndEndGamePPAreZero_PropagatesZeroValues() {
            // Arrange
            PlayerInterface player = mock(PlayerInterface.class);
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            Builder builder = new Builder(
                    ZERO_EFFECT_BUILDER_ID,
                    ZERO_VALUE_BUILDER_ERA,
                    ZERO_DISCOUNT,
                    ZERO_END_GAME_PP,
                    ZERO_VALUE_MIN_PLAYERS
            );

            when(player.getTribe()).thenReturn(tribe);

            // Act
            builder.addToTribe(player);

            // Assert
            verify(player).getTribe();
            verify(tribe).incrementTotCount();
            verify(tribe).addBuildersDiscount(ZERO_DISCOUNT);
            verify(tribe).addBuildersPP(ZERO_END_GAME_PP);
            verify(tribe).incrementBuilderCount();
            verifyNoMoreInteractions(tribe);
        }
    }
}