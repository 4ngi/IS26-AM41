package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class CharacterTest {

    private static class TestCharacter extends Character {

        TestCharacter(int id, Era era, int minPlayers) {
            super(id, era, minPlayers);
        }

        @Override
        public void addToTribe(PlayerInterface playerInterface) {
            // Intentionally empty: this test class is used only to verify common Character behavior.
        }
    }

    @Nested
    @DisplayName("Common character state")
    class CommonStateTest {

        @Test
        @DisplayName("Constructor initializes id, era and minPlayers")
        void constructorInitializesCommonCharacterState() {
            Character character = new TestCharacter(10, Era.I, 3);

            assertEquals(10, character.getId());
            assertEquals(Era.I, character.getEra());
            assertEquals(3, character.getMinPlayers());
        }

        @Test
        @DisplayName("Different minPlayers values are preserved")
        void differentMinPlayersValuesArePreserved() {
            Character twoPlayersCharacter = new TestCharacter(1, Era.II, 2);
            Character fivePlayersCharacter = new TestCharacter(2, Era.III, 5);

            assertEquals(2, twoPlayersCharacter.getMinPlayers());
            assertEquals(5, fivePlayersCharacter.getMinPlayers());
        }
    }

    @Nested
    @DisplayName("Row interaction")
    class RowInteractionTest {

        @Test
        @DisplayName("addToRow delegates to CardRowInterface.addCharacterCard with itself")
        void addToRowDelegatesToCardRow() {
            Character character = new TestCharacter(20, Era.I, 2);
            CardRowInterface row = mock(CardRowInterface.class);

            character.addToRow(row);

            verify(row).addCharacterCard(character);
        }

        @Test
        @DisplayName("removeFromRow delegates to CardRowInterface.removeCharacterCard with itself")
        void removeFromRowDelegatesToCardRow() {
            Character character = new TestCharacter(30, Era.II, 4);
            CardRowInterface row = mock(CardRowInterface.class);

            character.removeFromRow(row);

            verify(row).removeCharacterCard(character);
        }
    }
}