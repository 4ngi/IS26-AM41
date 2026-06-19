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

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FoodBonusPerInventorPairTest {

    @Mock private PlayerInterface player;
    @Mock private MyTribeInterface tribe;

    private FoodBonusPerInventorPair foodBonusPerInventorPair;

    private static final Era ERA = Era.values()[0];
    private static final int BUILDING_ID = 1;
    private static final int FOOD_COST = 2;
    private static final int PP = 5;

    private static final int ICON_INDEX = 0;
    private static final int FOOD_PER_PAIR = 3;

    @BeforeEach
    void setUp() {
        foodBonusPerInventorPair =
                new FoodBonusPerInventorPair(ERA, BUILDING_ID, FOOD_COST, PP);
    }

    @Test
    @DisplayName("onCardAdded_WhenBuildingIsAcquired_DoesNotRewardPairsAlreadyOwned")
    void onCardAdded_WhenBuildingIsAcquired_DoesNotRewardPairsAlreadyOwned() {
        // Arrange
        int[] existingIcons = iconsWithCountAt(ICON_INDEX, 4);
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getInventorIconCounts()).thenReturn(existingIcons);

        // Act
        foodBonusPerInventorPair.onCardAdded(player);

        // Assert
        verify(player, never()).addFood(anyInt());
    }

    @Test
    @DisplayName("onCardAdded_WhenOneNewPairIsCompleted_AddsThreeFood")
    void onCardAdded_WhenOneNewPairIsCompleted_AddsThreeFood() {
        // Arrange
        int[] initialIcons = iconsWithCountAt(ICON_INDEX, 1);
        int[] updatedIcons = iconsWithCountAt(ICON_INDEX, 2);

        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getInventorIconCounts())
                .thenReturn(initialIcons, updatedIcons);

        // First call establishes baseline
        foodBonusPerInventorPair.onCardAdded(player);

        // Act
        foodBonusPerInventorPair.onCardAdded(player);

        // Assert
        verify(player).addFood(FOOD_PER_PAIR);
    }

    @Test
    @DisplayName("onCardAdded_WhenTwoNewPairsAreCompleted_AddsFoodForBothPairs")
    void onCardAdded_WhenTwoNewPairsAreCompleted_AddsFoodForBothPairs() {
        // Arrange
        int[] initialIcons = iconsWithCountAt(ICON_INDEX, 0);
        int[] updatedIcons = iconsWithCountAt(ICON_INDEX, 4);

        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getInventorIconCounts())
                .thenReturn(initialIcons, updatedIcons);

        // First call establishes baseline
        foodBonusPerInventorPair.onCardAdded(player);

        // Act
        foodBonusPerInventorPair.onCardAdded(player);

        // Assert
        verify(player).addFood(FOOD_PER_PAIR * 2);
    }

    @Test
    @DisplayName("onCardAdded_WhenInventorCountIncreasesWithoutCompletingPair_DoesNotAddFood")
    void onCardAdded_WhenInventorCountIncreasesWithoutCompletingPair_DoesNotAddFood() {
        // Arrange
        int[] initialIcons = iconsWithCountAt(ICON_INDEX, 0);
        int[] updatedIcons = iconsWithCountAt(ICON_INDEX, 1);

        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getInventorIconCounts())
                .thenReturn(initialIcons, updatedIcons);

        // First call establishes baseline
        foodBonusPerInventorPair.onCardAdded(player);

        // Act
        foodBonusPerInventorPair.onCardAdded(player);

        // Assert
        verify(player, never()).addFood(anyInt());
    }

    @Test
    @DisplayName("onCardAdded_WhenPairsAreCompletedForDifferentIcons_AddsFoodForEachIcon")
    void onCardAdded_WhenPairsAreCompletedForDifferentIcons_AddsFoodForEachIcon() {
        // Arrange
        int[] initialIcons = new int[10];
        int[] updatedIcons = new int[10];

        updatedIcons[0] = 2;
        updatedIcons[4] = 2;

        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getInventorIconCounts())
                .thenReturn(initialIcons, updatedIcons);

        // First call establishes baseline
        foodBonusPerInventorPair.onCardAdded(player);

        // Act
        foodBonusPerInventorPair.onCardAdded(player);

        // Assert
        verify(player, times(2)).addFood(FOOD_PER_PAIR);
    }

    private int[] iconsWithCountAt(int index, int count) {
        int[] icons = new int[10];
        icons[index] = count;
        return icons;
    }
}