package it.polimi.ingsw.is26am41.Cards.Characters;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Cards.Era;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class CharacterCardTest {

    private CharacterCard characterCard;
    private CardRowInterface cardRow;

    @BeforeEach
    void setUp() {
        characterCard = new BuilderCard(7, Era.FIRST, 2, 3, 2);
        cardRow = mock(CardRowInterface.class);
    }

    @Test
    void getCharacterTypeShouldReturnCorrectType() {
        assertEquals(CharacterType.BUILDER, characterCard.getCharacterType());
    }

    @Test
    void addToRowShouldAddThisCharacterCardToCardRow() {
        characterCard.addToRow(cardRow);

        verify(cardRow, times(1)).addCharacterCard(characterCard);
    }

    @Test
    void removeFromRowShouldRemoveThisCharacterCardFromCardRow() {
        characterCard.removeFromRow(cardRow);

        verify(cardRow, times(1)).removeCharacterCard(characterCard);
    }

    @Test
    void addToRowShouldNotCallOtherMethodsOnCardRow() {
        characterCard.addToRow(cardRow);

        verify(cardRow).addCharacterCard(characterCard);
        verifyNoMoreInteractions(cardRow);
    }

    @Test
    void removeFromRowShouldNotCallOtherMethodsOnCardRow() {
        characterCard.removeFromRow(cardRow);

        verify(cardRow).removeCharacterCard(characterCard);
        verifyNoMoreInteractions(cardRow);
    }
}