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

/**
 * Unit tests for the {@link MyTribe} class.
 *
 * <p>Verifies the correct behavior of character counters, inventor icons,
 * bonus accumulation, building management, final prestige point calculation,
 * and building context values.</p>
 *
 * <p>Follows the AAA (Arrange, Act, Assert) pattern and uses Mockito to isolate
 * external dependencies such as {@link BuildingInterface} and
 * {@link TurnOrderSlotInterface}.</p>
 */
@ExtendWith(MockitoExtension.class)
class MyTribeTest {

    // ================================================================ mocks

    /** Mock for the first building used in building-related tests. */
    @Mock private BuildingInterface firstBuilding;

    /** Mock for the second building used in multi-building tests. */
    @Mock private BuildingInterface secondBuilding;

    /** Mock for the turn order slot used in slot assignment tests. */
    @Mock private TurnOrderSlotInterface slot;

    // ================================================================= SUT

    /** The {@link MyTribe} instance under test, recreated before each test. */
    private MyTribe myTribe;

    // ======================================================= constants

    /** Expected value of all counters immediately after construction. */
    private static final int INITIAL_VALUE = 0;

    /** Shaman stars added in accumulation tests. */
    private static final int SHAMAN_STARS = 3;

    /** Builder discount added in accumulation tests. */
    private static final int BUILDERS_DISCOUNT = 2;

    /** Builder prestige points added in accumulation tests. */
    private static final int BUILDERS_PP = 7;

    /** Sustenance discount added in accumulation tests. */
    private static final int SUSTENANCE_DISCOUNT = 4;

    /** Prestige points returned by the first building mock. */
    private static final int FIRST_BUILDING_PP = 11;

    /** Prestige points returned by the second building mock. */
    private static final int SECOND_BUILDING_PP = 4;

    /** Expected gatherers discount after one gatherer is added (game rule value). */
    private static final int EXPECTED_GATHERER_DISCOUNT = 3;

    /**
     * Expected artist PP for 5 artists: {@code (5 / 2) * 10 = 20}.
     * Unpaired artists are ignored.
     */
    private static final int EXPECTED_ARTIST_PP = 20;

    /**
     * Expected inventor PP for 3 inventors with 2 distinct icons:
     * {@code 3 * 2 = 6}.
     */
    private static final int EXPECTED_INVENTOR_PP = 6;

    /**
     * Expected final PP in the composite test:
     * {@code buildersPP(7) + inventorPP(6) + artistPP(20) + buildingsPP(15) = 48}.
     */
    private static final int EXPECTED_FINAL_PP = 48;

    // ================================================================= setup

    /**
     * Creates a fresh {@link MyTribe} instance before each test,
     * ensuring full isolation between test cases.
     */
    @BeforeEach
    void setUp() {
        myTribe = new MyTribe();
    }

    // ===================================================== initial state

    /**
     * Verifies that the constructor initializes all counters, bonuses,
     * buildings, and the current slot to their default zero/null/empty values.
     */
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

    /**
     * Verifies that {@code incrementTotCount} increments the total character count by one.
     */
    @Test
    @DisplayName("incrementTotCount_WhenCalled_IncrementsTotCount")
    void incrementTotCount_WhenCalled_IncrementsTotCount() {
        // Act
        myTribe.incrementTotCount();

        // Assert
        assertEquals(1, myTribe.getTotCount());
    }

    /**
     * Verifies that {@code incrementHunterCount} increments both the hunter-specific
     * counter and the value returned by {@code getCountByType(HUNTER)}.
     */
    @Test
    @DisplayName("incrementHunterCount_WhenCalled_IncrementsHunterCount")
    void incrementHunterCount_WhenCalled_IncrementsHunterCount() {
        // Act
        myTribe.incrementHunterCount();

        // Assert
        assertEquals(1, myTribe.getHunterCount());
        assertEquals(1, myTribe.getCountByType(CharacterType.HUNTER));
    }

