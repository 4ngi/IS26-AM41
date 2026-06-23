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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test suite for the concrete {@code Building} implementations in this package.
 *
 * <p>Verifies, grouped by effect category: inherited value preservation from
 * the abstract {@code Building} base class; event-triggered bonuses applied
 * on hunt/cave-painting actions; end-game prestige bonuses; buildings that
 * store added values on the tribe; stateful food bonuses; sustenance discounts;
 * and turn-order-tile food bonuses.</p>
 */
class ConcreteBuildingsTest {

    /**
     * Creates a mocked {@link PlayerInterface} stubbed to return the given tribe.
     *
     * @param tribe the tribe to associate with the player
     * @return a mocked player backed by the given tribe
     */
    private PlayerInterface playerWithTribe(MyTribeInterface tribe) {
        PlayerInterface player = mock(PlayerInterface.class);
        when(player.getTribe()).thenReturn(tribe);
        return player;
    }

    /**
     * Stubs all six character-type counts on the given mocked tribe.
     *
     * @param tribe the mocked tribe to stub
     * @param hunters hunter count to stub
     * @param shamans shaman count to stub
     * @param artists artist count to stub
     * @param builders builder count to stub
     * @param inventors inventor count to stub
     * @param gatherers gatherer count to stub
     */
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

    // =========================================================================
    // Inherited values
    // =========================================================================

    /**
     * Tests inherited values exposed by concrete building implementations.
     */
    @Nested
    @DisplayName("Inherited building values")
    class InheritedBuildingValuesTest {

        /**
         * Verifies that a concrete building preserves the id, era, food cost,
         * and prestige points received from the abstract {@code Building}
         * constructor.
         *
         * <p>Component under test: {@code Building} base class through
         * {@code PrestigeBonus} — inherited property preservation.</p>
         */
        @Test
        @DisplayName("Concrete buildings preserve inherited id, era, food cost and prestige points")
        void concreteBuildingsPreserveInheritedValues() {
            // Arrange & Act
            PrestigeBonus building = new PrestigeBonus(Era.III, 90, 8, 13);

            // Assert
            assertEquals(90, building.getId());
            assertEquals(Era.III, building.getEra());
            assertEquals(8, building.getFoodCost());
            assertEquals(13, building.getPP());
        }
    }

    // =========================================================================
    // Event-triggered buildings
    // =========================================================================

    /**
     * Tests buildings whose effects are triggered by specific player actions.
     */
    @Nested
    @DisplayName("Event-triggered buildings")
    class EventTriggeredBuildingsTest {

        /**
         * Verifies that {@link CavePaintingFoodBonus#onCavePainting(PlayerInterface)}
         * grants food equal to the tribe's artist count.
         *
         * <p>Component under test: {@code CavePaintingFoodBonus} — food bonus
         * proportional to artist count.</p>
         */
        @Test
        @DisplayName("CavePaintingFoodBonus adds food equal to artist count")
        void cavePaintingFoodBonusAddsFoodEqualToArtistCount() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            CavePaintingFoodBonus building =
                    new CavePaintingFoodBonus(Era.I, 1, 2, 3);

            when(tribe.getArtistCount()).thenReturn(4);

            // Act
            building.onCavePainting(player);

            // Assert
            verify(player).addFood(4);
        }

        /**
         * Verifies that {@link CavePaintingFoodBonus#onCavePainting(PlayerInterface)}
         * adds zero food when the tribe has no artists.
         *
         * <p>Component under test: {@code CavePaintingFoodBonus} — food bonus
         * with zero artists.</p>
         */
        @Test
        @DisplayName("CavePaintingFoodBonus adds zero food when there are no artists")
        void cavePaintingFoodBonusAddsZeroFoodWithoutArtists() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            CavePaintingFoodBonus building =
                    new CavePaintingFoodBonus(Era.I, 2, 2, 3);

            when(tribe.getArtistCount()).thenReturn(0);

            // Act
            building.onCavePainting(player);

