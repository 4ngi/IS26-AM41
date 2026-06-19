package it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings;

import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link TurnOrderTileFoodBonus}.
 */
@ExtendWith(MockitoExtension.class)
class TurnOrderTileFoodBonusTest {

    /** Mocked player affected by the building effect. */
    @Mock
    private PlayerInterface player;

    /** Mocked tribe owned by the player. */
    @Mock
    private MyTribeInterface tribe;

    /** Mocked turn-order slot occupied by the player. */
    @Mock
    private TurnOrderSlotInterface slot;

    /** System under test. */
    private TurnOrderTileFoodBonus turnOrderTileFoodBonus;

    /** Era assigned to the building. */
    private static final Era ERA = Era.values()[0];

    /** Identifier assigned to the building. */
    private static final int BUILDING_ID = 1;

    /** Food cost assigned to the building. */
    private static final int FOOD_COST = 2;

    /** Prestige-point value assigned to the building. */
    private static final int PP = 5;

    /** Positive food bonus provided by the slot. */
    private static final int POSITIVE_HAM = 2;

    /** Non-positive food bonus provided by the slot. */
    private static final int NON_POSITIVE_HAM = 0;

    /**
     * Creates a fresh building instance before each test.
     */
    @BeforeEach
    void setUp() {
        turnOrderTileFoodBonus =
                new TurnOrderTileFoodBonus(ERA, BUILDING_ID, FOOD_COST, PP);
    }

    /**
     * Verifies that a player receives one additional food when their current
     * turn-order slot provides a positive food bonus.
     */
    @Test
    @DisplayName("onEndRound_WhenCurrentSlotHasPositiveHam_AddsOneFood")
    void onEndRound_WhenCurrentSlotHasPositiveHam_AddsOneFood() {
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getCurrentSlot()).thenReturn(slot);
        when(slot.getHam()).thenReturn(POSITIVE_HAM);

        turnOrderTileFoodBonus.onEndRound(player);

        verify(player).addFood(1);
    }

    /**
     * Verifies that no additional food is granted when the current slot does
     * not provide a positive food bonus.
     */
    @Test
    @DisplayName("onEndRound_WhenCurrentSlotHasNoPositiveHam_DoesNotAddFood")
    void onEndRound_WhenCurrentSlotHasNoPositiveHam_DoesNotAddFood() {
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getCurrentSlot()).thenReturn(slot);
        when(slot.getHam()).thenReturn(NON_POSITIVE_HAM);

        turnOrderTileFoodBonus.onEndRound(player);

        verify(player, never()).addFood(1);
    }

    /**
     * Verifies that the building throws an exception when the player is not
     * currently assigned to any turn-order slot.
     */
    @Test
    @DisplayName("onEndRound_WhenPlayerHasNoCurrentSlot_ThrowsIllegalStateException")
    void onEndRound_WhenPlayerHasNoCurrentSlot_ThrowsIllegalStateException() {
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getCurrentSlot()).thenReturn(null);

        assertThrows(
                IllegalStateException.class,
                () -> turnOrderTileFoodBonus.onEndRound(player)
        );
    }
}