    /**
     * Verifies that {@code incrementArtistCount} increments both the artist-specific
     * counter and the value returned by {@code getCountByType(ARTIST)}.
     */
    @Test
    @DisplayName("incrementArtistCount_WhenCalled_IncrementsArtistCount")
    void incrementArtistCount_WhenCalled_IncrementsArtistCount() {
        // Act
        myTribe.incrementArtistCount();

        // Assert
        assertEquals(1, myTribe.getArtistCount());
        assertEquals(1, myTribe.getCountByType(CharacterType.ARTIST));
    }

    /**
     * Verifies that {@code incrementShamanCount} increments both the shaman-specific
     * counter and the value returned by {@code getCountByType(SHAMAN)}.
     */
    @Test
    @DisplayName("incrementShamanCount_WhenCalled_IncrementsShamanCount")
    void incrementShamanCount_WhenCalled_IncrementsShamanCount() {
        // Act
        myTribe.incrementShamanCount();

        // Assert
        assertEquals(1, myTribe.getShamanCount());
        assertEquals(1, myTribe.getCountByType(CharacterType.SHAMAN));
    }

    /**
     * Verifies that {@code incrementGathererCount} increments the gatherer counter
     * and applies the correct food discount according to game rules.
     */
    @Test
    @DisplayName("incrementGathererCount_WhenCalled_IncrementsCountAndDiscount")
    void incrementGathererCount_WhenCalled_IncrementsCountAndDiscount() {
        // Act
        myTribe.incrementGathererCount();

        // Assert
        assertEquals(1, myTribe.getGathererCount());
        assertEquals(EXPECTED_GATHERER_DISCOUNT, myTribe.getGatherersDiscount());
    }

    /**
     * Verifies that {@code incrementBuilderCount} increments both the builder-specific
     * counter and the value returned by {@code getCountByType(BUILDER)}.
     */
    @Test
    @DisplayName("incrementBuilderCount_WhenCalled_IncrementsBuilderCount")
    void incrementBuilderCount_WhenCalled_IncrementsBuilderCount() {
        // Act
        myTribe.incrementBuilderCount();

        // Assert
        assertEquals(1, myTribe.getBuilderCount());
        assertEquals(1, myTribe.getCountByType(CharacterType.BUILDER));
    }

    // =========================================================== inventors

    /**
     * Verifies that adding the same {@link InventorIconType} twice increments the total
     * inventor count by two but keeps the distinct icon count at one.
     */
    @Test
    @DisplayName("addInventorIcon_WhenSameIconAddedTwice_IncrementsInventorCountButNotDistinctIcons")
    void addInventorIcon_WhenSameIconAddedTwice_IncrementsInventorCountButNotDistinctIcons() {
        // Arrange
        InventorIconType icon = InventorIconType.values()[0];

        // Act
        myTribe.addInventorIcon(icon);
        myTribe.addInventorIcon(icon);

        // Assert
        assertEquals(2, myTribe.getInventorCount());
        assertEquals(1, myTribe.getDistinctInventorIconCount());
        assertEquals(2, myTribe.getInventorIconCounts()[icon.getId()]);
    }

    /**
     * Verifies that adding two different {@link InventorIconType} values
     * increments both the total inventor count and the distinct icon count.
     */
    @Test
    @DisplayName("addInventorIcon_WhenDifferentIconsAdded_IncrementsDistinctIconCount")
    void addInventorIcon_WhenDifferentIconsAdded_IncrementsDistinctIconCount() {
        // Arrange
        InventorIconType firstIcon = InventorIconType.values()[0];
        InventorIconType secondIcon = InventorIconType.values()[1];

        // Act
        myTribe.addInventorIcon(firstIcon);
        myTribe.addInventorIcon(secondIcon);

        // Assert
        assertEquals(2, myTribe.getInventorCount());
        assertEquals(2, myTribe.getDistinctInventorIconCount());
    }

    // =========================================================== bonuses

