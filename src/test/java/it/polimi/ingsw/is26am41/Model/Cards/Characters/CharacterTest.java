package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * Unit test suite for {@link Character}.
 *
 * <p>Verifies the common behavior shared by all concrete character cards:
 * preservation of constructor values and interaction with {@link CardRowInterface}
 * when the character is added to or removed from a card row.</p>
 *
 * <p>A minimal concrete {@code TestCharacter} implementation is used to isolate
 * the abstract {@code Character} behavior from the specific effects implemented
 * by real character subclasses.</p>
 */
@DisplayName("Character")
class CharacterTest {

    /** Identifier assigned to the character used in the standard constructor test. */
    private static final int CHARACTER_ID = 10;

    /** Minimum player count assigned to the character used in the standard constructor test. */
    private static final int MIN_PLAYERS = 3;

    /** Identifier assigned to the character available from two players. */
    private static final int TWO_PLAYERS_CHARACTER_ID = 1;

    /** Identifier assigned to the character available from five players. */
    private static final int FIVE_PLAYERS_CHARACTER_ID = 2;

    /** Minimum player count for a character available in two-player games. */
    private static final int TWO_PLAYERS = 2;

    /** Minimum player count for a character available only in five-player games. */
    private static final int FIVE_PLAYERS = 5;

    /** Identifier assigned to the character used in add-to-row tests. */
    private static final int ADD_TO_ROW_CHARACTER_ID = 20;

    /** Identifier assigned to the character used in remove-from-row tests. */
    private static final int REMOVE_FROM_ROW_CHARACTER_ID = 30;

    /** Minimum player count assigned to the character used in remove-from-row tests. */
    private static final int REMOVE_FROM_ROW_MIN_PLAYERS = 4;

    /**
     * Minimal concrete implementation of {@link Character}.
     *
     * <p>This class exists only to make the abstract superclass instantiable
     * during tests of common character behavior.</p>
     */
    private static class TestCharacter extends Character {

        /**
         * Creates a test character with the given common character values.
         *
         * @param id unique card identifier
         * @param era card era
         * @param minPlayers minimum number of players required for the card
         */
        TestCharacter(int id, Era era, int minPlayers) {
            super(id, era, minPlayers);
        }

        /**
         * Empty implementation used because tribe effects are tested in concrete
         * character subclasses.
         *
         * @param playerInterface player that would receive the character effect
         */
        @Override
        public void addToTribe(PlayerInterface playerInterface) {
            // Intentionally empty: concrete tribe effects are tested in subclasses.
        }
    }

    // =========================================================================
    // Common character state
    // =========================================================================

    /**
     * Tests constructor behavior and common character state.
     */
    @Nested
    @DisplayName("Common character state")
    class CommonStateTest {

        /**
         * Verifies that {@link Character#Character(int, Era, int)} initializes the
         * common character values: ID, era, and minimum player count.
         *
         * <p>Component under test: {@code Character} — constructor and common
         * property preservation.</p>
         */
        @Test
        @DisplayName("constructor — initializes id, era and minPlayers")
        void constructor_WhenCalled_InitializesCommonCharacterState() {
            // Arrange & Act
            Character character =
                    new TestCharacter(CHARACTER_ID, Era.I, MIN_PLAYERS);

            // Assert
            assertEquals(CHARACTER_ID, character.getId());
            assertEquals(Era.I, character.getEra());
            assertEquals(MIN_PLAYERS, character.getMinPlayers());
        }

        /**
         * Verifies that {@link Character#Character(int, Era, int)} preserves
         * different valid minimum-player values.
         *
         * <p>Component under test: {@code Character} — minPlayers preservation
         * across different player-count requirements.</p>
         */
        @Test
        @DisplayName("constructor — preserves different minPlayers values")
        void constructor_WhenMinPlayersValuesDiffer_PreservesValues() {
            // Arrange & Act
            Character twoPlayersCharacter =
                    new TestCharacter(
                            TWO_PLAYERS_CHARACTER_ID,
                            Era.II,
                            TWO_PLAYERS
                    );

            Character fivePlayersCharacter =
                    new TestCharacter(
                            FIVE_PLAYERS_CHARACTER_ID,
                            Era.III,
                            FIVE_PLAYERS
                    );

            // Assert
            assertEquals(TWO_PLAYERS, twoPlayersCharacter.getMinPlayers());
            assertEquals(FIVE_PLAYERS, fivePlayersCharacter.getMinPlayers());
        }
    }

    // =========================================================================
    // Row interaction
    // =========================================================================

    /**
     * Tests the interaction between a character card and a card row.
     */
    @Nested
    @DisplayName("Row interaction")
    class RowInteractionTest {

        /**
         * Verifies that {@link Character#addToRow(CardRowInterface)} delegates to
         * {@link CardRowInterface#addCharacterCard(CharacterInterface)} using the
         * character instance itself.
         *
         * <p>Component under test: {@code Character} — row insertion delegation.</p>
         */
        @Test
        @DisplayName("addToRow — delegates to CardRowInterface.addCharacterCard with itself")
        void addToRow_WhenCalled_DelegatesToCardRow() {
            // Arrange
            Character character =
                    new TestCharacter(
                            ADD_TO_ROW_CHARACTER_ID,
                            Era.I,
                            TWO_PLAYERS
                    );
            CardRowInterface row = mock(CardRowInterface.class);

            // Act
            character.addToRow(row);

            // Assert
            verify(row).addCharacterCard(character);
        }

        /**
         * Verifies that {@link Character#removeFromRow(CardRowInterface)} delegates
         * to {@link CardRowInterface#removeCharacterCard(CharacterInterface)} using
         * the character instance itself.
         *
         * <p>Component under test: {@code Character} — row removal delegation.</p>
         */
        @Test
        @DisplayName("removeFromRow — delegates to CardRowInterface.removeCharacterCard with itself")
        void removeFromRow_WhenCalled_DelegatesToCardRow() {
            // Arrange
            Character character =
                    new TestCharacter(
                            REMOVE_FROM_ROW_CHARACTER_ID,
                            Era.II,
                            REMOVE_FROM_ROW_MIN_PLAYERS
                    );
            CardRowInterface row = mock(CardRowInterface.class);

            // Act
            character.removeFromRow(row);

            // Assert
            verify(row).removeCharacterCard(character);
        }
    }
}