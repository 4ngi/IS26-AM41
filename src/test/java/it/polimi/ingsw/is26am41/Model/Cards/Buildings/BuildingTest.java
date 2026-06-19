package it.polimi.ingsw.is26am41.Model.Cards.Buildings;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the abstract {@link Building} class.
 */
@ExtendWith(MockitoExtension.class)
class BuildingTest {

    /** Mocked player attempting to acquire the building. */
    @Mock
    private PlayerInterface player;

    /** Mocked tribe associated with the player. */
    @Mock
    private MyTribeInterface tribe;

    /** Mocked row containing the building card. */
    @Mock
    private CardRowInterface cardRow;

    /** Concrete test implementation of the abstract building class. */
    private TestBuilding building;

    /** Era assigned to the building. */
    private static final Era ERA = Era.values()[0];

    /** Identifier assigned to the building. */
    private static final int BUILDING_ID = 7;

    /** Food cost assigned to the building. */
    private static final int FOOD_COST = 6;

    /** Prestige-point value assigned to the building. */
    private static final int PP = 4;

    /** Discount applied by the player's builders. */
    private static final int BUILDERS_DISCOUNT = 2;

    /** Food amount sufficient to purchase the discounted building. */
    private static final int SUFFICIENT_FOOD = 4;

    /** Food amount insufficient to purchase the building. */
    private static final int INSUFFICIENT_FOOD = 5;

    /**
     * Creates a fresh concrete building before each test.
     */
    @BeforeEach
    void setUp() {
        building = new TestBuilding(ERA, BUILDING_ID, FOOD_COST, PP);
    }

    /**
     * Verifies that the constructor correctly initializes all building fields.
     */
    @Test
    @DisplayName("constructor_WhenCreated_InitializesAllBuildingProperties")
    void constructor_WhenCreated_InitializesAllBuildingProperties() {
        assertEquals(FOOD_COST, building.getFoodCost());
        assertEquals(PP, building.getPP());
        assertEquals(ERA, building.getEra());
        assertEquals(BUILDING_ID, building.getId());
    }

    /**
     * Verifies that an affordable building is paid for, added to the tribe,
     * and triggers its acquisition effect.
     */
    @Test
    @DisplayName("addToTribe_WhenPlayerCanAffordBuilding_PaysAddsBuildingAndTriggersEffect")
    void addToTribe_WhenPlayerCanAffordBuilding_PaysAddsBuildingAndTriggersEffect() {
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getBuildersDiscount()).thenReturn(BUILDERS_DISCOUNT);
        when(player.getFood()).thenReturn(SUFFICIENT_FOOD);

        assertDoesNotThrow(() -> building.addToTribe(player));

        verify(player).addFood(-SUFFICIENT_FOOD);
        verify(tribe).addBuilding(building);
        assertTrue(building.wasAdditionEffectTriggered());
        assertSame(player, building.getPlayerReceivingEffect());
    }

    /**
     * Verifies that a discount greater than the building cost reduces the
     * final cost to zero rather than producing a negative cost.
     */
    @Test
    @DisplayName("addToTribe_WhenDiscountExceedsCost_ChargesZeroFood")
    void addToTribe_WhenDiscountExceedsCost_ChargesZeroFood() {
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getBuildersDiscount()).thenReturn(FOOD_COST + 1);
        when(player.getFood()).thenReturn(0);

        assertDoesNotThrow(() -> building.addToTribe(player));

        verify(player).addFood(0);
        verify(tribe).addBuilding(building);
        assertTrue(building.wasAdditionEffectTriggered());
    }

    /**
     * Verifies that an unaffordable building throws a {@link PickCardException}
     * without changing the player's food or tribe.
     */
    @Test
    @DisplayName("addToTribe_WhenPlayerCannotAffordBuilding_ThrowsPickCardException")
    void addToTribe_WhenPlayerCannotAffordBuilding_ThrowsPickCardException() {
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getBuildersDiscount()).thenReturn(0);
        when(player.getFood()).thenReturn(INSUFFICIENT_FOOD);

        assertThrows(
                PickCardException.class,
                () -> building.addToTribe(player)
        );

        verify(player, never()).addFood(-FOOD_COST);
        verify(tribe, never()).addBuilding(building);
        assertFalse(building.wasAdditionEffectTriggered());
    }

    /**
     * Verifies that removing the building from a row delegates to the row.
     */
    @Test
    @DisplayName("removeFromRow_WhenCalled_RemovesThisBuildingFromRow")
    void removeFromRow_WhenCalled_RemovesThisBuildingFromRow() {
        building.removeFromRow(cardRow);

        verify(cardRow).removeBuildingCard(building);
    }

    /**
     * Concrete test-only implementation used to instantiate the abstract class.
     */
    private static class TestBuilding extends Building {

        /** Whether the acquisition effect has been invoked. */
        private boolean additionEffectTriggered;

        /** Player passed to the acquisition effect. */
        private PlayerInterface playerReceivingEffect;

        /**
         * Creates the test building.
         *
         * @param era era assigned to the building
         * @param id unique building identifier
         * @param foodCost food required to acquire the building
         * @param pp prestige-point value of the building
         */
        TestBuilding(Era era, int id, int foodCost, int pp) {
            super(era, id, foodCost, pp);
        }

        /**
         * Records that the building acquisition effect has been triggered.
         *
         * @param player player acquiring the building
         */
        @Override
        public void onAdditionToTribe(PlayerInterface player) {
            additionEffectTriggered = true;
            playerReceivingEffect = player;
        }

        /**
         * Returns whether the acquisition effect was triggered.
         *
         * @return {@code true} when the effect was triggered
         */
        boolean wasAdditionEffectTriggered() {
            return additionEffectTriggered;
        }

        /**
         * Returns the player that received the acquisition effect.
         *
         * @return player passed to the acquisition effect
         */
        PlayerInterface getPlayerReceivingEffect() {
            return playerReceivingEffect;
        }
    }
}