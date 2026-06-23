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
 * Unit test suite for {@link Gatherer}.
 *
 * <p>Verifies that the gatherer character correctly preserves the common
 * character values received at construction time and applies its tribe effect
 * when added to a player's tribe.</p>
 *
 * <p>The player and tribe are mocked so that the tests isolate {@code Gatherer}
 * behavior from the concrete player and tribe implementations.</p>
 */
@DisplayName("Gatherer")
class GathererTest {

    /** Identifier assigned to the gatherer used in constructor tests. */
    private static final int GATHERER_ID = 21;

    /** Minimum player count assigned to the gatherer used in constructor tests. */
    private static final int MIN_PLAYERS = 2;

    /** Identifier assigned to the gatherer used in tribe-effect tests. */
    private static final int TRIBE_EFFECT_GATHERER_ID = 22;

    /** Minimum player count assigned to the gatherer used in tribe-effect tests. */
    private static final int TRIBE_EFFECT_MIN_PLAYERS = 3;

    // =========================================================================
    // Initialization
    // =========================================================================

    /**
     * Tests constructor behavior and inherited character values.
     */
    @Nested
    @DisplayName("Initialization")
    class InitializationTest {

        /**
         * Verifies that {@link Gatherer#Gatherer(int, Era, int)} initializes the
         * common character values: ID, era, and minimum player count.
         *
         * <p>Component under test: {@code Gatherer} — constructor and inherited
         * character property preservation.</p>
         */
        @Test
        @DisplayName("constructor — initializes id, era and minPlayers")
        void constructor_WhenCalled_InitializesCommonCharacterValues() {
            // Arrange & Act
            Gatherer gatherer =
                    new Gatherer(GATHERER_ID, Era.I, MIN_PLAYERS);

            // Assert
            assertEquals(GATHERER_ID, gatherer.getId());
            assertEquals(Era.I, gatherer.getEra());
            assertEquals(MIN_PLAYERS, gatherer.getMinPlayers());
        }
    }

    // =========================================================================
    // Tribe effect
    // =========================================================================

    /**
     * Tests the effect applied when a gatherer is added to a player's tribe.
     */
    @Nested
    @DisplayName("Tribe effect")
    class TribeEffectTest {

        /**
         * Verifies that {@link Gatherer#addToTribe(PlayerInterface)} retrieves the
         * player's tribe, increments the total character count, and increments the
         * gatherer-specific count.
         *
         * <p>Component under test: {@code Gatherer} — tribe update performed when
         * the card is added to a player.</p>
         */
        @Test
        @DisplayName("addToTribe — increments total character count and gatherer count")
        void addToTribe_WhenCalled_IncrementsTotalCountAndGathererCount() {
            // Arrange
            PlayerInterface player = mock(PlayerInterface.class);
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            Gatherer gatherer = new Gatherer(
                    TRIBE_EFFECT_GATHERER_ID,
                    Era.II,
                    TRIBE_EFFECT_MIN_PLAYERS
            );

            when(player.getTribe()).thenReturn(tribe);

            // Act
            gatherer.addToTribe(player);

            // Assert
            verify(player).getTribe();
            verify(tribe).incrementTotCount();
            verify(tribe).incrementGathererCount();
            verifyNoMoreInteractions(tribe);
        }
    }
}