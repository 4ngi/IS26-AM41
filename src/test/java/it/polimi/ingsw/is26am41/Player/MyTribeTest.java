package it.polimi.ingsw.is26am41.Player;

import it.polimi.ingsw.is26am41.Cards.BuildingCard;
import it.polimi.ingsw.is26am41.Cards.InventorIconType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MyTribe")
class MyTribeTest {

    private MyTribe tribe;

    @BeforeEach
    void setUp() {
        tribe = new MyTribe();
    }

    // ── Initial state ─────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Initial state")
    class InitialState {

        @Test
        @DisplayName("totCount starts at 0")
        void totCountStartsAtZero() {
            assertEquals(0, tribe.getTotCount());
        }

        @Test
        @DisplayName("hunterCount starts at 0")
        void hunterCountStartsAtZero() {
            assertEquals(0, tribe.getHunterCount());
        }

        @Test
        @DisplayName("artistCount starts at 0")
        void artistCountStartsAtZero() {
            assertEquals(0, tribe.getArtistCount());
        }

        @Test
        @DisplayName("shamanCount starts at 0")
        void shamanCountStartsAtZero() {
            assertEquals(0, tribe.getShamanCount());
        }

        @Test
        @DisplayName("shamanStars starts at 0")
        void shamanStarsStartsAtZero() {
            assertEquals(0, tribe.getShamanStars());
        }

        @Test
        @DisplayName("gathererCount starts at 0")
        void gathererCountStartsAtZero() {
            assertEquals(0, tribe.getGathererCount());
        }

        @Test
        @DisplayName("gatherersDiscount starts at 0")
        void gatherersDiscountStartsAtZero() {
            assertEquals(0, tribe.getGatherersDiscount());
        }

        @Test
        @DisplayName("builderCount starts at 0")
        void builderCountStartsAtZero() {
            assertEquals(0, tribe.getBuilderCount());
        }

        @Test
        @DisplayName("buildersDiscount starts at 0")
        void buildersDiscountStartsAtZero() {
            assertEquals(0, tribe.getBuildersDiscount());
        }

        @Test
        @DisplayName("buildersPP starts at 0")
        void buildersPPStartsAtZero() {
            assertEquals(0, tribe.getBuildersPP());
        }

        @Test
        @DisplayName("inventorIconCounts array has length 10, all zeros")
        void inventorIconCountsAllZero() {
            int[] counts = tribe.getInventorIconCounts();
            assertEquals(10, counts.length);
            for (int c : counts) {
                assertEquals(0, c);
            }
        }

        @Test
        @DisplayName("getInventorCount() starts at 0")
        void inventorCountStartsAtZero() {
            assertEquals(0, tribe.getInventorCount());
        }

        @Test
        @DisplayName("getDistinctInventorIconCount() starts at 0")
        void distinctInventorIconCountStartsAtZero() {
            assertEquals(0, tribe.getDistinctInventorIconCount());
        }

        @Test
        @DisplayName("buildings list starts empty")
        void buildingsListStartsEmpty() {
            assertTrue(tribe.getBuildings().isEmpty());
        }
    }

    // ── incrementTotCount() ───────────────────────────────────────────────────

    @Nested
    @DisplayName("incrementTotCount()")
    class IncrementTotCount {

        @Test
        @DisplayName("increments totCount by 1")
        void incrementsByOne() {
            tribe.incrementTotCount();
            assertEquals(1, tribe.getTotCount());
        }

        @Test
        @DisplayName("multiple calls accumulate correctly")
        void multipleCallsAccumulate() {
            tribe.incrementTotCount();
            tribe.incrementTotCount();
            tribe.incrementTotCount();
            assertEquals(3, tribe.getTotCount());
        }

        @Test
        @DisplayName("does NOT affect any other counter")
        void doesNotAffectOtherCounters() {
            tribe.incrementTotCount();
            assertEquals(0, tribe.getHunterCount());
            assertEquals(0, tribe.getArtistCount());
            assertEquals(0, tribe.getShamanCount());
            assertEquals(0, tribe.getGathererCount());
            assertEquals(0, tribe.getBuilderCount());
        }
    }

    // ── Hunter ────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("incrementHunterCount()")
    class IncrementHunterCount {

        @Test
        @DisplayName("increments hunterCount by 1")
        void incrementsByOne() {
            tribe.incrementHunterCount();
            assertEquals(1, tribe.getHunterCount());
        }

        @Test
        @DisplayName("does NOT affect totCount (totCount is incremented separately by CharacterCard)")
        void doesNotAffectTotCount() {
            tribe.incrementHunterCount();
            assertEquals(0, tribe.getTotCount());
        }

        @Test
        @DisplayName("does NOT affect other character counters")
        void doesNotAffectOtherCounters() {
            tribe.incrementHunterCount();
            assertEquals(0, tribe.getArtistCount());
            assertEquals(0, tribe.getShamanCount());
            assertEquals(0, tribe.getGathererCount());
        }
    }

