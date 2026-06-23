package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Enums.InventorIconType;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link Inventor}.
 *
 * <p>Covers constructor initialization and tribe effects applied when an
 * inventor card is added to a player's tribe.</p>
 */
class InventorTest {

    private static final int INVENTOR_ID = 41;
    private static final int FIRST_EFFECT_INVENTOR_ID = 42;
    private static final int SECOND_EFFECT_INVENTOR_ID = 43;

    private static final int MIN_PLAYERS_TWO = 2;
    private static final int MIN_PLAYERS_THREE = 3;
    private static final int MIN_PLAYERS_FOUR = 4;

    /**
     * Creates a mocked player associated with the provided tribe.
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
         * Verifies that the constructor correctly initializes all inherited
         * character values.
         */
        @Test
        @DisplayName("constructor_WhenCalled_InitializesInventorValues")
        void constructor_WhenCalled_InitializesInventorValues() {
            // Arrange
            InventorIconType iconType = InventorIconType.values()[0];

            // Act
            Inventor inventor = new Inventor(
                    INVENTOR_ID,
                    Era.I,
                    iconType,
                    MIN_PLAYERS_TWO
            );

            // Assert
            assertEquals(INVENTOR_ID, inventor.getId());
            assertEquals(Era.I, inventor.getEra());
            assertEquals(MIN_PLAYERS_TWO, inventor.getMinPlayers());
        }
    }

    @Nested
    @DisplayName("Tribe effect")
    class TribeEffectTest {

        /**
         * Verifies that adding an inventor card increments the tribe total count
         * and adds the inventor icon associated with the card.
         */
        @Test
        @DisplayName("addToTribe_WhenCalled_IncrementsCountAndAddsIcon")
        void addToTribe_WhenCalled_IncrementsCountAndAddsIcon() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = createPlayerWithTribe(tribe);

            InventorIconType iconType = InventorIconType.values()[0];

            Inventor inventor = new Inventor(
                    FIRST_EFFECT_INVENTOR_ID,
                    Era.II,
                    iconType,
                    MIN_PLAYERS_THREE
            );

            // Act
            inventor.addToTribe(player);

            // Assert
            verify(player).getTribe();
            verify(tribe).incrementTotCount();
            verify(tribe).addInventorIcon(iconType);
            verifyNoMoreInteractions(tribe);
        }

        /**
         * Verifies that inventor icons are forwarded to the tribe unchanged.
         *
         * <p>This test uses a different icon value to ensure that the inventor
         * does not alter the icon before passing it to the tribe.</p>
         */
        @Test
        @DisplayName("addToTribe_WhenDifferentIconIsUsed_ForwardsExactIcon")
        void addToTribe_WhenDifferentIconIsUsed_ForwardsExactIcon() {
            // Arrange
            InventorIconType[] iconTypes = InventorIconType.values();

            if (iconTypes.length < 2) {
                return;
            }

            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = createPlayerWithTribe(tribe);

            InventorIconType iconType = iconTypes[1];

            Inventor inventor = new Inventor(
                    SECOND_EFFECT_INVENTOR_ID,
                    Era.III,
                    iconType,
                    MIN_PLAYERS_FOUR
            );

            // Act
            inventor.addToTribe(player);

            // Assert
            verify(player).getTribe();
            verify(tribe).incrementTotCount();
            verify(tribe).addInventorIcon(iconType);
            verifyNoMoreInteractions(tribe);
        }
    }
}