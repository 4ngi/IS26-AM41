package it.polimi.ingsw.is26am41.Model.Player;

import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Enums.CharacterType;
import it.polimi.ingsw.is26am41.Model.Enums.InventorIconType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MyTribeTest {

    // ================================================================ mocks

    @Mock private BuildingInterface firstBuilding;
    @Mock private BuildingInterface secondBuilding;
    @Mock private TurnOrderSlotInterface slot;

    // ================================================================= SUT

    private MyTribe myTribe;

    // ======================================================= constants

    private static final int INITIAL_VALUE = 0;

    private static final int SHAMAN_STARS = 3;
    private static final int BUILDERS_DISCOUNT = 2;
    private static final int BUILDERS_PP = 7;
    private static final int SUSTENANCE_DISCOUNT = 4;

    private static final int FIRST_BUILDING_PP = 11;
    private static final int SECOND_BUILDING_PP = 4;

    private static final int EXPECTED_GATHERER_DISCOUNT = 3;
    private static final int EXPECTED_ARTIST_PP = 20;
    private static final int EXPECTED_INVENTOR_PP = 6;
    private static final int EXPECTED_FINAL_PP = 48;

    // ================================================================= setup

    @BeforeEach
    void setUp() {
        myTribe = new MyTribe();
    }

    // ===================================================== initial state

    @Test
    @DisplayName("constructor_WhenCreated_InitializesAllCountersToZero")
    void constructor_WhenCreated_InitializesAllCountersToZero() {
        assertEquals(INITIAL_VALUE, myTribe.getTotCount());
        assertEquals(INITIAL_VALUE, myTribe.getHunterCount());
        assertEquals(INITIAL_VALUE, myTribe.getArtistCount());
        assertEquals(INITIAL_VALUE, myTribe.getInventorCount());
        assertEquals(INITIAL_VALUE, myTribe.getShamanCount());
        assertEquals(INITIAL_VALUE, myTribe.getGathererCount());
        assertEquals(INITIAL_VALUE, myTribe.getBuilderCount());
        assertEquals(INITIAL_VALUE, myTribe.getShamanStars());
        assertEquals(INITIAL_VALUE, myTribe.getGatherersDiscount());
        assertEquals(INITIAL_VALUE, myTribe.getBuildersDiscount());
        assertEquals(INITIAL_VALUE, myTribe.getBuildersPP());
        assertEquals(INITIAL_VALUE, myTribe.getSusDiscount());
        assertTrue(myTribe.getBuildings().isEmpty());
        assertNull(myTribe.getCurrentSlot());
    }

    // ========================================================= characters

    @Test
    @DisplayName("incrementTotCount_WhenCalled_IncrementsTotCount")
    void incrementTotCount_WhenCalled_IncrementsTotCount() {
        myTribe.incrementTotCount();

        assertEquals(1, myTribe.getTotCount());
    }

    @Test
    @DisplayName("incrementHunterCount_WhenCalled_IncrementsHunterCount")
    void incrementHunterCount_WhenCalled_IncrementsHunterCount() {
        myTribe.incrementHunterCount();

        assertEquals(1, myTribe.getHunterCount());
        assertEquals(1, myTribe.getCountByType(CharacterType.HUNTER));
    }

    @Test
    @DisplayName("incrementArtistCount_WhenCalled_IncrementsArtistCount")
    void incrementArtistCount_WhenCalled_IncrementsArtistCount() {
        myTribe.incrementArtistCount();

        assertEquals(1, myTribe.getArtistCount());
        assertEquals(1, myTribe.getCountByType(CharacterType.ARTIST));
    }

    @Test
    @DisplayName("incrementShamanCount_WhenCalled_IncrementsShamanCount")
    void incrementShamanCount_WhenCalled_IncrementsShamanCount() {
        myTribe.incrementShamanCount();

        assertEquals(1, myTribe.getShamanCount());
        assertEquals(1, myTribe.getCountByType(CharacterType.SHAMAN));
    }

    @Test
    @DisplayName("incrementGathererCount_WhenCalled_IncrementsCountAndDiscount")
    void incrementGathererCount_WhenCalled_IncrementsCountAndDiscount() {
        myTribe.incrementGathererCount();

        assertEquals(1, myTribe.getGathererCount());
        assertEquals(EXPECTED_GATHERER_DISCOUNT, myTribe.getGatherersDiscount());
    }

    @Test
    @DisplayName("incrementBuilderCount_WhenCalled_IncrementsBuilderCount")
    void incrementBuilderCount_WhenCalled_IncrementsBuilderCount() {
        myTribe.incrementBuilderCount();

        assertEquals(1, myTribe.getBuilderCount());
        assertEquals(1, myTribe.getCountByType(CharacterType.BUILDER));
    }

    // =========================================================== inventors

    @Test
    @DisplayName("addInventorIcon_WhenSameIconAddedTwice_IncrementsInventorCountButNotDistinctIcons")
    void addInventorIcon_WhenSameIconAddedTwice_IncrementsInventorCountButNotDistinctIcons() {
        InventorIconType icon = InventorIconType.values()[0];

        myTribe.addInventorIcon(icon);
        myTribe.addInventorIcon(icon);

        assertEquals(2, myTribe.getInventorCount());
        assertEquals(1, myTribe.getDistinctInventorIconCount());
        assertEquals(2, myTribe.getInventorIconCounts()[icon.getId()]);
    }

    @Test
    @DisplayName("addInventorIcon_WhenDifferentIconsAdded_IncrementsDistinctIconCount")
    void addInventorIcon_WhenDifferentIconsAdded_IncrementsDistinctIconCount() {
        InventorIconType firstIcon = InventorIconType.values()[0];
        InventorIconType secondIcon = InventorIconType.values()[1];

        myTribe.addInventorIcon(firstIcon);
        myTribe.addInventorIcon(secondIcon);

        assertEquals(2, myTribe.getInventorCount());
        assertEquals(2, myTribe.getDistinctInventorIconCount());
    }

    // =========================================================== bonuses

    @Test
    @DisplayName("addShamanStars_WhenCalled_AccumulatesStars")
    void addShamanStars_WhenCalled_AccumulatesStars() {
        myTribe.addShamanStars(SHAMAN_STARS);
        myTribe.addShamanStars(SHAMAN_STARS);

        assertEquals(SHAMAN_STARS * 2, myTribe.getShamanStars());
    }

    @Test
    @DisplayName("addBuildersDiscount_WhenCalled_AccumulatesDiscount")
    void addBuildersDiscount_WhenCalled_AccumulatesDiscount() {
        myTribe.addBuildersDiscount(BUILDERS_DISCOUNT);
        myTribe.addBuildersDiscount(BUILDERS_DISCOUNT);

        assertEquals(BUILDERS_DISCOUNT * 2, myTribe.getBuildersDiscount());
    }

    @Test
    @DisplayName("addBuildersPP_WhenCalled_AccumulatesPrestigePoints")
    void addBuildersPP_WhenCalled_AccumulatesPrestigePoints() {
        myTribe.addBuildersPP(BUILDERS_PP);
        myTribe.addBuildersPP(BUILDERS_PP);

        assertEquals(BUILDERS_PP * 2, myTribe.getBuildersPP());
    }

    // ========================================================== buildings

    @Test
    @DisplayName("addBuilding_WhenCalled_AddsBuildingToTribe")
    void addBuilding_WhenCalled_AddsBuildingToTribe() {
        myTribe.addBuilding(firstBuilding);

        assertEquals(1, myTribe.getBuildings().size());
        assertSame(firstBuilding, myTribe.getBuildings().getFirst());
    }

    @Test
    @DisplayName("getBuildings_WhenReturnedListIsModified_DoesNotModifyInternalBuildings")
    void getBuildings_WhenReturnedListIsModified_DoesNotModifyInternalBuildings() {
        myTribe.addBuilding(firstBuilding);

        ArrayList<BuildingInterface> returnedBuildings = myTribe.getBuildings();
        returnedBuildings.clear();

        assertEquals(1, myTribe.getBuildings().size());
    }

    @Test
    @DisplayName("getBuildingsPP_WhenBuildingsPresent_ReturnsSumOfTheirPrestigePoints")
    void getBuildingsPP_WhenBuildingsPresent_ReturnsSumOfTheirPrestigePoints() {
        when(firstBuilding.getPP()).thenReturn(FIRST_BUILDING_PP);
        when(secondBuilding.getPP()).thenReturn(SECOND_BUILDING_PP);

        myTribe.addBuilding(firstBuilding);
        myTribe.addBuilding(secondBuilding);

        assertEquals(FIRST_BUILDING_PP + SECOND_BUILDING_PP, myTribe.getBuildingsPP());
    }

    // ============================================================ final PP

    @Test
    @DisplayName("getFinalPP_WhenTribeHasCharactersAndBuildings_ReturnsCorrectFinalScore")
    void getFinalPP_WhenTribeHasCharactersAndBuildings_ReturnsCorrectFinalScore() {
        InventorIconType firstIcon = InventorIconType.values()[0];
        InventorIconType secondIcon = InventorIconType.values()[1];

        when(firstBuilding.getPP()).thenReturn(FIRST_BUILDING_PP);
        when(secondBuilding.getPP()).thenReturn(SECOND_BUILDING_PP);

        myTribe.addBuildersPP(BUILDERS_PP);

        myTribe.addInventorIcon(firstIcon);
        myTribe.addInventorIcon(firstIcon);
        myTribe.addInventorIcon(secondIcon);

        myTribe.incrementArtistCount();
        myTribe.incrementArtistCount();
        myTribe.incrementArtistCount();
        myTribe.incrementArtistCount();
        myTribe.incrementArtistCount();

        myTribe.addBuilding(firstBuilding);
        myTribe.addBuilding(secondBuilding);

        /*
         * buildersPP = 7
         * inventorPP = 3 inventors * 2 distinct icons = 6
         * artistPP = (5 / 2) * 10 = 20
         * buildingsPP = 11 + 4 = 15
         * total = 48
         */
        assertEquals(EXPECTED_FINAL_PP, myTribe.getFinalPP());
    }

    @Test
    @DisplayName("getFinalPP_WhenArtistCountIsOdd_IgnoresUnpairedArtist")
    void getFinalPP_WhenArtistCountIsOdd_IgnoresUnpairedArtist() {
        myTribe.incrementArtistCount();
        myTribe.incrementArtistCount();
        myTribe.incrementArtistCount();

        assertEquals(10, myTribe.getFinalPP());
    }

    // ================================================= building context

    @Test
    @DisplayName("addAddedValue_WhenCalled_StoresAddedValue")
    void addAddedValue_WhenCalled_StoresAddedValue() {
        MyTribe.AddedValue addedValue = MyTribe.AddedValue.EXTRA_PICK;

        myTribe.addAddedValue(addedValue);

        assertTrue(myTribe.hasAddedValue(addedValue));
    }

    @Test
    @DisplayName("hasAddedValue_WhenValueWasNotAdded_ReturnsFalse")
    void hasAddedValue_WhenValueWasNotAdded_ReturnsFalse() {
        assertFalse(myTribe.hasAddedValue(MyTribe.AddedValue.SHAMAN_DOUBLE_WIN));
    }

    @Test
    @DisplayName("addSusDiscount_WhenCalled_AccumulatesDiscount")
    void addSusDiscount_WhenCalled_AccumulatesDiscount() {
        myTribe.addSusDiscount(SUSTENANCE_DISCOUNT);
        myTribe.addSusDiscount(SUSTENANCE_DISCOUNT);

        assertEquals(SUSTENANCE_DISCOUNT * 2, myTribe.getSusDiscount());
    }

    @Test
    @DisplayName("setCurrentSlot_WhenCalled_StoresSlot")
    void setCurrentSlot_WhenCalled_StoresSlot() {
        myTribe.setCurrentSlot(slot);

        assertSame(slot, myTribe.getCurrentSlot());
    }
}