    // ── Artist ────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("incrementArtistCount()")
    class IncrementArtistCount {

        @Test
        @DisplayName("increments artistCount by 1")
        void incrementsByOne() {
            tribe.incrementArtistCount();
            assertEquals(1, tribe.getArtistCount());
        }

        @Test
        @DisplayName("multiple artists accumulate")
        void multipleArtistsAccumulate() {
            tribe.incrementArtistCount();
            tribe.incrementArtistCount();
            assertEquals(2, tribe.getArtistCount());
        }

        @Test
        @DisplayName("does NOT affect other counters")
        void doesNotAffectOtherCounters() {
            tribe.incrementArtistCount();
            assertEquals(0, tribe.getHunterCount());
            assertEquals(0, tribe.getTotCount());
        }
    }

    // ── Shaman ────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Shaman counters")
    class ShamanCounters {

        @Test
        @DisplayName("incrementShamanCount() increments shamanCount only")
        void incrementShamanCountOnly() {
            tribe.incrementShamanCount();
            assertEquals(1, tribe.getShamanCount());
            assertEquals(0, tribe.getShamanStars());
        }

        @Test
        @DisplayName("addShamanStars(n) accumulates stars independently of shamanCount")
        void addShamanStarsAccumulatesIndependently() {
            tribe.addShamanStars(3);
            tribe.addShamanStars(2);
            assertEquals(5, tribe.getShamanStars());
            assertEquals(0, tribe.getShamanCount());
        }

        @Test
        @DisplayName("shamanCount and shamanStars are independent counters")
        void shamanCountAndStarsAreIndependent() {
            tribe.incrementShamanCount();
            tribe.incrementShamanCount();
            tribe.addShamanStars(4);
            assertEquals(2, tribe.getShamanCount());
            assertEquals(4, tribe.getShamanStars());
        }
    }

    // ── Gatherer ──────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("incrementGathererCount()")
    class IncrementGathererCount {

        @Test
        @DisplayName("increments gathererCount by 1")
        void incrementsGathererCountByOne() {
            tribe.incrementGathererCount();
            assertEquals(1, tribe.getGathererCount());
        }

        @Test
        @DisplayName("ALSO adds 3 to gatherersDiscount (special rule)")
        void alsoAddsThreeToGatherersDiscount() {
            tribe.incrementGathererCount();
            assertEquals(3, tribe.getGatherersDiscount());
        }

        @Test
        @DisplayName("two gatherers: gathererCount=2 and gatherersDiscount=6")
        void twoGatherers() {
            tribe.incrementGathererCount();
            tribe.incrementGathererCount();
            assertEquals(2, tribe.getGathererCount());
            assertEquals(6, tribe.getGatherersDiscount());
        }

        @Test
        @DisplayName("does NOT affect other counters beyond gathererCount and gatherersDiscount")
        void doesNotAffectOtherCounters() {
            tribe.incrementGathererCount();
            assertEquals(0, tribe.getTotCount());
            assertEquals(0, tribe.getBuilderCount());
            assertEquals(0, tribe.getBuildersDiscount());
        }
    }

    // ── Builder ───────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Builder counters")
    class BuilderCounters {

        @Test
        @DisplayName("incrementBuilderCount() increments builderCount only (NOT discount)")
        void incrementBuilderCountDoesNotTouchDiscount() {
            tribe.incrementBuilderCount();
            assertEquals(1, tribe.getBuilderCount());
            assertEquals(0, tribe.getBuildersDiscount());
        }

        @Test
        @DisplayName("addBuildersDiscount(n) accumulates discount")
        void addBuildersDiscountAccumulates() {
            tribe.addBuildersDiscount(1);
            tribe.addBuildersDiscount(2);
            assertEquals(3, tribe.getBuildersDiscount());
        }

        @Test
        @DisplayName("addBuildersPP(n) accumulates PP")
        void addBuildersPPAccumulates() {
            tribe.addBuildersPP(2);
            tribe.addBuildersPP(3);
            assertEquals(5, tribe.getBuildersPP());
        }

        @Test
        @DisplayName("builderCount, buildersDiscount, buildersPP are independent")
        void threeBuilderFieldsAreIndependent() {
            tribe.incrementBuilderCount();
            tribe.addBuildersDiscount(1);
            tribe.addBuildersPP(2);
            assertEquals(1, tribe.getBuilderCount());
            assertEquals(1, tribe.getBuildersDiscount());
            assertEquals(2, tribe.getBuildersPP());
        }
    }

    // ── Inventor icons ────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Inventor icon counters")
    class InventorIconCounters {

        @Test
        @DisplayName("addInventorIcon(type) increments only the slot for that type's id")
        void incrementsCorrectSlot() {
            InventorIconType icon = InventorIconType.values()[0];
            tribe.addInventorIcon(icon);
            assertEquals(1, tribe.getInventorIconCounts()[icon.getId()]);
        }