    /**
     * Verifies that multiple calls to {@code addShamanStars} correctly accumulate stars.
     */
    @Test
    @DisplayName("addShamanStars_WhenCalled_AccumulatesStars")
    void addShamanStars_WhenCalled_AccumulatesStars() {
        // Act
        myTribe.addShamanStars(SHAMAN_STARS);
        myTribe.addShamanStars(SHAMAN_STARS);

        // Assert
        assertEquals(SHAMAN_STARS * 2, myTribe.getShamanStars());
    }

    /**
     * Verifies that multiple calls to {@code addBuildersDiscount} correctly accumulate the discount.
     */
    @Test
    @DisplayName("addBuildersDiscount_WhenCalled_AccumulatesDiscount")
    void addBuildersDiscount_WhenCalled_AccumulatesDiscount() {
        // Act
        myTribe.addBuildersDiscount(BUILDERS_DISCOUNT);
        myTribe.addBuildersDiscount(BUILDERS_DISCOUNT);

        // Assert
        assertEquals(BUILDERS_DISCOUNT * 2, myTribe.getBuildersDiscount());
    }

    /**
     * Verifies that multiple calls to {@code addBuildersPP} correctly accumulate prestige points.
     */
    @Test
    @DisplayName("addBuildersPP_WhenCalled_AccumulatesPrestigePoints")
    void addBuildersPP_WhenCalled_AccumulatesPrestigePoints() {
        // Act
        myTribe.addBuildersPP(BUILDERS_PP);
        myTribe.addBuildersPP(BUILDERS_PP);

        // Assert
        assertEquals(BUILDERS_PP * 2, myTribe.getBuildersPP());
    }

    // ========================================================== buildings

    /**
     * Verifies that {@code addBuilding} correctly stores the building in the tribe.
     */
    @Test
    @DisplayName("addBuilding_WhenCalled_AddsBuildingToTribe")
    void addBuilding_WhenCalled_AddsBuildingToTribe() {
        // Act
        myTribe.addBuilding(firstBuilding);

        // Assert
        assertEquals(1, myTribe.getBuildings().size());
        assertSame(firstBuilding, myTribe.getBuildings().getFirst());
    }

    /**
     * Verifies that modifying the list returned by {@code getBuildings}
     * does not affect the tribe's internal building list (defensive copy).
     */
    @Test
    @DisplayName("getBuildings_WhenReturnedListIsModified_DoesNotModifyInternalBuildings")
    void getBuildings_WhenReturnedListIsModified_DoesNotModifyInternalBuildings() {
        // Arrange
        myTribe.addBuilding(firstBuilding);

        // Act
        ArrayList<BuildingInterface> returnedBuildings = myTribe.getBuildings();
        returnedBuildings.clear();

        // Assert
        assertEquals(1, myTribe.getBuildings().size());
    }

    /**
     * Verifies that {@code getBuildingsPP} returns the sum of prestige points
     * from all buildings currently owned by the tribe.
     */
    @Test
    @DisplayName("getBuildingsPP_WhenBuildingsPresent_ReturnsSumOfTheirPrestigePoints")
    void getBuildingsPP_WhenBuildingsPresent_ReturnsSumOfTheirPrestigePoints() {
        // Arrange
        when(firstBuilding.getPP()).thenReturn(FIRST_BUILDING_PP);
        when(secondBuilding.getPP()).thenReturn(SECOND_BUILDING_PP);

        // Act
        myTribe.addBuilding(firstBuilding);
        myTribe.addBuilding(secondBuilding);

        // Assert
        assertEquals(FIRST_BUILDING_PP + SECOND_BUILDING_PP, myTribe.getBuildingsPP());
    }

    // ============================================================ final PP

