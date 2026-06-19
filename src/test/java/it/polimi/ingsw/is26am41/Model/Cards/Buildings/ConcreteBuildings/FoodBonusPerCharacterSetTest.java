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

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FoodBonusPerCharacterSetTest {

    @Mock private PlayerInterface player;
    @Mock private MyTribeInterface tribe;

    private FoodBonusPerCharacterSet foodBonusPerCharacterSet;

    private static final Era ERA = Era.values()[0];
    private static final int BUILDING_ID = 1;
    private static final int FOOD_COST = 2;
    private static final int PP = 5;

    private static final int INITIAL_SET_COUNT = 1;
    private static final int NEW_SET_COUNT = 3;
    private static final int FOOD_PER_SET = 5;
    private static final int EXPECTED_FOOD_BONUS =
            FOOD_PER_SET * (NEW_SET_COUNT - INITIAL_SET_COUNT);

    @BeforeEach
    void setUp() {
        foodBonusPerCharacterSet =
                new FoodBonusPerCharacterSet(ERA, BUILDING_ID, FOOD_COST, PP);
    }

    @Test
    @DisplayName("onCardAdded_WhenBuildingIsFirstAcquired_DoesNotRewardAlreadyCompletedSets")
    void onCardAdded_WhenBuildingIsFirstAcquired_DoesNotRewardAlreadyCompletedSets() {
        // Arrange
        stubAllCharacterCounts(INITIAL_SET_COUNT);

        // Act
        foodBonusPerCharacterSet.onCardAdded(player);

        // Assert
        verify(player, never()).addFood(anyInt());
    }

    @Test
    @DisplayName("onCardAdded_WhenNewCharacterSetsAreCompleted_AddsFoodForEachNewSet")
    void onCardAdded_WhenNewCharacterSetsAreCompleted_AddsFoodForEachNewSet() {
        // Arrange
        stubCharacterCountsForTwoCalls(INITIAL_SET_COUNT, NEW_SET_COUNT);

        // First call establishes the baseline at acquisition time
        foodBonusPerCharacterSet.onCardAdded(player);

        // Act
        foodBonusPerCharacterSet.onCardAdded(player);

        // Assert
        verify(player).addFood(EXPECTED_FOOD_BONUS);
    }

    @Test
    @DisplayName("onCardAdded_WhenMinimumCharacterCountDoesNotIncrease_DoesNotAddFood")
    void onCardAdded_WhenMinimumCharacterCountDoesNotIncrease_DoesNotAddFood() {
        // Arrange
        when(player.getTribe()).thenReturn(tribe);

        /*
         * First call: all types have one card → baseline madeSets = 1.
         * Second call: hunter rises to 2 but all other types remain at 1.
         * Minimum remains 1, therefore no complete new set exists.
         */
        when(tribe.getHunterCount()).thenReturn(1, 2);
        when(tribe.getShamanCount()).thenReturn(1, 1);
        when(tribe.getArtistCount()).thenReturn(1, 1);
        when(tribe.getBuilderCount()).thenReturn(1, 1);
        when(tribe.getInventorCount()).thenReturn(1, 1);
        when(tribe.getGathererCount()).thenReturn(1, 1);

        // First call establishes the baseline
        foodBonusPerCharacterSet.onCardAdded(player);

        // Act
        foodBonusPerCharacterSet.onCardAdded(player);

        // Assert
        verify(player, never()).addFood(anyInt());
    }

    private void stubAllCharacterCounts(int count) {
        when(player.getTribe()).thenReturn(tribe);

        when(tribe.getHunterCount()).thenReturn(count);
        when(tribe.getShamanCount()).thenReturn(count);
        when(tribe.getArtistCount()).thenReturn(count);
        when(tribe.getBuilderCount()).thenReturn(count);
        when(tribe.getInventorCount()).thenReturn(count);
        when(tribe.getGathererCount()).thenReturn(count);
    }

    private void stubCharacterCountsForTwoCalls(int initialCount, int updatedCount) {
        when(player.getTribe()).thenReturn(tribe);

        when(tribe.getHunterCount()).thenReturn(initialCount, updatedCount);
        when(tribe.getShamanCount()).thenReturn(initialCount, updatedCount);
        when(tribe.getArtistCount()).thenReturn(initialCount, updatedCount);
        when(tribe.getBuilderCount()).thenReturn(initialCount, updatedCount);
        when(tribe.getInventorCount()).thenReturn(initialCount, updatedCount);
        when(tribe.getGathererCount()).thenReturn(initialCount, updatedCount);
    }
}