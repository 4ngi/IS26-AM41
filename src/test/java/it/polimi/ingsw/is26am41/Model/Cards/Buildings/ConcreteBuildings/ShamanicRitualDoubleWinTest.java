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

/**
 * Unit tests for {@link ShamanicRitualDoubleWin}.
 */
@ExtendWith(MockitoExtension.class)
class ShamanicRitualDoubleWinTest {

    /** Mocked player receiving the building effect. */
    @Mock
    private PlayerInterface player;

    /** Mocked tribe associated with the player. */
    @Mock
    private MyTribeInterface tribe;

    /** System under test. */
    private ShamanicRitualDoubleWin shamanicRitualDoubleWin;

    /** Era assigned to the building. */
    private static final Era ERA = Era.values()[0];

    /** Identifier assigned to the building. */
    private static final int BUILDING_ID = 1;

    /** Food cost assigned to the building. */
    private static final int FOOD_COST = 2;

    /** Prestige-point value assigned to the building. */
    private static final int PP = 5;

    /**
     * Creates a new building instance before each test.
     */
    @BeforeEach
    void setUp() {
        shamanicRitualDoubleWin =
                new ShamanicRitualDoubleWin(ERA, BUILDING_ID, FOOD_COST, PP);
    }

    /**
     * Verifies that acquiring the building enables the Shaman double-win effect.
     */
    @Test
    @DisplayName("onAdditionToTribe_WhenCalled_AddsShamanDoubleWinValueToTribe")
    void onAdditionToTribe_WhenCalled_AddsShamanDoubleWinValueToTribe() {
        /** Configures the player tribe. */
        when(player.getTribe()).thenReturn(tribe);

        /** Applies the building acquisition effect. */
        shamanicRitualDoubleWin.onAdditionToTribe(player);

        /** Verifies that the correct contextual value is stored. */
        verify(tribe).addAddedValue(MyTribe.AddedValue.SHAMAN_DOUBLE_WIN);
    }
}