    /**
     * Verifies that {@code getFinalPP} returns the correct total score when the tribe
     * contains characters of multiple types and buildings.
     *
     * <p>Score breakdown:
     * <ul>
     *   <li>buildersPP = 7</li>
     *   <li>inventorPP = 3 inventors × 2 distinct icons = 6</li>
     *   <li>artistPP = (5 / 2) × 10 = 20</li>
     *   <li>buildingsPP = 11 + 4 = 15</li>
     *   <li><strong>total = 48</strong></li>
     * </ul>
     * </p>
     */
    @Test
    @DisplayName("getFinalPP_WhenTribeHasCharactersAndBuildings_ReturnsCorrectFinalScore")
    void getFinalPP_WhenTribeHasCharactersAndBuildings_ReturnsCorrectFinalScore() {
        // Arrange
        InventorIconType firstIcon = InventorIconType.values()[0];
        InventorIconType secondIcon = InventorIconType.values()[1];

        when(firstBuilding.getPP()).thenReturn(FIRST_BUILDING_PP);
        when(secondBuilding.getPP()).thenReturn(SECOND_BUILDING_PP);

        myTribe.addBuildersPP(BUILDERS_PP);
        myTribe.addInventorIcon(firstIcon);
        myTribe.addInventorIcon(firstIcon);
        myTribe.addInventorIcon(secondIcon);

        for (int i = 0; i < 5; i++) myTribe.incrementArtistCount();

        myTribe.addBuilding(firstBuilding);
        myTribe.addBuilding(secondBuilding);

        // Assert
        assertEquals(EXPECTED_FINAL_PP, myTribe.getFinalPP());
    }

    /**
     * Verifies that {@code getFinalPP} ignores unpaired artists:
     * an odd number of artists yields {@code (count / 2) * 10} PP.
     */
    @Test
    @DisplayName("getFinalPP_WhenArtistCountIsOdd_IgnoresUnpairedArtist")
    void getFinalPP_WhenArtistCountIsOdd_IgnoresUnpairedArtist() {
        // Arrange
        for (int i = 0; i < 3; i++) myTribe.incrementArtistCount();

        // Assert
        assertEquals(10, myTribe.getFinalPP());
    }

    // ================================================= building context

    /**
     * Verifies that {@code addAddedValue} correctly stores the given
     * {@link MyTribe.AddedValue}, which can then be retrieved via {@code hasAddedValue}.
     */
    @Test
    @DisplayName("addAddedValue_WhenCalled_StoresAddedValue")
    void addAddedValue_WhenCalled_StoresAddedValue() {
        // Arrange
        MyTribe.AddedValue addedValue = MyTribe.AddedValue.EXTRA_PICK;

        // Act
        myTribe.addAddedValue(addedValue);

        // Assert
        assertTrue(myTribe.hasAddedValue(addedValue));
    }

    /**
     * Verifies that {@code hasAddedValue} returns {@code false}
     * for a value that was never added to the tribe.
     */
    @Test
    @DisplayName("hasAddedValue_WhenValueWasNotAdded_ReturnsFalse")
    void hasAddedValue_WhenValueWasNotAdded_ReturnsFalse() {
        assertFalse(myTribe.hasAddedValue(MyTribe.AddedValue.SHAMAN_DOUBLE_WIN));
    }

    /**
     * Verifies that multiple calls to {@code addSusDiscount} correctly accumulate the discount.
     */
    @Test
    @DisplayName("addSusDiscount_WhenCalled_AccumulatesDiscount")
    void addSusDiscount_WhenCalled_AccumulatesDiscount() {
        // Act
        myTribe.addSusDiscount(SUSTENANCE_DISCOUNT);
        myTribe.addSusDiscount(SUSTENANCE_DISCOUNT);

        // Assert
        assertEquals(SUSTENANCE_DISCOUNT * 2, myTribe.getSusDiscount());
    }

    /**
     * Verifies that {@code setCurrentSlot} correctly stores the provided slot instance.
     */
    @Test
    @DisplayName("setCurrentSlot_WhenCalled_StoresSlot")
    void setCurrentSlot_WhenCalled_StoresSlot() {
        // Act
        myTribe.setCurrentSlot(slot);

        // Assert
        assertSame(slot, myTribe.getCurrentSlot());
    }
}