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
class PrestigeBonusPerCharacterSetTest {

    @Mock private PlayerInterface player;
    @Mock private MyTribeInterface tribe;

    private PrestigeBonusPerCharacterSet prestigeBonusPerCharacterSet;

    private static final Era ERA = Era.values()[0];
    private static final int BUILDING_ID = 1;
    private static final int FOOD_COST = 2;
    private static final int BUILDING_PP = 5;

    private static final int HUNTERS = 4;
    private static final int SHAMANS = 2;
    private static final int ARTISTS = 5;
    private static final int BUILDERS = 3;
    private static final int INVENTORS = 6;
    private static final int GATHERERS = 2;

    private static final int COMPLETED_SETS = 2;
    private static final int PP_PER_SET = 6;
    private static final int EXPECTED_PP = COMPLETED_SETS * PP_PER_SET;

    @BeforeEach
    void setUp() {
        prestigeBonusPerCharacterSet =
                new PrestigeBonusPerCharacterSet(
                        ERA,
                        BUILDING_ID,
                        FOOD_COST,
                        BUILDING_PP
                );
    }

    @Test
    @DisplayName("onEndGame_WhenPlayerHasCompletedCharacterSets_AddsSixPPForEachSet")
    void onEndGame_WhenPlayerHasCompletedCharacterSets_AddsSixPPForEachSet() {
        // Arrange
        when(player.getTribe()).thenReturn(tribe);

        when(tribe.getHunterCount()).thenReturn(HUNTERS);
        when(tribe.getShamanCount()).thenReturn(SHAMANS);
        when(tribe.getArtistCount()).thenReturn(ARTISTS);
        when(tribe.getBuilderCount()).thenReturn(BUILDERS);
        when(tribe.getInventorCount()).thenReturn(INVENTORS);
        when(tribe.getGathererCount()).thenReturn(GATHERERS);

        // Act
        prestigeBonusPerCharacterSet.onEndGame(player);

        // Assert
        verify(player).addPP(EXPECTED_PP);
    }

    @Test
    @DisplayName("onEndGame_WhenAtLeastOneCharacterTypeIsMissing_AddsZeroPP")
    void onEndGame_WhenAtLeastOneCharacterTypeIsMissing_AddsZeroPP() {
        // Arrange
        when(player.getTribe()).thenReturn(tribe);

        when(tribe.getHunterCount()).thenReturn(1);
        when(tribe.getShamanCount()).thenReturn(1);
        when(tribe.getArtistCount()).thenReturn(1);
        when(tribe.getBuilderCount()).thenReturn(0);
        when(tribe.getInventorCount()).thenReturn(1);
        when(tribe.getGathererCount()).thenReturn(1);

        // Act
        prestigeBonusPerCharacterSet.onEndGame(player);

        // Assert
        verify(player).addPP(0);
    }
}