        @Test
        @DisplayName("addInventorIcon(type) does NOT affect other icon slots")
        void doesNotAffectOtherSlots() {
            InventorIconType icon = InventorIconType.values()[0];
            tribe.addInventorIcon(icon);
            for (int i = 1; i < tribe.getInventorIconCounts().length; i++) {
                assertEquals(0, tribe.getInventorIconCounts()[i]);
            }
        }

        @Test
        @DisplayName("same icon added twice increments that slot to 2")
        void sameIconTwiceIncrementsToTwo() {
            InventorIconType icon = InventorIconType.values()[1];
            tribe.addInventorIcon(icon);
            tribe.addInventorIcon(icon);
            assertEquals(2, tribe.getInventorIconCounts()[icon.getId()]);
        }

        @Test
        @DisplayName("getInventorCount() returns sum across all icon types")
        void inventorCountReturnsSumAcrossAllTypes() {
            InventorIconType icon0 = InventorIconType.values()[0];
            InventorIconType icon1 = InventorIconType.values()[1];
            tribe.addInventorIcon(icon0);
            tribe.addInventorIcon(icon0);
            tribe.addInventorIcon(icon1);
            assertEquals(3, tribe.getInventorCount());
        }

        @Test
        @DisplayName("getDistinctInventorIconCount() counts only types with count > 0")
        void distinctCountCountsTypesAboveZero() {
            InventorIconType icon0 = InventorIconType.values()[0];
            InventorIconType icon1 = InventorIconType.values()[1];
            tribe.addInventorIcon(icon0);
            tribe.addInventorIcon(icon0);
            tribe.addInventorIcon(icon1);
            assertEquals(2, tribe.getDistinctInventorIconCount());
        }

        @Test
        @DisplayName("getDistinctInventorIconCount() is not affected by count quantity, only presence")
        void distinctCountNotAffectedByQuantity() {
            InventorIconType icon = InventorIconType.values()[2];
            tribe.addInventorIcon(icon);
            tribe.addInventorIcon(icon);
            tribe.addInventorIcon(icon);
            assertEquals(1, tribe.getDistinctInventorIconCount());
        }

        @Test
        @DisplayName("BuildingEffect100 pair detection: second icon of same type reaches 2")
        void pairDetectionForBuildingEffect100() {
            InventorIconType icon = InventorIconType.values()[2];
            tribe.addInventorIcon(icon);
            assertEquals(1, tribe.getInventorIconCounts()[icon.getId()]);
            tribe.addInventorIcon(icon);
            // at this point BuildingEffect100 (InventorPairFoodBonus) would fire
            assertEquals(2, tribe.getInventorIconCounts()[icon.getId()]);
        }

        @Test
        @DisplayName("getInventorIconCounts() returns the live array (length 10)")
        void returnsLiveArrayOfLengthTen() {
            assertEquals(10, tribe.getInventorIconCounts().length);
        }
    }

    // ── Buildings ─────────────────────────────────────────────────────────────


    // ── Cross-counter isolation ───────────────────────────────────────────────

    @Nested
    @DisplayName("Counter isolation — no cross-contamination")
    class CounterIsolation {

        @Test
        @DisplayName("incrementing each counter type leaves all others at 0")
        void eachCounterIsIsolated() {
            tribe.incrementTotCount();
            assertEquals(1,  tribe.getTotCount());
            assertEquals(0,  tribe.getHunterCount());
            assertEquals(0,  tribe.getArtistCount());
            assertEquals(0,  tribe.getShamanCount());
            assertEquals(0,  tribe.getShamanStars());
            assertEquals(0,  tribe.getGathererCount());
            assertEquals(0,  tribe.getGatherersDiscount());
            assertEquals(0,  tribe.getBuilderCount());
            assertEquals(0,  tribe.getBuildersDiscount());
            assertEquals(0,  tribe.getBuildersPP());
            assertEquals(0,  tribe.getInventorCount());
            assertTrue(tribe.getBuildings().isEmpty());
        }

        @Test
        @DisplayName("SustenanceStrategy: net cost uses totCount minus gatherersDiscount")
        void sustenanceNetCostCalculation() {
            // 5 characters, 1 gatherer (discount=3) → net cost = max(0, 5-3) = 2
            for (int i = 0; i < 5; i++) tribe.incrementTotCount();
            tribe.incrementGathererCount(); // adds discount=3

            int netCost = Math.max(0, tribe.getTotCount() - tribe.getGatherersDiscount());
            assertEquals(2, netCost);
        }

        @Test
        @DisplayName("SustenanceStrategy: net cost is 0 when discount exceeds totCount")
        void sustenanceNetCostClampedToZero() {
            tribe.incrementTotCount(); // totCount=1
            tribe.incrementGathererCount(); // discount=3
            tribe.incrementGathererCount(); // discount=6

            int netCost = Math.max(0, tribe.getTotCount() - tribe.getGatherersDiscount());
            assertEquals(0, netCost);
        }
    }
}