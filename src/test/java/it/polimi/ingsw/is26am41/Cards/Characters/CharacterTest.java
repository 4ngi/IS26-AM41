package it.polimi.ingsw.is26am41.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.Builder;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.Character;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class CharacterTest {

    private Character character;
    private CardRowInterface cardRow;

    @BeforeEach
    void setUp() {
        character = new Builder(7, Era.I, 2, 3, 2);
        cardRow = mock(CardRowInterface.class);
    }

    @Test
    void addToRowShouldAddThisCharacterCardToCardRow() {
        character.addToRow(cardRow);

        verify(cardRow, times(1)).addCharacterCard(character);
    }

    @Test
    void removeFromRowShouldRemoveThisCharacterCardFromCardRow() {
        character.removeFromRow(cardRow);

        verify(cardRow, times(1)).removeCharacterCard(character);
    }

    @Test
    void addToRowShouldNotCallOtherMethodsOnCardRow() {
        character.addToRow(cardRow);

        verify(cardRow).addCharacterCard(character);
        verifyNoMoreInteractions(cardRow);
    }

    @Test
    void removeFromRowShouldNotCallOtherMethodsOnCardRow() {
        character.removeFromRow(cardRow);

        verify(cardRow).removeCharacterCard(character);
        verifyNoMoreInteractions(cardRow);
    }
}