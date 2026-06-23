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
 * Unit test suite for {@link Artist}.
 *
 * <p>Verifies that the artist character correctly preserves the common character
 * values received at construction time and applies its tribe effect when added
 * to a player's tribe.</p>
 *
 * <p>The player and tribe are mocked so that the tests isolate {@code Artist}
 * behavior from the concrete player and tribe implementations.</p>
 */
@DisplayName("Artist")
class ArtistTest {

    /** Identifier assigned to the artist used in constructor tests. */
    private static final int ARTIST_ID = 1;

    /** Minimum player count assigned to the artist used in constructor tests. */
    private static final int MIN_PLAYERS = 2;

    /** Identifier assigned to the artist used in tribe-effect tests. */
    private static final int TRIBE_EFFECT_ARTIST_ID = 2;

    /** Minimum player count assigned to the artist used in tribe-effect tests. */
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
         * Verifies that {@link Artist#Artist(int, Era, int)} initializes the common
         * character values: ID, era, and minimum player count.
         *
         * <p>Component under test: {@code Artist} — constructor and inherited
         * character property preservation.</p>
         */
        @Test
        @DisplayName("constructor — initializes id, era and minPlayers")
        void constructor_WhenCalled_InitializesCommonCharacterValues() {
            // Arrange & Act
            Artist artist = new Artist(ARTIST_ID, Era.I, MIN_PLAYERS);

            // Assert
            assertEquals(ARTIST_ID, artist.getId());
            assertEquals(Era.I, artist.getEra());
            assertEquals(MIN_PLAYERS, artist.getMinPlayers());
        }
    }

    // =========================================================================
    // Tribe effect
    // =========================================================================

    /**
     * Tests the effect applied when an artist is added to a player's tribe.
     */
    @Nested
    @DisplayName("Tribe effect")
    class TribeEffectTest {

        /**
         * Verifies that {@link Artist#addToTribe(PlayerInterface)} retrieves the
         * player's tribe, increments the total character count, and increments the
         * artist-specific count.
         *
         * <p>Component under test: {@code Artist} — tribe update performed when
         * the card is added to a player.</p>
         */
        @Test
        @DisplayName("addToTribe — increments total character count and artist count")
        void addToTribe_WhenCalled_IncrementsTotalCountAndArtistCount() {
            // Arrange
            PlayerInterface player = mock(PlayerInterface.class);
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            Artist artist = new Artist(
                    TRIBE_EFFECT_ARTIST_ID,
                    Era.II,
                    TRIBE_EFFECT_MIN_PLAYERS
            );

            when(player.getTribe()).thenReturn(tribe);

            // Act
            artist.addToTribe(player);

            // Assert
            verify(player).getTribe();
            verify(tribe).incrementTotCount();
            verify(tribe).incrementArtistCount();
            verifyNoMoreInteractions(tribe);
        }
    }
}