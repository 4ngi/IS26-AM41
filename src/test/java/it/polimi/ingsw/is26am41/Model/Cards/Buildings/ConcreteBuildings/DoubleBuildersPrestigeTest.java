package it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DoubleBuildersPrestigeTest {

    @Mock private PlayerInterface player;
    @Mock private MyTribeInterface tribe;

    private DoubleBuildersPrestige doubleBuildersPrestige;

    private static final Era ERA = Era.values()[0];
    private static final int BUILDING_ID = 1;
    private static final int FOOD_COST = 2;
    private static final int PP = 5;
    private static final int BUILDERS_PP = 14;

    @BeforeEach
    void setUp() {
        doubleBuildersPrestige =
                new DoubleBuildersPrestige(ERA, BUILDING_ID, FOOD_COST, PP);
    }

    @Test
    @DisplayName("onEndGame_WhenPlayerHasBuildersPrestige_AddsSameAmountOfPP")
    void onEndGame_WhenPlayerHasBuildersPrestige_AddsSameAmountOfPP() {
        // Arrange
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getBuildersPP()).thenReturn(BUILDERS_PP);

        // Act
        doubleBuildersPrestige.onEndGame(player);

        // Assert
        verify(player).addPP(BUILDERS_PP);
    }

    @Test
    @DisplayName("onEndGame_WhenPlayerHasNoBuildersPrestige_AddsZeroPP")
    void onEndGame_WhenPlayerHasNoBuildersPrestige_AddsZeroPP() {
        // Arrange
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getBuildersPP()).thenReturn(0);

        // Act
        doubleBuildersPrestige.onEndGame(player);

        // Assert
        verify(player).addPP(0);
    }
}