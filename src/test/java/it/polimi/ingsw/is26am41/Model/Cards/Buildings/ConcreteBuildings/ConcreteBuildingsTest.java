package it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings;

import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Model.Enums.CharacterType;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribe;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ConcreteBuildingsTest {

    private PlayerInterface playerWithTribe(MyTribeInterface tribe) {
        PlayerInterface player = mock(PlayerInterface.class);
        when(player.getTribe()).thenReturn(tribe);
        return player;
    }

    private void stubCharacterCounts(
            MyTribeInterface tribe,
            int hunters,
            int shamans,
            int artists,
            int builders,
            int inventors,
            int gatherers
    ) {
        when(tribe.getHunterCount()).thenReturn(hunters);
        when(tribe.getShamanCount()).thenReturn(shamans);
        when(tribe.getArtistCount()).thenReturn(artists);
        when(tribe.getBuilderCount()).thenReturn(builders);
        when(tribe.getInventorCount()).thenReturn(inventors);
        when(tribe.getGathererCount()).thenReturn(gatherers);
    }

    @Nested
    @DisplayName("Inherited building values")
    class InheritedBuildingValuesTest {

        @Test
        @DisplayName("Concrete buildings preserve inherited id, era, food cost and prestige points")
        void concreteBuildingsPreserveInheritedValues() {
            PrestigeBonus building = new PrestigeBonus(Era.III, 90, 8, 13);

            assertEquals(90, building.getId());
            assertEquals(Era.III, building.getEra());
            assertEquals(8, building.getFoodCost());
            assertEquals(13, building.getPP());
        }
    }

    @Nested
    @DisplayName("Event-triggered buildings")
    class EventTriggeredBuildingsTest {

        @Test
        @DisplayName("CavePaintingFoodBonus adds food equal to artist count")
        void cavePaintingFoodBonusAddsFoodEqualToArtistCount() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            CavePaintingFoodBonus building = new CavePaintingFoodBonus(Era.I, 1, 2, 3);

            when(tribe.getArtistCount()).thenReturn(4);

            building.onCavePainting(player);

            verify(player).addFood(4);
        }

        @Test
        @DisplayName("CavePaintingFoodBonus adds zero food when there are no artists")
        void cavePaintingFoodBonusAddsZeroFoodWithoutArtists() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            CavePaintingFoodBonus building = new CavePaintingFoodBonus(Era.I, 2, 2, 3);

            when(tribe.getArtistCount()).thenReturn(0);

            building.onCavePainting(player);

            verify(player).addFood(0);
        }

        @Test
        @DisplayName("HuntFoodAndPrestigeBonus adds food and prestige equal to hunter count")
        void huntFoodAndPrestigeBonusAddsFoodAndPrestige() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            HuntFoodAndPrestigeBonus building = new HuntFoodAndPrestigeBonus(Era.II, 3, 4, 2);

            when(tribe.getHunterCount()).thenReturn(5);

            building.onHunt(player);

            verify(player).addFood(5);
            verify(player).addPP(5);
        }

        @Test
        @DisplayName("HuntFoodAndPrestigeBonus adds zero food and zero PP when there are no hunters")
        void huntFoodAndPrestigeBonusAddsZeroValuesWithoutHunters() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            HuntFoodAndPrestigeBonus building = new HuntFoodAndPrestigeBonus(Era.II, 4, 4, 2);

            when(tribe.getHunterCount()).thenReturn(0);

            building.onHunt(player);

            verify(player).addFood(0);
            verify(player).addPP(0);
        }
    }

    @Nested
    @DisplayName("End-game buildings")
    class EndGameBuildingsTest {

        @Test
        @DisplayName("PrestigeBonus adds fixed 25 prestige points at end game")
        void prestigeBonusAddsFixedPrestigePoints() {
            PlayerInterface player = mock(PlayerInterface.class);
            PrestigeBonus building = new PrestigeBonus(Era.III, 5, 8, 0);

            building.onEndGame(player);

            verify(player).addPP(25);
        }

        @Test
        @DisplayName("DoubleBuildersPrestige adds current builders prestige points again")
        void doubleBuildersPrestigeAddsBuildersPrestigePoints() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            DoubleBuildersPrestige building = new DoubleBuildersPrestige(Era.III, 6, 7, 0);

            when(tribe.getBuildersPP()).thenReturn(12);

            building.onEndGame(player);

            verify(player).addPP(12);
        }

        @Test
        @DisplayName("DoubleBuildersPrestige adds zero PP when builders PP is zero")
        void doubleBuildersPrestigeAddsZeroWhenNoBuildersPrestigeExists() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            DoubleBuildersPrestige building = new DoubleBuildersPrestige(Era.III, 7, 7, 0);

            when(tribe.getBuildersPP()).thenReturn(0);

            building.onEndGame(player);

            verify(player).addPP(0);
        }

        @Test
        @DisplayName("PrestigeBonusPerCharacter adds bonus for each matching character")
        void prestigeBonusPerCharacterAddsBonusForMatchingCharacters() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            PrestigeBonusPerCharacter building =
                    new PrestigeBonusPerCharacter(Era.II, 20, 3, 1, CharacterType.HUNTER, 4);

            when(tribe.getCountByType(CharacterType.HUNTER)).thenReturn(3);

            building.onEndGame(player);

            verify(player).addPP(12);
        }

        @Test
        @DisplayName("PrestigeBonusPerCharacter does not add PP when matching count is zero")
        void prestigeBonusPerCharacterDoesNotAddBonusWhenCountIsZero() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            PrestigeBonusPerCharacter building =
                    new PrestigeBonusPerCharacter(Era.II, 21, 3, 1, CharacterType.SHAMAN, 5);

            when(tribe.getCountByType(CharacterType.SHAMAN)).thenReturn(0);

            building.onEndGame(player);

            verify(player, never()).addPP(anyInt());
        }

        @Test
        @DisplayName("PrestigeBonusPerCharacterSet adds six PP for each complete character set")
        void prestigeBonusPerCharacterSetAddsPrestigeForCompleteSets() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            PrestigeBonusPerCharacterSet building = new PrestigeBonusPerCharacterSet(Era.III, 22, 5, 1);

            stubCharacterCounts(tribe, 3, 2, 4, 2, 5, 2);

            building.onEndGame(player);

            verify(player).addPP(12);
        }

        @Test
        @DisplayName("PrestigeBonusPerCharacterSet adds zero PP when no complete set exists")
        void prestigeBonusPerCharacterSetAddsZeroWhenNoCompleteSetExists() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            PrestigeBonusPerCharacterSet building = new PrestigeBonusPerCharacterSet(Era.III, 23, 5, 1);

            stubCharacterCounts(tribe, 1, 0, 3, 2, 1, 4);

            building.onEndGame(player);

            verify(player).addPP(0);
        }
    }

    @Nested
    @DisplayName("Added value buildings")
    class AddedValueBuildingsTest {

        @Test
        @DisplayName("ExtraPick stores EXTRA_PICK added value at end round")
        void extraPickStoresExtraPickAddedValue() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            ExtraPick building = new ExtraPick(Era.I, 10, 3, 1);

            building.onEndRound(player);

            verify(tribe).addAddedValue(MyTribe.AddedValue.EXTRA_PICK);
        }

        @Test
        @DisplayName("ShamanicRitualDoubleWin stores SHAMAN_DOUBLE_WIN on addition")
        void shamanicRitualDoubleWinStoresAddedValue() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            ShamanicRitualDoubleWin building = new ShamanicRitualDoubleWin(Era.II, 11, 4, 2);

            building.onAdditionToTribe(player);

            verify(tribe).addAddedValue(MyTribe.AddedValue.SHAMAN_DOUBLE_WIN);
        }

        @Test
        @DisplayName("ShamanicRitualLossProtection stores SHAMAN_IMMUNITY on addition")
        void shamanicRitualLossProtectionStoresAddedValue() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            ShamanicRitualLossProtection building = new ShamanicRitualLossProtection(Era.II, 12, 4, 2);

            building.onAdditionToTribe(player);

            verify(tribe).addAddedValue(MyTribe.AddedValue.SHAMAN_IMMUNITY);
        }

        @Test
        @DisplayName("ShamanicRitualStarBonus stores SHAMAN_STARS_BONUS on addition")
        void shamanicRitualStarBonusStoresAddedValue() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            ShamanicRitualStarBonus building = new ShamanicRitualStarBonus(Era.II, 13, 4, 2);

            building.onAdditionToTribe(player);

            verify(tribe).addAddedValue(MyTribe.AddedValue.SHAMAN_STARS_BONUS);
        }
    }

    @Nested
    @DisplayName("Stateful food bonus buildings")
    class StatefulFoodBonusBuildingsTest {

        @Test
        @DisplayName("FoodBonusPerCharacterSet records already completed sets on first card-added trigger")
        void foodBonusPerCharacterSetDoesNotRewardAlreadyCompletedSetsOnAcquisition() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            FoodBonusPerCharacterSet building = new FoodBonusPerCharacterSet(Era.II, 30, 3, 1);

            stubCharacterCounts(tribe, 2, 2, 2, 2, 2, 2);

            building.onCardAdded(player);

            verify(player, never()).addFood(anyInt());
        }

        @Test
        @DisplayName("FoodBonusPerCharacterSet rewards only newly completed sets after acquisition")
        void foodBonusPerCharacterSetRewardsOnlyNewCompletedSets() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            FoodBonusPerCharacterSet building = new FoodBonusPerCharacterSet(Era.II, 31, 3, 1);

            stubCharacterCounts(tribe, 1, 1, 1, 1, 1, 1);
            building.onCardAdded(player);

            stubCharacterCounts(tribe, 2, 2, 2, 2, 2, 2);
            building.onCardAdded(player);

            verify(player).addFood(5);
        }

        @Test
        @DisplayName("FoodBonusPerCharacterSet rewards multiple newly completed sets at once")
        void foodBonusPerCharacterSetRewardsMultipleNewCompletedSets() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            FoodBonusPerCharacterSet building = new FoodBonusPerCharacterSet(Era.II, 32, 3, 1);

            stubCharacterCounts(tribe, 1, 1, 1, 1, 1, 1);
            building.onCardAdded(player);

            stubCharacterCounts(tribe, 3, 3, 3, 3, 3, 3);
            building.onCardAdded(player);

            verify(player).addFood(10);
        }

        @Test
        @DisplayName("FoodBonusPerCharacterSet does not reward when no new complete set is created")
        void foodBonusPerCharacterSetDoesNotRewardWithoutNewSet() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            FoodBonusPerCharacterSet building = new FoodBonusPerCharacterSet(Era.II, 33, 3, 1);

            stubCharacterCounts(tribe, 2, 2, 2, 2, 2, 2);
            building.onCardAdded(player);

            stubCharacterCounts(tribe, 3, 2, 4, 2, 5, 2);
            building.onCardAdded(player);

            verify(player, never()).addFood(anyInt());
        }

        @Test
        @DisplayName("FoodBonusPerInventorPair records already completed pairs on first card-added trigger")
        void foodBonusPerInventorPairDoesNotRewardAlreadyCompletedPairsOnAcquisition() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            FoodBonusPerInventorPair building = new FoodBonusPerInventorPair(Era.I, 34, 2, 1);
            int[] iconCounts = new int[10];
            iconCounts[0] = 2;

            when(tribe.getInventorIconCounts()).thenReturn(iconCounts);

            building.onCardAdded(player);

            verify(player, never()).addFood(anyInt());
        }

        @Test
        @DisplayName("FoodBonusPerInventorPair rewards newly completed inventor pairs")
        void foodBonusPerInventorPairRewardsNewCompletedPairs() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            FoodBonusPerInventorPair building = new FoodBonusPerInventorPair(Era.I, 35, 2, 1);
            int[] iconCounts = new int[10];

            when(tribe.getInventorIconCounts()).thenReturn(iconCounts);

            iconCounts[0] = 1;
            building.onCardAdded(player);

            iconCounts[0] = 2;
            building.onCardAdded(player);

            verify(player).addFood(3);
        }

        @Test
        @DisplayName("FoodBonusPerInventorPair does not reward when an inventor icon increases without completing a new pair")
        void foodBonusPerInventorPairDoesNotRewardWithoutNewPair() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            FoodBonusPerInventorPair building = new FoodBonusPerInventorPair(Era.I, 36, 2, 1);
            int[] iconCounts = new int[10];

            when(tribe.getInventorIconCounts()).thenReturn(iconCounts);

            iconCounts[0] = 2;
            building.onCardAdded(player);

            iconCounts[0] = 3;
            building.onCardAdded(player);

            verify(player, never()).addFood(anyInt());
        }

        @Test
        @DisplayName("FoodBonusPerInventorPair rewards each icon that completes new pairs")
        void foodBonusPerInventorPairRewardsEachIconThatCompletesNewPairs() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            FoodBonusPerInventorPair building = new FoodBonusPerInventorPair(Era.I, 37, 2, 1);
            int[] iconCounts = new int[10];

            when(tribe.getInventorIconCounts()).thenReturn(iconCounts);

            building.onCardAdded(player);

            iconCounts[0] = 4;
            iconCounts[1] = 2;
            building.onCardAdded(player);

            ArgumentCaptor<Integer> foodCaptor = ArgumentCaptor.forClass(Integer.class);
            verify(player, times(2)).addFood(foodCaptor.capture());

            List<Integer> addedFoodValues = foodCaptor.getAllValues();

            assertEquals(9, addedFoodValues.stream().mapToInt(Integer::intValue).sum());
            assertTrue(addedFoodValues.contains(6));
            assertTrue(addedFoodValues.contains(3));
        }

        @Test
        @DisplayName("FoodBonusPerInventorPair updates completed pairs after rewarding to avoid duplicate rewards")
        void foodBonusPerInventorPairDoesNotRewardSamePairTwice() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            FoodBonusPerInventorPair building = new FoodBonusPerInventorPair(Era.I, 38, 2, 1);
            int[] iconCounts = new int[10];

            when(tribe.getInventorIconCounts()).thenReturn(iconCounts);

            building.onCardAdded(player);

            iconCounts[0] = 2;
            building.onCardAdded(player);

            iconCounts[0] = 2;
            building.onCardAdded(player);

            verify(player, times(1)).addFood(3);
        }
    }

    @Nested
    @DisplayName("Sustenance discount buildings")
    class SustenanceDiscountBuildingsTest {

        @Test
        @DisplayName("SustenanceDiscountPerCharacter adds discount for current matching characters")
        void sustenanceDiscountPerCharacterAddsDiscountForCurrentMatchingCharacters() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            SustenanceDiscountPerCharacter building =
                    new SustenanceDiscountPerCharacter(Era.I, 40, 2, 1, CharacterType.ARTIST);

            when(tribe.getCountByType(CharacterType.ARTIST)).thenReturn(3);

            building.onSustenance(player);

            verify(tribe).addSusDiscount(3);
        }

        @Test
        @DisplayName("SustenanceDiscountPerCharacter does not add discount twice for same count")
        void sustenanceDiscountPerCharacterDoesNotAddDiscountTwiceForSameCount() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            SustenanceDiscountPerCharacter building =
                    new SustenanceDiscountPerCharacter(Era.I, 41, 2, 1, CharacterType.INVENTOR);

            when(tribe.getCountByType(CharacterType.INVENTOR)).thenReturn(2);

            building.onSustenance(player);
            building.onSustenance(player);

            verify(tribe, times(1)).addSusDiscount(2);
        }

        @Test
        @DisplayName("SustenanceDiscountPerCharacter adds only newly gained matching characters")
        void sustenanceDiscountPerCharacterAddsOnlyNewCharacters() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            SustenanceDiscountPerCharacter building =
                    new SustenanceDiscountPerCharacter(Era.I, 42, 2, 1, CharacterType.GATHERER);

            when(tribe.getCountByType(CharacterType.GATHERER)).thenReturn(2);
            building.onSustenance(player);

            when(tribe.getCountByType(CharacterType.GATHERER)).thenReturn(5);
            building.onSustenance(player);

            verify(tribe).addSusDiscount(2);
            verify(tribe).addSusDiscount(3);
        }

        @Test
        @DisplayName("SustenanceDiscountPerCharacter does not add discount when count is zero")
        void sustenanceDiscountPerCharacterDoesNotAddDiscountWhenCountIsZero() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            SustenanceDiscountPerCharacter building =
                    new SustenanceDiscountPerCharacter(Era.I, 43, 2, 1, CharacterType.ARTIST);

            when(tribe.getCountByType(CharacterType.ARTIST)).thenReturn(0);

            building.onSustenance(player);

            verify(tribe, never()).addSusDiscount(anyInt());
        }

        @Test
        @DisplayName("SustenanceDiscountPerCharacter does not remove discount if matching count decreases")
        void sustenanceDiscountPerCharacterDoesNotRemoveDiscountWhenCountDecreases() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            SustenanceDiscountPerCharacter building =
                    new SustenanceDiscountPerCharacter(Era.I, 44, 2, 1, CharacterType.ARTIST);

            when(tribe.getCountByType(CharacterType.ARTIST)).thenReturn(4);
            building.onSustenance(player);

            when(tribe.getCountByType(CharacterType.ARTIST)).thenReturn(2);
            building.onSustenance(player);

            verify(tribe, times(1)).addSusDiscount(4);
        }
    }

    @Nested
    @DisplayName("Turn order tile food bonus")
    class TurnOrderTileFoodBonusTest {

        @Test
        @DisplayName("TurnOrderTileFoodBonus adds one food when current slot has ham bonus")
        void turnOrderTileFoodBonusAddsFoodWhenSlotHasHam() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            TurnOrderSlotInterface slot = mock(TurnOrderSlotInterface.class);
            TurnOrderTileFoodBonus building = new TurnOrderTileFoodBonus(Era.II, 50, 3, 1);

            when(tribe.getCurrentSlot()).thenReturn(slot);
            when(slot.getHam()).thenReturn(2);

            building.onEndRound(player);

            verify(player).addFood(1);
        }

        @Test
        @DisplayName("TurnOrderTileFoodBonus does not add food when current slot has no ham bonus")
        void turnOrderTileFoodBonusDoesNotAddFoodWhenSlotHasNoHam() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            TurnOrderSlotInterface slot = mock(TurnOrderSlotInterface.class);
            TurnOrderTileFoodBonus building = new TurnOrderTileFoodBonus(Era.II, 51, 3, 1);

            when(tribe.getCurrentSlot()).thenReturn(slot);
            when(slot.getHam()).thenReturn(0);

            building.onEndRound(player);

            verify(player, never()).addFood(anyInt());
        }

        @Test
        @DisplayName("TurnOrderTileFoodBonus does not add food when current slot has negative ham value")
        void turnOrderTileFoodBonusDoesNotAddFoodWhenSlotHasNegativeHamValue() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            TurnOrderSlotInterface slot = mock(TurnOrderSlotInterface.class);
            TurnOrderTileFoodBonus building = new TurnOrderTileFoodBonus(Era.II, 52, 3, 1);

            when(tribe.getCurrentSlot()).thenReturn(slot);
            when(slot.getHam()).thenReturn(-1);

            building.onEndRound(player);

            verify(player, never()).addFood(anyInt());
        }

        @Test
        @DisplayName("TurnOrderTileFoodBonus throws when player is not in any slot")
        void turnOrderTileFoodBonusThrowsWhenCurrentSlotIsMissing() {
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            TurnOrderTileFoodBonus building = new TurnOrderTileFoodBonus(Era.II, 53, 3, 1);

            when(tribe.getCurrentSlot()).thenReturn(null);

            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> building.onEndRound(player)
            );

            assertEquals("Player not in a slot", exception.getMessage());
        }
    }
}