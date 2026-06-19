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
class CavePaintingFoodBonusTest {

    @Mock private PlayerInterface player;
    @Mock private MyTribeInterface tribe;

    private CavePaintingFoodBonus cavePaintingFoodBonus;

    private static final Era ERA = Era.values()[0];
    private static final int BUILDING_ID = 1;
    private static final int FOOD_COST = 2;
    private static final int PP = 5;
    private static final int ARTIST_COUNT = 4;

    @BeforeEach
    void setUp() {
        cavePaintingFoodBonus =
                new CavePaintingFoodBonus(ERA, BUILDING_ID, FOOD_COST, PP);
    }

    @Test
    @DisplayName("onCavePainting_WhenPlayerHasArtists_AddsFoodEqualToArtistCount")
    void onCavePainting_WhenPlayerHasArtists_AddsFoodEqualToArtistCount() {
        // Arrange
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getArtistCount()).thenReturn(ARTIST_COUNT);

        // Act
        cavePaintingFoodBonus.onCavePainting(player);

        // Assert
        verify(player).addFood(ARTIST_COUNT);
    }

    @Test
    @DisplayName("onCavePainting_WhenPlayerHasNoArtists_AddsZeroFood")
    void onCavePainting_WhenPlayerHasNoArtists_AddsZeroFood() {
        // Arrange
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getArtistCount()).thenReturn(0);

        // Act
        cavePaintingFoodBonus.onCavePainting(player);

        // Assert
        verify(player).addFood(0);
    }
}