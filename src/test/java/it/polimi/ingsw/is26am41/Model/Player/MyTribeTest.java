package it.polimi.ingsw.is26am41.Model.Player;

import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Enums.CharacterType;
import it.polimi.ingsw.is26am41.Model.Enums.InventorIconType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MyTribeTest {

    private InventorIconType firstIconType() {
        return InventorIconType.values()[0];
    }

    @Nested
    @DisplayName("Initialization")
    class InitializationTest {

        @Test
        @DisplayName("Constructor initializes all counters and bonuses to zero")
        void constructorInitializesCountersAndBonusesToZero() {
            MyTribe tribe = new MyTribe();

            assertEquals(0, tribe.getTotCount());

            for (CharacterType type : CharacterType.values()) {
                assertEquals(0, tribe.getCountByType(type));
            }

            assertEquals(0, tribe.getHunterCount());
            assertEquals(0, tribe.getArtistCount());
            assertEquals(0, tribe.getInventorCount());
            assertEquals(0, tribe.getShamanCount());
            assertEquals(0, tribe.getGathererCount());
            assertEquals(0, tribe.getBuilderCount());

            assertEquals(0, tribe.getDistinctInventorIconCount());
            assertEquals(0, tribe.getShamanStars());
            assertEquals(0, tribe.getGatherersDiscount());
            assertEquals(0, tribe.getBuildersDiscount());
            assertEquals(0, tribe.getBuildersPP());
            assertEquals(0, tribe.getSusDiscount());
            assertEquals(0, tribe.getBuildingsPP());
            assertEquals(0, tribe.getFinalPP());

            assertTrue(tribe.getBuildings().isEmpty());
            assertNull(tribe.getCurrentSlot());
        }

        @Test
        @DisplayName("All added values are absent at initialization")
        void addedValuesAreAbsentAtInitialization() {
            MyTribe tribe = new MyTribe();

            for (MyTribe.AddedValue addedValue : MyTribe.AddedValue.values()) {
                assertFalse(tribe.hasAddedValue(addedValue));
            }
        }
    }

    @Nested
    @DisplayName("Character counters")
    class CharacterCounterTest {

        @Test
        @DisplayName("incrementTotCount increases total character count")
        void incrementTotCountIncreasesTotalCharacterCount() {
            MyTribe tribe = new MyTribe();

            tribe.incrementTotCount();
            tribe.incrementTotCount();

            assertEquals(2, tribe.getTotCount());
        }

        @Test
        @DisplayName("incrementHunterCount increases only hunter count")
        void incrementHunterCountIncreasesOnlyHunterCount() {
            MyTribe tribe = new MyTribe();

            tribe.incrementHunterCount();
            tribe.incrementHunterCount();

            assertEquals(2, tribe.getHunterCount());
            assertEquals(2, tribe.getCountByType(CharacterType.HUNTER));
            assertEquals(0, tribe.getArtistCount());
            assertEquals(0, tribe.getBuilderCount());
        }

        @Test
        @DisplayName("incrementArtistCount increases only artist count")
        void incrementArtistCountIncreasesOnlyArtistCount() {
            MyTribe tribe = new MyTribe();

            tribe.incrementArtistCount();

            assertEquals(1, tribe.getArtistCount());
            assertEquals(1, tribe.getCountByType(CharacterType.ARTIST));
            assertEquals(0, tribe.getHunterCount());
        }

        @Test
        @DisplayName("incrementShamanCount increases only shaman count")
        void incrementShamanCountIncreasesOnlyShamanCount() {
            MyTribe tribe = new MyTribe();

            tribe.incrementShamanCount();

            assertEquals(1, tribe.getShamanCount());
            assertEquals(1, tribe.getCountByType(CharacterType.SHAMAN));
            assertEquals(0, tribe.getGathererCount());
        }

        @Test
        @DisplayName("incrementGathererCount increases gatherer count and gatherers discount")
        void incrementGathererCountIncreasesCountAndDiscount() {
            MyTribe tribe = new MyTribe();

            tribe.incrementGathererCount();
            tribe.incrementGathererCount();

            assertEquals(2, tribe.getGathererCount());
            assertEquals(2, tribe.getCountByType(CharacterType.GATHERER));
            assertEquals(6, tribe.getGatherersDiscount());
        }

        @Test
        @DisplayName("incrementBuilderCount increases only builder count")
        void incrementBuilderCountIncreasesOnlyBuilderCount() {
            MyTribe tribe = new MyTribe();

            tribe.incrementBuilderCount();

            assertEquals(1, tribe.getBuilderCount());
            assertEquals(1, tribe.getCountByType(CharacterType.BUILDER));
            assertEquals(0, tribe.getGathererCount());
        }
    }

    @Nested
    @DisplayName("Inventor icons")
    class InventorIconTest {

        @Test
        @DisplayName("addInventorIcon increases inventor count and selected icon counter")
        void addInventorIconIncreasesInventorCountAndSelectedIconCounter() {
            MyTribe tribe = new MyTribe();
            InventorIconType iconType = firstIconType();

            tribe.addInventorIcon(iconType);
            tribe.addInventorIcon(iconType);

            assertEquals(2, tribe.getInventorCount());
            assertEquals(2, tribe.getCountByType(CharacterType.INVENTOR));
            assertEquals(1, tribe.getDistinctInventorIconCount());
            assertEquals(2, tribe.getInventorIconCounts()[iconType.getId()]);
        }

        @Test
        @DisplayName("addInventorIcon counts distinct icon types")
        void addInventorIconCountsDistinctIconTypes() {
            MyTribe tribe = new MyTribe();
            InventorIconType[] iconTypes = InventorIconType.values();

            tribe.addInventorIcon(iconTypes[0]);

            if (iconTypes.length > 1) {
                tribe.addInventorIcon(iconTypes[1]);

                assertEquals(2, tribe.getInventorCount());
                assertEquals(2, tribe.getDistinctInventorIconCount());
                assertEquals(1, tribe.getInventorIconCounts()[iconTypes[0].getId()]);
                assertEquals(1, tribe.getInventorIconCounts()[iconTypes[1].getId()]);
            } else {
                assertEquals(1, tribe.getInventorCount());
                assertEquals(1, tribe.getDistinctInventorIconCount());
                assertEquals(1, tribe.getInventorIconCounts()[iconTypes[0].getId()]);
            }
        }
    }

    @Nested
    @DisplayName("Shaman and builder bonuses")
    class BonusTest {

        @Test
        @DisplayName("addShamanStars accumulates stars")
        void addShamanStarsAccumulatesStars() {
            MyTribe tribe = new MyTribe();

            tribe.addShamanStars(2);
            tribe.addShamanStars(3);

            assertEquals(5, tribe.getShamanStars());
        }

        @Test
        @DisplayName("addShamanStars accepts zero as a neutral update")
        void addShamanStarsAcceptsZero() {
            MyTribe tribe = new MyTribe();

            tribe.addShamanStars(4);
            tribe.addShamanStars(0);

            assertEquals(4, tribe.getShamanStars());
        }

        @Test
        @DisplayName("addBuildersDiscount accumulates builder discount")
        void addBuildersDiscountAccumulatesDiscount() {
            MyTribe tribe = new MyTribe();

            tribe.addBuildersDiscount(2);
            tribe.addBuildersDiscount(5);

            assertEquals(7, tribe.getBuildersDiscount());
        }

        @Test
        @DisplayName("addBuildersPP accumulates builder prestige points")
        void addBuildersPPAccumulatesPrestigePoints() {
            MyTribe tribe = new MyTribe();

            tribe.addBuildersPP(3);
            tribe.addBuildersPP(4);

            assertEquals(7, tribe.getBuildersPP());
        }
    }

    @Nested
    @DisplayName("Buildings")
    class BuildingTest {

        @Test
        @DisplayName("addBuilding stores buildings in insertion order")
        void addBuildingStoresBuildingsInInsertionOrder() {
            MyTribe tribe = new MyTribe();
            BuildingInterface firstBuilding = mock(BuildingInterface.class);
            BuildingInterface secondBuilding = mock(BuildingInterface.class);

            tribe.addBuilding(firstBuilding);
            tribe.addBuilding(secondBuilding);

            assertEquals(
                    new ArrayList<>(java.util.List.of(firstBuilding, secondBuilding)),
                    tribe.getBuildings()
            );
        }

        @Test
        @DisplayName("getBuildings returns a defensive copy")
        void getBuildingsReturnsDefensiveCopy() {
            MyTribe tribe = new MyTribe();
            BuildingInterface building = mock(BuildingInterface.class);

            tribe.addBuilding(building);

            ArrayList<BuildingInterface> returnedBuildings = tribe.getBuildings();
            returnedBuildings.clear();

            assertEquals(1, tribe.getBuildings().size());
            assertSame(building, tribe.getBuildings().get(0));
        }

        @Test
        @DisplayName("getBuildingsPP sums PP of every stored building")
        void getBuildingsPPSumsBuildingPrestigePoints() {
            MyTribe tribe = new MyTribe();

            BuildingInterface firstBuilding = mock(BuildingInterface.class);
            BuildingInterface secondBuilding = mock(BuildingInterface.class);

            when(firstBuilding.getPP()).thenReturn(4);
            when(secondBuilding.getPP()).thenReturn(7);

            tribe.addBuilding(firstBuilding);
            tribe.addBuilding(secondBuilding);

            assertEquals(11, tribe.getBuildingsPP());
        }

        @Test
        @DisplayName("getBuildingsPP returns zero when tribe has no buildings")
        void getBuildingsPPReturnsZeroWhenThereAreNoBuildings() {
            MyTribe tribe = new MyTribe();

            assertEquals(0, tribe.getBuildingsPP());
        }
    }

    @Nested
    @DisplayName("Final prestige points")
    class FinalPrestigePointsTest {

        @Test
        @DisplayName("getFinalPP combines builders PP, inventor PP, artist PP and buildings PP")
        void getFinalPPCombinesAllFinalScoringSources() {
            MyTribe tribe = new MyTribe();

            tribe.addBuildersPP(7);

            tribe.incrementArtistCount();
            tribe.incrementArtistCount();
            tribe.incrementArtistCount();

            InventorIconType[] iconTypes = InventorIconType.values();
            tribe.addInventorIcon(iconTypes[0]);
            if (iconTypes.length > 1) {
                tribe.addInventorIcon(iconTypes[1]);
            } else {
                tribe.addInventorIcon(iconTypes[0]);
            }

            BuildingInterface firstBuilding = mock(BuildingInterface.class);
            BuildingInterface secondBuilding = mock(BuildingInterface.class);

            when(firstBuilding.getPP()).thenReturn(5);
            when(secondBuilding.getPP()).thenReturn(3);

            tribe.addBuilding(firstBuilding);
            tribe.addBuilding(secondBuilding);

            int expectedInventorPP = tribe.getInventorCount() * tribe.getDistinctInventorIconCount();
            int expectedArtistPP = (tribe.getArtistCount() / 2) * 10;
            int expectedBuildingsPP = 8;

            assertEquals(
                    7 + expectedInventorPP + expectedArtistPP + expectedBuildingsPP,
                    tribe.getFinalPP()
            );
        }

        @Test
        @DisplayName("Artist PP is awarded only for complete pairs of artists")
        void artistPrestigePointsAreAwardedOnlyForCompletePairs() {
            MyTribe tribe = new MyTribe();

            tribe.incrementArtistCount();

            assertEquals(0, tribe.getFinalPP());

            tribe.incrementArtistCount();

            assertEquals(10, tribe.getFinalPP());

            tribe.incrementArtistCount();

            assertEquals(10, tribe.getFinalPP());

            tribe.incrementArtistCount();

            assertEquals(20, tribe.getFinalPP());
        }

        @Test
        @DisplayName("Inventor PP grows with inventor count and distinct icon count")
        void inventorPrestigePointsGrowWithCountAndDistinctIcons() {
            MyTribe tribe = new MyTribe();
            InventorIconType[] iconTypes = InventorIconType.values();

            tribe.addInventorIcon(iconTypes[0]);

            assertEquals(1, tribe.getFinalPP());

            if (iconTypes.length > 1) {
                tribe.addInventorIcon(iconTypes[1]);

                assertEquals(4, tribe.getFinalPP());
            } else {
                tribe.addInventorIcon(iconTypes[0]);

                assertEquals(2, tribe.getFinalPP());
            }
        }
    }

    @Nested
    @DisplayName("Added values and temporary building context")
    class BuildingContextTest {

        @Test
        @DisplayName("addAddedValue stores selected added value")
        void addAddedValueStoresSelectedValue() {
            MyTribe tribe = new MyTribe();

            tribe.addAddedValue(MyTribe.AddedValue.EXTRA_PICK);

            assertTrue(tribe.hasAddedValue(MyTribe.AddedValue.EXTRA_PICK));
            assertFalse(tribe.hasAddedValue(MyTribe.AddedValue.SHAMAN_IMMUNITY));
        }

        @Test
        @DisplayName("addAddedValue is idempotent because added values are stored in a set")
        void addAddedValueIsIdempotent() {
            MyTribe tribe = new MyTribe();

            tribe.addAddedValue(MyTribe.AddedValue.SHAMAN_DOUBLE_WIN);
            tribe.addAddedValue(MyTribe.AddedValue.SHAMAN_DOUBLE_WIN);

            assertTrue(tribe.hasAddedValue(MyTribe.AddedValue.SHAMAN_DOUBLE_WIN));
        }

        @Test
        @DisplayName("addSusDiscount accumulates sustenance discount")
        void addSusDiscountAccumulatesSustenanceDiscount() {
            MyTribe tribe = new MyTribe();

            tribe.addSusDiscount(2);
            tribe.addSusDiscount(5);

            assertEquals(7, tribe.getSusDiscount());
        }

        @Test
        @DisplayName("setCurrentSlot stores and replaces current turn order slot")
        void setCurrentSlotStoresAndReplacesCurrentSlot() {
            MyTribe tribe = new MyTribe();

            TurnOrderSlotInterface firstSlot = mock(TurnOrderSlotInterface.class);
            TurnOrderSlotInterface secondSlot = mock(TurnOrderSlotInterface.class);

            tribe.setCurrentSlot(firstSlot);
            assertSame(firstSlot, tribe.getCurrentSlot());

            tribe.setCurrentSlot(secondSlot);
            assertSame(secondSlot, tribe.getCurrentSlot());
        }

        @Test
        @DisplayName("setCurrentSlot accepts null to clear current slot")
        void setCurrentSlotAcceptsNullToClearCurrentSlot() {
            MyTribe tribe = new MyTribe();
            TurnOrderSlotInterface slot = mock(TurnOrderSlotInterface.class);

            tribe.setCurrentSlot(slot);
            tribe.setCurrentSlot(null);

            assertNull(tribe.getCurrentSlot());
        }
    }
}