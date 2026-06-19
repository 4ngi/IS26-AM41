package it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings;

import it.polimi.ingsw.is26am41.Model.Enums.CharacterType;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PrestigeBonusPerCharacterTest {

    @Mock private PlayerInterface player;
    @Mock private MyTribeInterface tribe;

    private PrestigeBonusPerCharacter prestigeBonusPerCharacter;

    private static final Era ERA = Era.values()[0];
    private static final int BUILDING_ID = 1;
    private static final int FOOD_COST = 2;
    private static final int BUILDING_PP = 5;

    private static final CharacterType CHARACTER = CharacterType.HUNTER;
    private static final int BONUS_PP_PER_CHARACTER = 4;
    private static final int CHARACTER_COUNT = 3;
    private static final int EXPECTED_BONUS =
            CHARACTER_COUNT * BONUS_PP_PER_CHARACTER;

    @BeforeEach
    void setUp() {
        prestigeBonusPerCharacter = new PrestigeBonusPerCharacter(
                ERA,
                BUILDING_ID,
                FOOD_COST,
                BUILDING_PP,
                CHARACTER,
                BONUS_PP_PER_CHARACTER
        );
    }

    @Test
    @DisplayName("onEndGame_WhenPlayerHasMatchingCharacters_AddsCorrectPrestigePoints")
    void onEndGame_WhenPlayerHasMatchingCharacters_AddsCorrectPrestigePoints() {
        // Arrange
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getCountByType(CHARACTER)).thenReturn(CHARACTER_COUNT);

        // Act
        prestigeBonusPerCharacter.onEndGame(player);

        // Assert
        verify(player).addPP(EXPECTED_BONUS);
    }

    @Test
    @DisplayName("onEndGame_WhenPlayerHasNoMatchingCharacters_DoesNotAddPrestigePoints")
    void onEndGame_WhenPlayerHasNoMatchingCharacters_DoesNotAddPrestigePoints() {
        // Arrange
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getCountByType(CHARACTER)).thenReturn(0);

        // Act
        prestigeBonusPerCharacter.onEndGame(player);

        // Assert
        verify(player, never()).addPP(0);
    }
}