            // Assert
            verify(player).addFood(0);
        }

        /**
         * Verifies that {@link HuntFoodAndPrestigeBonus#onHunt(PlayerInterface)}
         * grants both food and prestige points equal to the tribe's hunter count.
         *
         * <p>Component under test: {@code HuntFoodAndPrestigeBonus} — combined
         * food and prestige bonus proportional to hunter count.</p>
         */
        @Test
        @DisplayName("HuntFoodAndPrestigeBonus adds food and prestige equal to hunter count")
        void huntFoodAndPrestigeBonusAddsFoodAndPrestige() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            HuntFoodAndPrestigeBonus building =
                    new HuntFoodAndPrestigeBonus(Era.II, 3, 4, 2);

            when(tribe.getHunterCount()).thenReturn(5);

            // Act
            building.onHunt(player);

            // Assert
            verify(player).addFood(5);
            verify(player).addPP(5);
        }

        /**
         * Verifies that {@link HuntFoodAndPrestigeBonus#onHunt(PlayerInterface)}
         * grants zero food and zero prestige points when the tribe has no hunters.
         *
         * <p>Component under test: {@code HuntFoodAndPrestigeBonus} — combined
         * bonus with zero hunters.</p>
         */
        @Test
        @DisplayName("HuntFoodAndPrestigeBonus adds zero food and zero PP when there are no hunters")
        void huntFoodAndPrestigeBonusAddsZeroValuesWithoutHunters() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            HuntFoodAndPrestigeBonus building =
                    new HuntFoodAndPrestigeBonus(Era.II, 4, 4, 2);

            when(tribe.getHunterCount()).thenReturn(0);

            // Act
            building.onHunt(player);

            // Assert
            verify(player).addFood(0);
            verify(player).addPP(0);
        }
    }

    // =========================================================================
    // End-game buildings
    // =========================================================================

    /**
     * Tests buildings whose effects are applied at the end of the game.
     */
    @Nested
    @DisplayName("End-game buildings")
    class EndGameBuildingsTest {

        /**
         * Verifies that {@link PrestigeBonus#onEndGame(PlayerInterface)}
         * grants a fixed 25 prestige points regardless of tribe composition.
         *
         * <p>Component under test: {@code PrestigeBonus} — fixed end-game
         * prestige bonus.</p>
         */
        @Test
        @DisplayName("PrestigeBonus adds fixed 25 prestige points at end game")
        void prestigeBonusAddsFixedPrestigePoints() {
            // Arrange
            PlayerInterface player = mock(PlayerInterface.class);
            PrestigeBonus building = new PrestigeBonus(Era.III, 5, 8, 0);

            // Act
            building.onEndGame(player);

            // Assert
            verify(player).addPP(25);
        }

        /**
         * Verifies that {@link DoubleBuildersPrestige#onEndGame(PlayerInterface)}
         * grants prestige points equal to the tribe's current builders' prestige,
         * effectively doubling it.
         *
         * <p>Component under test: {@code DoubleBuildersPrestige} — builders'
         * prestige doubling at end game.</p>
         */
        @Test
        @DisplayName("DoubleBuildersPrestige adds current builders prestige points again")
        void doubleBuildersPrestigeAddsBuildersPrestigePoints() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            DoubleBuildersPrestige building =
                    new DoubleBuildersPrestige(Era.III, 6, 7, 0);

            when(tribe.getBuildersPP()).thenReturn(12);

            // Act
            building.onEndGame(player);

            // Assert
            verify(player).addPP(12);
        }

        /**
         * Verifies that {@link DoubleBuildersPrestige#onEndGame(PlayerInterface)}
         * grants zero prestige points when the tribe's builders have no prestige.
         *
         * <p>Component under test: {@code DoubleBuildersPrestige} — doubling
         * with zero builders' prestige.</p>
         */
        @Test
        @DisplayName("DoubleBuildersPrestige adds zero PP when builders PP is zero")
        void doubleBuildersPrestigeAddsZeroWhenNoBuildersPrestigeExists() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            DoubleBuildersPrestige building =
                    new DoubleBuildersPrestige(Era.III, 7, 7, 0);

            when(tribe.getBuildersPP()).thenReturn(0);

            // Act
            building.onEndGame(player);

            // Assert
            verify(player).addPP(0);
        }

        /**
         * Verifies that {@link PrestigeBonusPerCharacter#onEndGame(PlayerInterface)}
         * grants prestige points equal to the per-character bonus multiplied by
         * the tribe's count of the matching character type.
         *
         * <p>Component under test: {@code PrestigeBonusPerCharacter} —
         * per-character prestige bonus with matching characters present.</p>
         */
        @Test
        @DisplayName("PrestigeBonusPerCharacter adds bonus for each matching character")
        void prestigeBonusPerCharacterAddsBonusForMatchingCharacters() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            PrestigeBonusPerCharacter building =
                    new PrestigeBonusPerCharacter(
                            Era.II,
                            20,
                            3,
                            1,
                            CharacterType.HUNTER,
                            4
                    );

            when(tribe.getCountByType(CharacterType.HUNTER)).thenReturn(3);

            // Act
            building.onEndGame(player);

            // Assert
            verify(player).addPP(12);
        }

        /**
         * Verifies that {@link PrestigeBonusPerCharacter#onEndGame(PlayerInterface)}
         * does not grant prestige points when the tribe has no characters of the
         * matching type.
         *
         * <p>Component under test: {@code PrestigeBonusPerCharacter} —
         * per-character prestige bonus with zero matching characters.</p>
         */
        @Test
        @DisplayName("PrestigeBonusPerCharacter does not add PP when matching count is zero")
        void prestigeBonusPerCharacterDoesNotAddBonusWhenCountIsZero() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            PrestigeBonusPerCharacter building =
                    new PrestigeBonusPerCharacter(
                            Era.II,
                            21,
                            3,
                            1,
                            CharacterType.SHAMAN,
                            5
                    );

            when(tribe.getCountByType(CharacterType.SHAMAN)).thenReturn(0);

            // Act
            building.onEndGame(player);

            // Assert
            verify(player, never()).addPP(anyInt());
        }

        /**
         * Verifies that {@link PrestigeBonusPerCharacterSet#onEndGame(PlayerInterface)}
         * grants six prestige points for each complete set of all six character
         * types present in the tribe.
         *
         * <p>Component under test: {@code PrestigeBonusPerCharacterSet} —
         * prestige bonus proportional to complete character sets.</p>
         */
        @Test
        @DisplayName("PrestigeBonusPerCharacterSet adds six PP for each complete character set")
        void prestigeBonusPerCharacterSetAddsPrestigeForCompleteSets() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            PrestigeBonusPerCharacterSet building =
                    new PrestigeBonusPerCharacterSet(Era.III, 22, 5, 1);

            stubCharacterCounts(tribe, 3, 2, 4, 2, 5, 2);

            // Act
            building.onEndGame(player);

            // Assert
            verify(player).addPP(12);
        }

        /**
         * Verifies that {@link PrestigeBonusPerCharacterSet#onEndGame(PlayerInterface)}
         * grants zero prestige points when the tribe has no complete character set.
         *
         * <p>Component under test: {@code PrestigeBonusPerCharacterSet} —
         * prestige bonus with no complete sets.</p>
         */
        @Test
        @DisplayName("PrestigeBonusPerCharacterSet adds zero PP when no complete set exists")
        void prestigeBonusPerCharacterSetAddsZeroWhenNoCompleteSetExists() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            PrestigeBonusPerCharacterSet building =
                    new PrestigeBonusPerCharacterSet(Era.III, 23, 5, 1);

            stubCharacterCounts(tribe, 1, 0, 3, 2, 1, 4);

            // Act
            building.onEndGame(player);

            // Assert
            verify(player).addPP(0);
        }
    }

    // =========================================================================
    // Added value buildings
    // =========================================================================

    /**
     * Tests buildings that store persistent added values on the player's tribe.
     */
    @Nested
    @DisplayName("Added value buildings")
    class AddedValueBuildingsTest {

        /**
         * Verifies that {@link ExtraPick#onAdditionToTribe(PlayerInterface)}
         * stores the {@link MyTribe.AddedValue#EXTRA_PICK} added value on the
         * player's tribe when the building is added.
         *
         * <p>Component under test: {@code ExtraPick} — added-value storage on
         * acquisition.</p>
         */
        @Test
        @DisplayName("ExtraPick stores EXTRA_PICK on addition to tribe")
        void extraPick_WhenAddedToTribe_StoresExtraPickAddedValue() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            ExtraPick building = new ExtraPick(Era.I, 10, 3, 1);

            // Act
            building.onAdditionToTribe(player);

            // Assert
            verify(tribe).addAddedValue(MyTribe.AddedValue.EXTRA_PICK);
        }

        /**
         * Verifies that {@link ExtraPick#onAdditionToTribe(PlayerInterface)}
         * registers only the extra-pick capability and does not directly add
         * food or prestige points to the player.
         *
         * <p>Component under test: {@code ExtraPick} — absence of unrelated
         * immediate effects.</p>
         */
        @Test
        @DisplayName("ExtraPick does not directly add food or prestige points")
        void extraPick_WhenAddedToTribe_DoesNotAddImmediatePlayerResources() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            ExtraPick building = new ExtraPick(Era.I, 10, 3, 1);

            // Act
            building.onAdditionToTribe(player);

            // Assert
            verify(tribe).addAddedValue(MyTribe.AddedValue.EXTRA_PICK);
            verify(player, never()).addFood(anyInt());
            verify(player, never()).addPP(anyInt());
        }

        /**
         * Verifies that {@link ShamanicRitualDoubleWin#onAdditionToTribe(PlayerInterface)}
         * stores the {@link MyTribe.AddedValue#SHAMAN_DOUBLE_WIN} added value on
         * the player's tribe when the building is added.
         *
         * <p>Component under test: {@code ShamanicRitualDoubleWin} —
         * added-value storage on acquisition.</p>
         */
        @Test
        @DisplayName("ShamanicRitualDoubleWin stores SHAMAN_DOUBLE_WIN on addition")
        void shamanicRitualDoubleWinStoresAddedValue() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            ShamanicRitualDoubleWin building =
                    new ShamanicRitualDoubleWin(Era.II, 11, 4, 2);

            // Act
            building.onAdditionToTribe(player);

            // Assert
            verify(tribe).addAddedValue(MyTribe.AddedValue.SHAMAN_DOUBLE_WIN);
        }

        /**
         * Verifies that {@link ShamanicRitualLossProtection#onAdditionToTribe(PlayerInterface)}
         * stores the {@link MyTribe.AddedValue#SHAMAN_IMMUNITY} added value on
         * the player's tribe when the building is added.
         *
         * <p>Component under test: {@code ShamanicRitualLossProtection} —
         * added-value storage on acquisition.</p>
         */
        @Test
        @DisplayName("ShamanicRitualLossProtection stores SHAMAN_IMMUNITY on addition")
        void shamanicRitualLossProtectionStoresAddedValue() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            ShamanicRitualLossProtection building =
                    new ShamanicRitualLossProtection(Era.II, 12, 4, 2);

            // Act
            building.onAdditionToTribe(player);

            // Assert
            verify(tribe).addAddedValue(MyTribe.AddedValue.SHAMAN_IMMUNITY);
        }

        /**
         * Verifies that {@link ShamanicRitualStarBonus#onAdditionToTribe(PlayerInterface)}
         * stores the {@link MyTribe.AddedValue#SHAMAN_STARS_BONUS} added value on
         * the player's tribe when the building is added.
         *
         * <p>Component under test: {@code ShamanicRitualStarBonus} —
         * added-value storage on acquisition.</p>
         */
        @Test
        @DisplayName("ShamanicRitualStarBonus stores SHAMAN_STARS_BONUS on addition")
        void shamanicRitualStarBonusStoresAddedValue() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            ShamanicRitualStarBonus building =
                    new ShamanicRitualStarBonus(Era.II, 13, 4, 2);

            // Act
            building.onAdditionToTribe(player);

            // Assert
            verify(tribe).addAddedValue(MyTribe.AddedValue.SHAMAN_STARS_BONUS);
        }
    }

    // =========================================================================
    // Stateful food bonus buildings
    // =========================================================================

    /**
     * Tests stateful food bonuses that must reward only newly completed conditions.
     */
    @Nested
    @DisplayName("Stateful food bonus buildings")
    class StatefulFoodBonusBuildingsTest {

        /**
         * Verifies that {@link FoodBonusPerCharacterSet#onCardAdded(PlayerInterface)}
         * does not reward sets already complete at acquisition time.
         *
         * <p>Component under test: {@code FoodBonusPerCharacterSet} —
         * baseline recording of already-completed sets.</p>
         */
        @Test
        @DisplayName("FoodBonusPerCharacterSet records already completed sets on first card-added trigger")
        void foodBonusPerCharacterSetDoesNotRewardAlreadyCompletedSetsOnAcquisition() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            FoodBonusPerCharacterSet building =
                    new FoodBonusPerCharacterSet(Era.II, 30, 3, 1);

            stubCharacterCounts(tribe, 2, 2, 2, 2, 2, 2);

            // Act
            building.onCardAdded(player);

            // Assert
            verify(player, never()).addFood(anyInt());
        }

        /**
         * Verifies that {@link FoodBonusPerCharacterSet#onCardAdded(PlayerInterface)}
         * rewards food only for sets newly completed after the baseline.
         *
         * <p>Component under test: {@code FoodBonusPerCharacterSet} —
         * incremental reward for one newly completed set.</p>
         */
        @Test
        @DisplayName("FoodBonusPerCharacterSet rewards only newly completed sets after acquisition")
        void foodBonusPerCharacterSetRewardsOnlyNewCompletedSets() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            FoodBonusPerCharacterSet building =
                    new FoodBonusPerCharacterSet(Era.II, 31, 3, 1);

            stubCharacterCounts(tribe, 1, 1, 1, 1, 1, 1);
            building.onCardAdded(player);

            // Act
            stubCharacterCounts(tribe, 2, 2, 2, 2, 2, 2);
            building.onCardAdded(player);

            // Assert
            verify(player).addFood(5);
        }

        /**
         * Verifies that {@link FoodBonusPerCharacterSet#onCardAdded(PlayerInterface)}
         * rewards food for multiple newly completed sets in a single trigger.
         *
         * <p>Component under test: {@code FoodBonusPerCharacterSet} —
         * reward for multiple newly completed sets.</p>
         */
        @Test
        @DisplayName("FoodBonusPerCharacterSet rewards multiple newly completed sets at once")
        void foodBonusPerCharacterSetRewardsMultipleNewCompletedSets() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            FoodBonusPerCharacterSet building =
                    new FoodBonusPerCharacterSet(Era.II, 32, 3, 1);

            stubCharacterCounts(tribe, 1, 1, 1, 1, 1, 1);
            building.onCardAdded(player);

            // Act
            stubCharacterCounts(tribe, 3, 3, 3, 3, 3, 3);
            building.onCardAdded(player);

            // Assert
            verify(player).addFood(10);
        }

        /**
         * Verifies that {@link FoodBonusPerCharacterSet#onCardAdded(PlayerInterface)}
         * does not reward food when no additional complete set is created.
         *
         * <p>Component under test: {@code FoodBonusPerCharacterSet} — no reward
         * without a newly completed set.</p>
         */
        @Test
        @DisplayName("FoodBonusPerCharacterSet does not reward when no new complete set is created")
        void foodBonusPerCharacterSetDoesNotRewardWithoutNewSet() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            FoodBonusPerCharacterSet building =
                    new FoodBonusPerCharacterSet(Era.II, 33, 3, 1);

            stubCharacterCounts(tribe, 2, 2, 2, 2, 2, 2);
            building.onCardAdded(player);

            // Act
            stubCharacterCounts(tribe, 3, 2, 4, 2, 5, 2);
            building.onCardAdded(player);

            // Assert
            verify(player, never()).addFood(anyInt());
        }

        /**
         * Verifies that {@link FoodBonusPerInventorPair#onCardAdded(PlayerInterface)}
         * does not reward inventor-icon pairs already complete at acquisition time.
         *
         * <p>Component under test: {@code FoodBonusPerInventorPair} —
         * baseline recording of already-completed pairs.</p>
         */
        @Test
        @DisplayName("FoodBonusPerInventorPair records already completed pairs on first card-added trigger")
        void foodBonusPerInventorPairDoesNotRewardAlreadyCompletedPairsOnAcquisition() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            FoodBonusPerInventorPair building =
                    new FoodBonusPerInventorPair(Era.I, 34, 2, 1);

            int[] iconCounts = new int[10];
            iconCounts[0] = 2;
            when(tribe.getInventorIconCounts()).thenReturn(iconCounts);

            // Act
            building.onCardAdded(player);

            // Assert
            verify(player, never()).addFood(anyInt());
        }

        /**
         * Verifies that {@link FoodBonusPerInventorPair#onCardAdded(PlayerInterface)}
         * rewards food when an inventor icon count newly reaches a complete pair.
         *
         * <p>Component under test: {@code FoodBonusPerInventorPair} —
         * incremental reward for one newly completed pair.</p>
         */
        @Test
        @DisplayName("FoodBonusPerInventorPair rewards newly completed inventor pairs")
        void foodBonusPerInventorPairRewardsNewCompletedPairs() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            FoodBonusPerInventorPair building =
                    new FoodBonusPerInventorPair(Era.I, 35, 2, 1);

            int[] iconCounts = new int[10];
            when(tribe.getInventorIconCounts()).thenReturn(iconCounts);

            iconCounts[0] = 1;
            building.onCardAdded(player);

            // Act
            iconCounts[0] = 2;
            building.onCardAdded(player);

            // Assert
            verify(player).addFood(3);
        }

        /**
         * Verifies that {@link FoodBonusPerInventorPair#onCardAdded(PlayerInterface)}
         * does not reward food when an icon count increases without completing a
         * new pair.
         *
         * <p>Component under test: {@code FoodBonusPerInventorPair} — no reward
         * without a newly completed pair.</p>
         */
        @Test
        @DisplayName("FoodBonusPerInventorPair does not reward when an inventor icon increases without completing a new pair")
        void foodBonusPerInventorPairDoesNotRewardWithoutNewPair() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            FoodBonusPerInventorPair building =
                    new FoodBonusPerInventorPair(Era.I, 36, 2, 1);

            int[] iconCounts = new int[10];
            when(tribe.getInventorIconCounts()).thenReturn(iconCounts);

            iconCounts[0] = 2;
            building.onCardAdded(player);

            // Act
            iconCounts[0] = 3;
            building.onCardAdded(player);

            // Assert
            verify(player, never()).addFood(anyInt());
        }

        /**
         * Verifies that {@link FoodBonusPerInventorPair#onCardAdded(PlayerInterface)}
         * rewards food separately for each icon completing new pairs.
         *
         * <p>Component under test: {@code FoodBonusPerInventorPair} — per-icon
         * reward computation across multiple icons.</p>
         */
        @Test
        @DisplayName("FoodBonusPerInventorPair rewards each icon that completes new pairs")
        void foodBonusPerInventorPairRewardsEachIconThatCompletesNewPairs() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            FoodBonusPerInventorPair building =
                    new FoodBonusPerInventorPair(Era.I, 37, 2, 1);

            int[] iconCounts = new int[10];
            when(tribe.getInventorIconCounts()).thenReturn(iconCounts);

            building.onCardAdded(player);

            // Act
            iconCounts[0] = 4;
            iconCounts[1] = 2;
            building.onCardAdded(player);

            // Assert
            ArgumentCaptor<Integer> foodCaptor =
                    ArgumentCaptor.forClass(Integer.class);

            verify(player, times(2)).addFood(foodCaptor.capture());

            List<Integer> addedFoodValues = foodCaptor.getAllValues();

            assertEquals(
                    9,
                    addedFoodValues.stream().mapToInt(Integer::intValue).sum()
            );
            assertTrue(addedFoodValues.contains(6));
            assertTrue(addedFoodValues.contains(3));
        }

        /**
         * Verifies that {@link FoodBonusPerInventorPair#onCardAdded(PlayerInterface)}
         * updates its bookkeeping after rewarding, preventing duplicate rewards.
         *
         * <p>Component under test: {@code FoodBonusPerInventorPair} —
         * duplicate-reward prevention.</p>
         */
        @Test
        @DisplayName("FoodBonusPerInventorPair updates completed pairs after rewarding to avoid duplicate rewards")
        void foodBonusPerInventorPairDoesNotRewardSamePairTwice() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            FoodBonusPerInventorPair building =
                    new FoodBonusPerInventorPair(Era.I, 38, 2, 1);

            int[] iconCounts = new int[10];
            when(tribe.getInventorIconCounts()).thenReturn(iconCounts);

            building.onCardAdded(player);
            iconCounts[0] = 2;
            building.onCardAdded(player);

            // Act
            iconCounts[0] = 2;
            building.onCardAdded(player);

            // Assert
            verify(player, times(1)).addFood(3);
        }
    }

    // =========================================================================
    // Sustenance discount buildings
    // =========================================================================

    /**
     * Tests buildings that add sustenance discounts according to tribe composition.
     */
    @Nested
    @DisplayName("Sustenance discount buildings")
    class SustenanceDiscountBuildingsTest {

        /**
         * Verifies that {@link SustenanceDiscountPerCharacter#onSustenance(PlayerInterface)}
         * adds a discount equal to the tribe's current count of the matching type.
         *
         * <p>Component under test: {@code SustenanceDiscountPerCharacter} —
         * discount proportional to matching character count.</p>
         */
        @Test
        @DisplayName("SustenanceDiscountPerCharacter adds discount for current matching characters")
        void sustenanceDiscountPerCharacterAddsDiscountForCurrentMatchingCharacters() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            SustenanceDiscountPerCharacter building =
                    new SustenanceDiscountPerCharacter(
                            Era.I,
                            40,
                            2,
                            1,
                            CharacterType.ARTIST
                    );

            when(tribe.getCountByType(CharacterType.ARTIST)).thenReturn(3);

            // Act
            building.onSustenance(player);

            // Assert
            verify(tribe).addSusDiscount(3);
        }

        /**
         * Verifies that {@link SustenanceDiscountPerCharacter#onSustenance(PlayerInterface)}
         * does not add the same discount again when the count is unchanged.
         *
         * <p>Component under test: {@code SustenanceDiscountPerCharacter} —
         * duplicate-discount prevention.</p>
         */
        @Test
        @DisplayName("SustenanceDiscountPerCharacter does not add discount twice for same count")
        void sustenanceDiscountPerCharacterDoesNotAddDiscountTwiceForSameCount() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            SustenanceDiscountPerCharacter building =
                    new SustenanceDiscountPerCharacter(
                            Era.I,
                            41,
                            2,
                            1,
                            CharacterType.INVENTOR
                    );

            when(tribe.getCountByType(CharacterType.INVENTOR)).thenReturn(2);

            // Act
            building.onSustenance(player);
            building.onSustenance(player);

            // Assert
            verify(tribe, times(1)).addSusDiscount(2);
        }

        /**
         * Verifies that {@link SustenanceDiscountPerCharacter#onSustenance(PlayerInterface)}
         * adds only the incremental discount when the matching count increases.
         *
         * <p>Component under test: {@code SustenanceDiscountPerCharacter} —
         * incremental discount for newly gained matching characters.</p>
         */
        @Test
        @DisplayName("SustenanceDiscountPerCharacter adds only newly gained matching characters")
        void sustenanceDiscountPerCharacterAddsOnlyNewCharacters() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            SustenanceDiscountPerCharacter building =
                    new SustenanceDiscountPerCharacter(
                            Era.I,
                            42,
                            2,
                            1,
                            CharacterType.GATHERER
                    );

            when(tribe.getCountByType(CharacterType.GATHERER)).thenReturn(2);
            building.onSustenance(player);

            // Act
            when(tribe.getCountByType(CharacterType.GATHERER)).thenReturn(5);
            building.onSustenance(player);

            // Assert
            verify(tribe).addSusDiscount(2);
            verify(tribe).addSusDiscount(3);
        }

        /**
         * Verifies that {@link SustenanceDiscountPerCharacter#onSustenance(PlayerInterface)}
         * does not add any discount when the tribe has zero matching characters.
         *
         * <p>Component under test: {@code SustenanceDiscountPerCharacter} —
         * no discount with zero matching characters.</p>
         */
        @Test
        @DisplayName("SustenanceDiscountPerCharacter does not add discount when count is zero")
        void sustenanceDiscountPerCharacterDoesNotAddDiscountWhenCountIsZero() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            SustenanceDiscountPerCharacter building =
                    new SustenanceDiscountPerCharacter(
                            Era.I,
                            43,
                            2,
                            1,
                            CharacterType.ARTIST
                    );

            when(tribe.getCountByType(CharacterType.ARTIST)).thenReturn(0);

            // Act
            building.onSustenance(player);

            // Assert
            verify(tribe, never()).addSusDiscount(anyInt());
        }

        /**
         * Verifies that {@link SustenanceDiscountPerCharacter#onSustenance(PlayerInterface)}
         * does not remove or recompute the previous discount when the count
         * decreases later.
         *
         * <p>Component under test: {@code SustenanceDiscountPerCharacter} —
         * discount permanence despite later count decrease.</p>
         */
        @Test
        @DisplayName("SustenanceDiscountPerCharacter does not remove discount if matching count decreases")
        void sustenanceDiscountPerCharacterDoesNotRemoveDiscountWhenCountDecreases() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            SustenanceDiscountPerCharacter building =
                    new SustenanceDiscountPerCharacter(
                            Era.I,
                            44,
                            2,
                            1,
                            CharacterType.ARTIST
                    );

            when(tribe.getCountByType(CharacterType.ARTIST)).thenReturn(4);
            building.onSustenance(player);

            // Act
            when(tribe.getCountByType(CharacterType.ARTIST)).thenReturn(2);
            building.onSustenance(player);

            // Assert
            verify(tribe, times(1)).addSusDiscount(4);
        }
    }

    // =========================================================================
    // Turn order tile food bonus
    // =========================================================================

    /**
     * Tests food bonuses depending on the player's current turn-order slot.
     */
    @Nested
    @DisplayName("Turn order tile food bonus")
    class TurnOrderTileFoodBonusTest {

        /**
         * Verifies that {@link TurnOrderTileFoodBonus#onEndRound(PlayerInterface)}
         * grants one food when the player's current slot has a positive ham value.
         *
         * <p>Component under test: {@code TurnOrderTileFoodBonus} — food bonus
         * when the current slot has ham.</p>
         */
        @Test
        @DisplayName("TurnOrderTileFoodBonus adds one food when current slot has ham bonus")
        void turnOrderTileFoodBonusAddsFoodWhenSlotHasHam() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            TurnOrderSlotInterface slot = mock(TurnOrderSlotInterface.class);
            TurnOrderTileFoodBonus building =
                    new TurnOrderTileFoodBonus(Era.II, 50, 3, 1);

            when(tribe.getCurrentSlot()).thenReturn(slot);
            when(slot.getHam()).thenReturn(2);

            // Act
            building.onEndRound(player);

            // Assert
            verify(player).addFood(1);
        }

        /**
         * Verifies that {@link TurnOrderTileFoodBonus#onEndRound(PlayerInterface)}
         * does not grant food when the current slot has zero ham.
         *
         * <p>Component under test: {@code TurnOrderTileFoodBonus} — no food
         * bonus when the current slot has zero ham.</p>
         */
        @Test
        @DisplayName("TurnOrderTileFoodBonus does not add food when current slot has no ham bonus")
        void turnOrderTileFoodBonusDoesNotAddFoodWhenSlotHasNoHam() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            TurnOrderSlotInterface slot = mock(TurnOrderSlotInterface.class);
            TurnOrderTileFoodBonus building =
                    new TurnOrderTileFoodBonus(Era.II, 51, 3, 1);

            when(tribe.getCurrentSlot()).thenReturn(slot);
            when(slot.getHam()).thenReturn(0);

            // Act
            building.onEndRound(player);

            // Assert
            verify(player, never()).addFood(anyInt());
        }

        /**
         * Verifies that {@link TurnOrderTileFoodBonus#onEndRound(PlayerInterface)}
         * does not grant food when the current slot has a negative ham value.
         *
         * <p>Component under test: {@code TurnOrderTileFoodBonus} — no food
         * bonus for negative ham.</p>
         */
        @Test
        @DisplayName("TurnOrderTileFoodBonus does not add food when current slot has negative ham value")
        void turnOrderTileFoodBonusDoesNotAddFoodWhenSlotHasNegativeHamValue() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            TurnOrderSlotInterface slot = mock(TurnOrderSlotInterface.class);
            TurnOrderTileFoodBonus building =
                    new TurnOrderTileFoodBonus(Era.II, 52, 3, 1);

            when(tribe.getCurrentSlot()).thenReturn(slot);
            when(slot.getHam()).thenReturn(-1);

            // Act
            building.onEndRound(player);

            // Assert
            verify(player, never()).addFood(anyInt());
        }

        /**
         * Verifies that {@link TurnOrderTileFoodBonus#onEndRound(PlayerInterface)}
         * throws {@link IllegalStateException} with the expected message when
         * the player is not assigned to any current slot.
         *
         * <p>Component under test: {@code TurnOrderTileFoodBonus} — failure
         * handling for missing current slot.</p>
         */
        @Test
        @DisplayName("TurnOrderTileFoodBonus throws when player is not in any slot")
        void turnOrderTileFoodBonusThrowsWhenCurrentSlotIsMissing() {
            // Arrange
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            PlayerInterface player = playerWithTribe(tribe);
            TurnOrderTileFoodBonus building =
                    new TurnOrderTileFoodBonus(Era.II, 53, 3, 1);

            when(tribe.getCurrentSlot()).thenReturn(null);

            // Act
            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> building.onEndRound(player)
            );

            // Assert
            assertEquals("Player not in a slot", exception.getMessage());
        }
    }
}