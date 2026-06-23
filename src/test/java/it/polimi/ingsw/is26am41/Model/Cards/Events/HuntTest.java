package it.polimi.ingsw.is26am41.Model.Cards.Events;

import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.HuntResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link Hunt}.
 *
 * <p>Covers food and prestige-point calculation, zero-hunter cases,
 * building hunt hooks, multiple-player resolution, negative reward values,
 * and empty-player-list behavior.</p>
 */
class HuntTest {

    private static final int STANDARD_WINNER_VALUE = 2;
    private static final int HIGH_WINNER_VALUE = 5;
    private static final int ZERO_EFFECT_VALUE = 0;
    private static final int UNUSED_LOSER_VALUE = -1;

    private static final int EVENT_ID_BASE = 200;

    private static final int ZERO_HUNTERS = 0;
    private static final int ONE_HUNTER = 1;
    private static final int THREE_HUNTERS = 3;
    private static final int FOUR_HUNTERS = 4;

    private static final int EXPECTED_FOUR_HUNTERS_PP = 8;
    private static final int EXPECTED_THREE_HUNTERS_PP = 6;
    private static final int EXPECTED_THREE_HUNTERS_HIGH_PP = 15;
    private static final int NEGATIVE_WINNER_VALUE = -2;
    private static final int EXPECTED_NEGATIVE_PP = -6;

    private static final String ALICE_NICKNAME = "Alice";
    private static final String BOB_NICKNAME = "Bob";
    private static final String CARLA_NICKNAME = "Carla";
    private static final String FIRST_NICKNAME = "First";
    private static final String SECOND_NICKNAME = "Second";

    /**
     * Creates a mocked player configured with hunter count and buildings.
     *
     * @param nickname player nickname
     * @param hunterCount number of hunters owned by the player
     * @param buildings buildings owned by the player
     * @return configured mocked player
     */
    private PlayerInterface createPlayerWithHuntersAndBuildings(
            String nickname,
            int hunterCount,
            List<BuildingInterface> buildings
    ) {
        PlayerInterface player = mock(PlayerInterface.class);
        MyTribeInterface tribe = mock(MyTribeInterface.class);

        when(player.getNickname()).thenReturn(nickname);
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getHunterCount()).thenReturn(hunterCount);
        when(tribe.getBuildings()).thenReturn(new ArrayList<>(buildings));

