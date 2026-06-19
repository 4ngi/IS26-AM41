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
class HuntFoodAndPrestigeBonusTest {

    @Mock private PlayerInterface player;
    @Mock private MyTribeInterface tribe;

    private HuntFoodAndPrestigeBonus huntFoodAndPrestigeBonus;

    private static final Era ERA = Era.values()[0];
    private static final int BUILDING_ID = 1;
    private static final int FOOD_COST = 2;
    private static final int PP = 5;
    private static final int HUNTER_COUNT = 4;

    @BeforeEach
    void setUp() {
        huntFoodAndPrestigeBonus =
                new HuntFoodAndPrestigeBonus(ERA, BUILDING_ID, FOOD_COST, PP);
    }

    @Test
    @DisplayName("onHunt_WhenPlayerHasHunters_AddsFoodAndPPEqualToHunterCount")
    void onHunt_WhenPlayerHasHunters_AddsFoodAndPPEqualToHunterCount() {
        // Arrange
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getHunterCount()).thenReturn(HUNTER_COUNT);

        // Act
        huntFoodAndPrestigeBonus.onHunt(player);

        // Assert
        verify(player).addFood(HUNTER_COUNT);
        verify(player).addPP(HUNTER_COUNT);
    }

    @Test
    @DisplayName("onHunt_WhenPlayerHasNoHunters_AddsZeroFoodAndPP")
    void onHunt_WhenPlayerHasNoHunters_AddsZeroFoodAndPP() {
        // Arrange
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getHunterCount()).thenReturn(0);

        // Act
        huntFoodAndPrestigeBonus.onHunt(player);

        // Assert
        verify(player).addFood(0);
        verify(player).addPP(0);
    }
}