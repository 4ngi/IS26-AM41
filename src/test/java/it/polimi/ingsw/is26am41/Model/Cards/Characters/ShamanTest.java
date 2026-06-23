package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link Shaman}.
 *
 * <p>Covers constructor initialization, shaman-specific star values,
 * minimum-player requirements, and tribe effects applied when the card
 * is added to a player's tribe.</p>
 */
class ShamanTest {

    private static final int SHAMAN_ID = 51;
    private static final int ZERO_STAR_SHAMAN_ID = 52;
    private static final int EFFECT_SHAMAN_ID = 53;
    private static final int ZERO_EFFECT_SHAMAN_ID = 54;

    private static final int STANDARD_STARS = 2;
    private static final int HIGH_STARS = 4;
    private static final int ZERO_STARS = 0;

    private static final int MIN_PLAYERS_TWO = 2;
    private static final int MIN_PLAYERS_THREE = 3;
    private static final int MIN_PLAYERS_FIVE = 5;

    /**
     * Creates a mocked player whose tribe can be verified by tests.
     *
     * @param tribe tribe returned by the mocked player
     * @return configured mocked player
     */
    private PlayerInterface createPlayerWithTribe(MyTribeInterface tribe) {
        PlayerInterface player = mock(PlayerInterface.class);
        when(player.getTribe()).thenReturn(tribe);
        return player;
    }

    @Nested
    @DisplayName("Initialization")
    class InitializationTest {

        /**
         * Verifies that the constructor initializes both common character fields
         * and shaman-specific star values.
         */
        @Test
        @DisplayName("constructor_WhenCalled_InitializesCommonAndShamanValues")
        void constructor_WhenCalled_InitializesCommonAndShamanValues() {
            // Arrange & Act
            Shaman shaman = new Shaman(
                    SHAMAN_ID,
                    Era.I,
                    STANDARD_STARS,
                    MIN_PLAYERS_THREE
            );

            // Assert
            assertEquals(SHAMAN_ID, shaman.getId());
            assertEquals(Era.I, shaman.getEra());
            assertEquals(MIN_PLAYERS_THREE, shaman.getMinPlayers());
            assertEquals(STANDARD_STARS, shaman.getStars());
        }

        /**
         * Verifies that a shaman card can be created with zero stars.
         */
        @Test
        @DisplayName("constructor_WhenStarsAreZero_PreservesZeroStars")
        void constructor_WhenStarsAreZero_PreservesZeroStars() {
            // Arrange & Act
            Shaman shaman = new Shaman(
                    ZERO_STAR_SHAMAN_ID,
                    Era.II,
                    ZERO_STARS,
                    MIN_PLAYERS_TWO
            );

            // Assert
            assertEquals(ZERO_STARS, shaman.getStars());
            assertEquals(MIN_PLAYERS_TWO, shaman.getMinPlayers());
            assertEquals(Era.II, shaman.getEra());
        }
    }

    @Nested
    @DisplayName("Tribe effect")
    class TribeEffectTest {

        /**
         * Verifies that adding a shaman to a tribe increments the total card count,
         * adds shaman stars, and increments the shaman counter.
         */
        @Test
        @DisplayName("addToTribe_WhenCalled_AppliesShamanEffects")
        void addToTribe_WhenCalled_AppliesShamanEffects() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = createPlayerWithTribe(tribe);
            Shaman shaman = new Shaman(
                    EFFECT_SHAMAN_ID,
                    Era.III,
                    HIGH_STARS,
                    MIN_PLAYERS_FIVE
            );

            // Act
            shaman.addToTribe(player);

            // Assert
            verify(player).getTribe();
            verify(tribe).incrementTotCount();
            verify(tribe).addShamanStars(HIGH_STARS);
            verify(tribe).incrementShamanCount();
            verifyNoMoreInteractions(tribe);
        }

        /**
         * Verifies that zero shaman stars are still propagated explicitly to the tribe.
         */
        @Test
        @DisplayName("addToTribe_WhenStarsAreZero_PropagatesZeroStars")
        void addToTribe_WhenStarsAreZero_PropagatesZeroStars() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = createPlayerWithTribe(tribe);
            Shaman shaman = new Shaman(
                    ZERO_EFFECT_SHAMAN_ID,
                    Era.I,
                    ZERO_STARS,
                    MIN_PLAYERS_TWO
            );

            // Act
            shaman.addToTribe(player);

            // Assert
            verify(player).getTribe();
            verify(tribe).incrementTotCount();
            verify(tribe).addShamanStars(ZERO_STARS);
            verify(tribe).incrementShamanCount();
            verifyNoMoreInteractions(tribe);
        }
    }
}