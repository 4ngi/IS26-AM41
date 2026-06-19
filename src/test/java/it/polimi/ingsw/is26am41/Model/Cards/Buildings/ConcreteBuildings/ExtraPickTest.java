package it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribe;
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
class ExtraPickTest {

    @Mock private PlayerInterface player;
    @Mock private MyTribeInterface tribe;

    private ExtraPick extraPick;

    private static final Era ERA = Era.values()[0];
    private static final int BUILDING_ID = 1;
    private static final int FOOD_COST = 2;
    private static final int PP = 5;

    @BeforeEach
    void setUp() {
        extraPick = new ExtraPick(ERA, BUILDING_ID, FOOD_COST, PP);
    }

    @Test
    @DisplayName("onEndRound_WhenCalled_AddsExtraPickAddedValueToTribe")
    void onEndRound_WhenCalled_AddsExtraPickAddedValueToTribe() {
        // Arrange
        when(player.getTribe()).thenReturn(tribe);

        // Act
        extraPick.onEndRound(player);

        // Assert
        verify(tribe).addAddedValue(MyTribe.AddedValue.EXTRA_PICK);
    }
}