package it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PrestigeBonusTest {

    @Mock private PlayerInterface player;

    private PrestigeBonus prestigeBonus;

    private static final Era ERA = Era.values()[0];
    private static final int BUILDING_ID = 1;
    private static final int FOOD_COST = 2;
    private static final int PP = 5;
    private static final int PRESTIGE_BONUS = 25;

    @BeforeEach
    void setUp() {
        prestigeBonus = new PrestigeBonus(ERA, BUILDING_ID, FOOD_COST, PP);
    }

    @Test
    @DisplayName("onEndGame_WhenCalled_AddsTwentyFivePrestigePoints")
    void onEndGame_WhenCalled_AddsTwentyFivePrestigePoints() {
        // Act
        prestigeBonus.onEndGame(player);

        // Assert
        verify(player).addPP(PRESTIGE_BONUS);
    }
}