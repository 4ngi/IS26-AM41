package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BuildingCardTest {

    private BuildingCard buildingCard;
    private PlayerInterface player;
    private MyTribeInterface tribe;
    private CardRowInterface cardRow;

    @BeforeEach
    void setUp() {
        buildingCard = new BuildingCard(5, 8);
        player = mock(PlayerInterface.class);
        tribe = mock(MyTribeInterface.class);
        cardRow = mock(CardRowInterface.class);

        when(player.getTribe()).thenReturn(tribe);
    }

    @Test
    void constructorShouldSetFieldsCorrectly() {
        assertEquals(5, buildingCard.getFoodCost());
        assertEquals(8, buildingCard.getPP());
    }

    @Test
    void addToTribeShouldReturnFalseWhenPlayerCannotAffordDiscountedCost() {
        when(tribe.getBuildersDiscount()).thenReturn(2);
        when(player.canAfford(3)).thenReturn(false);

        boolean result = buildingCard.addToTribe(player);

        assertFalse(result);
        verify(player, never()).addFood(anyInt());
        verify(tribe, never()).addBuilding(any());
    }

    @Test
    void addToTribeShouldReturnTrueWhenPlayerCanAffordDiscountedCost() {
        when(tribe.getBuildersDiscount()).thenReturn(2);
        when(player.canAfford(3)).thenReturn(true);

        boolean result = buildingCard.addToTribe(player);

        assertTrue(result);
        verify(player).addFood(-3);
        verify(tribe).addBuilding(buildingCard);
    }

    @Test
    void addToTribeShouldUseFullFoodCostWhenThereIsNoDiscount() {
        when(tribe.getBuildersDiscount()).thenReturn(0);
        when(player.canAfford(5)).thenReturn(true);

        boolean result = buildingCard.addToTribe(player);

        assertTrue(result);
        verify(player).addFood(-5);
        verify(tribe).addBuilding(buildingCard);
    }

    @Test
    void addToTribeShouldNotAllowDiscountedCostToGoBelowZero() {
        when(tribe.getBuildersDiscount()).thenReturn(10);
        when(player.canAfford(0)).thenReturn(true);

        boolean result = buildingCard.addToTribe(player);

        assertTrue(result);
        verify(player).addFood(0);
        verify(tribe).addBuilding(buildingCard);
    }

    @Test
    void addToTribeShouldAskPlayerForTribe() {
        when(tribe.getBuildersDiscount()).thenReturn(1);
        when(player.canAfford(4)).thenReturn(true);

        buildingCard.addToTribe(player);

        verify(player, atLeastOnce()).getTribe();
    }

    @Test
    void removeFromRowShouldRemoveThisBuildingCardFromCardRow() {
        buildingCard.removeFromRow(cardRow);

        verify(cardRow).removeBuildingCard(buildingCard);
    }

    @Test
    void onCardAddedShouldDoNothingAndNotThrow() {
        Pickable pickable = mock(Pickable.class);

        assertDoesNotThrow(() -> buildingCard.onCardAdded(pickable));
    }

    @Test
    void onEndRoundShouldDoNothingAndNotThrow() {
        assertDoesNotThrow(() -> buildingCard.onEndRound());
    }

    @Test
    void onEndGameShouldDoNothingAndNotThrow() {
        assertDoesNotThrow(() -> buildingCard.onEndGame());
    }

    @Test
    void onEventShouldDoNothingAndNotThrow() {
        assertDoesNotThrow(() -> buildingCard.onEvent());
    }
}