        return player;
    }

    /**
     * Creates a {@link Hunt} event with the provided winner value.
     *
     * @param winnerValue prestige points awarded per hunter
     * @param eventId event identifier
     * @param era event era
     * @return configured hunt event
     */
    private Hunt createHunt(int winnerValue, int eventId, Era era) {
        return new Hunt(
                false,
                winnerValue,
                UNUSED_LOSER_VALUE,
                ZERO_EFFECT_VALUE,
                eventId,
                era
        );
    }

    @Nested
    @DisplayName("Resolution")
    class ResolutionTest {

        /**
         * Verifies that food equals hunter count and prestige points equal
         * hunter count multiplied by the event winner value.
         */
        @Test
        @DisplayName("resolveEvent_WhenPlayerHasHunters_AddsFoodAndPrestige")
        void resolveEvent_WhenPlayerHasHunters_AddsFoodAndPrestige() {
            // Arrange
            Hunt event = createHunt(STANDARD_WINNER_VALUE, EVENT_ID_BASE, Era.I);
            PlayerInterface player = createPlayerWithHuntersAndBuildings(
                    ALICE_NICKNAME,
                    FOUR_HUNTERS,
                    List.of()
            );

            // Act
            GameEventInterface resolvedEvent = event.resolveEvent(List.of(player));

            // Assert
            verify(player).addFood(FOUR_HUNTERS);
            verify(player).addPP(EXPECTED_FOUR_HUNTERS_PP);
            assertInstanceOf(HuntResolvedEvent.class, resolvedEvent);
        }

        /**
         * Verifies that zero hunters produce zero food and zero prestige points.
         */
        @Test
        @DisplayName("resolveEvent_WhenPlayerHasNoHunters_AddsZeroFoodAndZeroPrestige")
        void resolveEvent_WhenPlayerHasNoHunters_AddsZeroFoodAndZeroPrestige() {
            // Arrange
            Hunt event = createHunt(THREE_HUNTERS, EVENT_ID_BASE + 1, Era.II);
            PlayerInterface player = createPlayerWithHuntersAndBuildings(
                    BOB_NICKNAME,
                    ZERO_HUNTERS,
                    List.of()
            );

            // Act
            event.resolveEvent(List.of(player));

            // Assert
            verify(player).addFood(ZERO_HUNTERS);
            verify(player).addPP(ZERO_EFFECT_VALUE);
        }

        /**
         * Verifies that all building hunt hooks are triggered before rewards are applied.
         */
        @Test
        @DisplayName("resolveEvent_WhenPlayerHasBuildings_TriggersHooksBeforeRewards")
        void resolveEvent_WhenPlayerHasBuildings_TriggersHooksBeforeRewards() {
            // Arrange
            Hunt event = createHunt(STANDARD_WINNER_VALUE, EVENT_ID_BASE + 2, Era.II);
            BuildingInterface firstBuilding = mock(BuildingInterface.class);
            BuildingInterface secondBuilding = mock(BuildingInterface.class);

            PlayerInterface player = createPlayerWithHuntersAndBuildings(
                    CARLA_NICKNAME,
                    THREE_HUNTERS,
                    List.of(firstBuilding, secondBuilding)
            );

            InOrder inOrder = inOrder(firstBuilding, secondBuilding, player);

            // Act
            event.resolveEvent(List.of(player));

            // Assert
            inOrder.verify(firstBuilding).onHunt(player);
            inOrder.verify(secondBuilding).onHunt(player);
            inOrder.verify(player).addFood(THREE_HUNTERS);
            inOrder.verify(player).addPP(EXPECTED_THREE_HUNTERS_PP);
        }

        /**
         * Verifies that multiple players are resolved independently.
         */
        @Test
        @DisplayName("resolveEvent_WhenMultiplePlayers_ResolvesEachPlayerIndependently")
        void resolveEvent_WhenMultiplePlayers_ResolvesEachPlayerIndependently() {
            // Arrange
            Hunt event = new Hunt(
                    true,
                    HIGH_WINNER_VALUE,
                    UNUSED_LOSER_VALUE,
                    ZERO_EFFECT_VALUE,
                    EVENT_ID_BASE + 3,
                    Era.III
            );

            PlayerInterface first = createPlayerWithHuntersAndBuildings(
                    FIRST_NICKNAME,
                    ONE_HUNTER,
                    List.of()
            );

            PlayerInterface second = createPlayerWithHuntersAndBuildings(
                    SECOND_NICKNAME,
                    THREE_HUNTERS,
                    List.of()
            );

            // Act
            event.resolveEvent(List.of(first, second));

            // Assert
            verify(first).addFood(ONE_HUNTER);
            verify(first).addPP(HIGH_WINNER_VALUE);

            verify(second).addFood(THREE_HUNTERS);
            verify(second).addPP(EXPECTED_THREE_HUNTERS_HIGH_PP);
        }

        /**
         * Verifies that a negative winner value decreases prestige points while
         * still increasing food by hunter count.
         */
        @Test
        @DisplayName("resolveEvent_WhenWinnerValueIsNegative_DecreasesPrestigeButAddsFood")
        void resolveEvent_WhenWinnerValueIsNegative_DecreasesPrestigeButAddsFood() {
            // Arrange
            Hunt event = createHunt(NEGATIVE_WINNER_VALUE, EVENT_ID_BASE + 4, Era.I);
            PlayerInterface player = createPlayerWithHuntersAndBuildings(
                    ALICE_NICKNAME,
                    THREE_HUNTERS,
                    List.of()
            );

            // Act
            event.resolveEvent(List.of(player));

            // Assert
            verify(player).addFood(THREE_HUNTERS);
            verify(player).addPP(EXPECTED_NEGATIVE_PP);
        }

        /**
         * Verifies that resolving the event with no players still returns the
         * expected resolved event type.
         */
        @Test
        @DisplayName("resolveEvent_WhenPlayerListIsEmpty_ReturnsResolvedEvent")
        void resolveEvent_WhenPlayerListIsEmpty_ReturnsResolvedEvent() {
            // Arrange
            Hunt event = createHunt(STANDARD_WINNER_VALUE, EVENT_ID_BASE + 5, Era.I);

            // Act
            GameEventInterface resolvedEvent = event.resolveEvent(List.of());

            // Assert
            assertInstanceOf(HuntResolvedEvent.class, resolvedEvent);
        }
    }
}