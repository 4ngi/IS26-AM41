package it.polimi.ingsw.is26am41.Model.Cards.Events;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.SustenanceResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the {@link Sustenance} event card class.
 *
 * <p>Covers the two public behaviors of {@link Sustenance}:
 * <ul>
 *   <li>{@code addToRow} — delegates to {@link CardRowInterface#addSustenanceCard}</li>
 *   <li>{@code resolveEvent} — computes food cost and PP penalty for every player
 *       based on their character count, gatherer discount, sustenance discount,
 *       and available food; triggers building hooks before the calculation.</li>
 * </ul>
 *
 * <p>Player mocks are built via the {@link #player} factory method to keep
 * each test focused on the scenario under assertion. Mockito strict-stub mode
 * is not enforced here because mocks are created manually (not via
 * {@code @Mock}), so unused stubs in the factory do not cause failures.</p>
 */
class SustenanceTest {

    // ================================================================== constants

    /** Era used in row-interaction tests (value is irrelevant to the assertion). */
    private static final Era   ERA_I             = Era.I;

    /** Era used in resolution tests that require a specific era. */
    private static final Era   ERA_II            = Era.II;

    /** Era used in resolution tests that require a later era. */
    private static final Era   ERA_III           = Era.III;

    /**
     * {@code loserPP} value that penalizes {@code -2} PP per unfed character.
     * The {@link Sustenance} constructor accepts a {@code loserPP} parameter
     * that is multiplied by the number of unfed characters to compute the penalty.
     */
    private static final int LOSER_PP_MINUS_2   = -2;

    /** {@code loserPP} value used in the heavy-penalty test. */
    private static final int LOSER_PP_MINUS_3   = -3;

    /** {@code loserPP} value used in the very-heavy-penalty test. */
    private static final int LOSER_PP_MINUS_4   = -4;

    // ================================================================== player factory

    /**
     * Creates a fully-stubbed {@link PlayerInterface} mock for use in
     * {@code resolveEvent} tests.
     *
     * @param nickname          the player's nickname
     * @param food              current food amount
     * @param totalCharacters   total character count in the tribe
     * @param gatherersDiscount food discount granted by gatherers
     * @param sustenanceDiscount additional food discount from buildings/effects
     * @param buildings         list of buildings whose {@code onSustenance} hooks fire
     * @return a configured {@link PlayerInterface} mock
     */
    private PlayerInterface player(
            String nickname,
            int food,
            int totalCharacters,
            int gatherersDiscount,
            int sustenanceDiscount,
            List<BuildingInterface> buildings
    ) {
        PlayerInterface  player = mock(PlayerInterface.class);
        MyTribeInterface tribe  = mock(MyTribeInterface.class);

        when(player.getNickname()).thenReturn(nickname);
        when(player.getFood()).thenReturn(food);
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getTotCount()).thenReturn(totalCharacters);
        when(tribe.getGatherersDiscount()).thenReturn(gatherersDiscount);
        when(tribe.getSusDiscount()).thenReturn(sustenanceDiscount);
        when(tribe.getBuildings()).thenReturn(new ArrayList<>(buildings));

        return player;
    }

    // ================================================================== row interaction

    /**
     * Groups tests that verify how {@link Sustenance} interacts with a card row.
     */
    @Nested
    @DisplayName("Row interaction")
    class RowInteractionTest {

        /**
         * Verifies that {@code addToRow} delegates to
         * {@link CardRowInterface#addSustenanceCard} and performs no other
         * interaction with the row.
         */
        @Test
        @DisplayName("addToRow_WhenCalled_DelegatesToSustenanceRow")
        void addToRow_WhenCalled_DelegatesToSustenanceRow() {
            // Arrange
            Sustenance sustenance = new Sustenance(false, 0, LOSER_PP_MINUS_2, 0, 400, ERA_I);
            CardRowInterface row  = mock(CardRowInterface.class);

            // Act
            sustenance.addToRow(row);

            // Assert
            verify(row).addSustenanceCard(sustenance);
            verifyNoMoreInteractions(row);
        }
    }

    // ================================================================== resolution

    /**
     * Groups tests that verify the {@code resolveEvent} logic: food deduction,
     * PP penalty, building hooks, multi-player resolution, and return type.
     */
    @Nested
    @DisplayName("Resolution")
    class ResolutionTest {

        /**
         * Verifies that a player with enough food pays the full sustenance cost
         * and receives no PP penalty.
         *
         * <p>cost = totCount(5) − gatherersDiscount(1) − susDiscount(1) = 3 food.</p>
         */
        @Test
        @DisplayName("resolveEvent_WhenPlayerHasEnoughFood_PaysFoodAndNoPenalty")
        void resolveEvent_WhenPlayerHasEnoughFood_PaysFoodAndNoPenalty() {
            // Arrange
            Sustenance event = new Sustenance(false, 0, LOSER_PP_MINUS_2, 0, 401, ERA_I);
            PlayerInterface player = player("Alice", 8, 5, 1, 1, List.of());

            // Act
            GameEventInterface result = event.resolveEvent(List.of(player));

            // Assert
            verify(player).addFood(-3);
            verify(player, never()).addPP(anyInt());
            assertInstanceOf(SustenanceResolvedEvent.class, result);
        }

        /**
         * Verifies that a player with food exactly equal to the cost pays in full
         * and receives no PP penalty.
         *
         * <p>cost = totCount(5) − gatherersDiscount(1) − susDiscount(0) = 4 food;
         * player has exactly 4.</p>
         */
        @Test
        @DisplayName("resolveEvent_WhenFoodExactlyEqualsCost_PaysFoodAndNoPenalty")
        void resolveEvent_WhenFoodExactlyEqualsCost_PaysFoodAndNoPenalty() {
            // Arrange
            Sustenance event = new Sustenance(false, 0, LOSER_PP_MINUS_2, 0, 402, ERA_I);
            PlayerInterface player = player("Bob", 4, 5, 1, 0, List.of());

            // Act
            event.resolveEvent(List.of(player));

            // Assert
            verify(player).addFood(-4);
            verify(player, never()).addPP(anyInt());
        }

        /**
         * Verifies that when a player cannot afford the full cost, all their food
         * is consumed and a PP penalty is applied for each unfed character.
         *
         * <p>cost = totCount(6) − gatherersDiscount(1) − susDiscount(1) = 4;
         * player has 2 food → 2 unfed characters → penalty = 2 × loserPP(−3) = −6 PP.</p>
         */
        @Test
        @DisplayName("resolveEvent_WhenPlayerCannotAffordFullCost_ConsumesAllFoodAndAppliesPenalty")
        void resolveEvent_WhenPlayerCannotAffordFullCost_ConsumesAllFoodAndAppliesPenalty() {
            // Arrange
            Sustenance event = new Sustenance(false, 0, LOSER_PP_MINUS_3, 0, 403, ERA_II);
            PlayerInterface player = player("Carla", 2, 6, 1, 1, List.of());

            // Act
            event.resolveEvent(List.of(player));

            // Assert
            verify(player).addFood(-2);
            verify(player).addPP(-6);
        }

        /**
         * Verifies that a player whose combined discounts cover all characters
         * pays zero food and receives no PP penalty.
         *
         * <p>cost = totCount(3) − gatherersDiscount(2) − susDiscount(5) = −4 → clamped to 0.</p>
         */
        @Test
        @DisplayName("resolveEvent_WhenDiscountsCoverAllCharacters_PaysZeroFood")
        void resolveEvent_WhenDiscountsCoverAllCharacters_PaysZeroFood() {
            // Arrange
            Sustenance event = new Sustenance(false, 0, LOSER_PP_MINUS_2, 0, 404, ERA_II);
            PlayerInterface player = player("Dario", 0, 3, 2, 5, List.of());

            // Act
            event.resolveEvent(List.of(player));

            // Assert
            verify(player).addFood(0);
            verify(player, never()).addPP(anyInt());
        }

        /**
         * Verifies that all building {@code onSustenance} hooks are called before
         * the food cost is calculated and deducted.
         */
        @Test
        @DisplayName("resolveEvent_WhenPlayerHasBuildings_TriggersBuildingHooksBeforeCost")
        void resolveEvent_WhenPlayerHasBuildings_TriggersBuildingHooksBeforeCost() {
            // Arrange
            Sustenance event = new Sustenance(false, 0, LOSER_PP_MINUS_2, 0, 405, ERA_III);
            BuildingInterface firstBuilding  = mock(BuildingInterface.class);
            BuildingInterface secondBuilding = mock(BuildingInterface.class);
            PlayerInterface player = player("Eva", 5, 4, 1, 0,
                    List.of(firstBuilding, secondBuilding));

            // Act
            event.resolveEvent(List.of(player));

            // Assert
            verify(firstBuilding).onSustenance(player);
            verify(secondBuilding).onSustenance(player);
            verify(player).addFood(-3);
        }

        /**
         * Verifies that multiple players in the list are each resolved independently
         * with their own food deduction and optional PP penalty.
         */
        @Test
        @DisplayName("resolveEvent_WhenMultiplePlayers_ResolvesEachPlayerIndependently")
        void resolveEvent_WhenMultiplePlayers_ResolvesEachPlayerIndependently() {
            // Arrange
            Sustenance event = new Sustenance(false, 0, LOSER_PP_MINUS_2, 0, 406, ERA_III);
            PlayerInterface fedPlayer   = player("Fed",   10, 4, 1, 1, List.of());
            PlayerInterface unfedPlayer = player("Unfed",  1, 5, 0, 1, List.of());

            // Act
            event.resolveEvent(List.of(fedPlayer, unfedPlayer));

            // Assert – fed player pays food only
            verify(fedPlayer).addFood(-2);
            verify(fedPlayer, never()).addPP(anyInt());

            // Assert – unfed player loses all food and takes PP penalty
            verify(unfedPlayer).addFood(-1);
            verify(unfedPlayer).addPP(-6);
        }

        /**
         * Verifies that a larger {@code loserPP} magnitude correctly multiplies
         * the penalty for each unfed character.
         *
         * <p>cost = totCount(4) − gatherersDiscount(0) − susDiscount(0) = 4;
         * player has 1 food → 3 unfed → penalty = 3 × loserPP(−4) = −12 PP.</p>
         */
        @Test
        @DisplayName("resolveEvent_WhenLargeLoserPP_MultipliesPenaltyPerUnfedCharacter")
        void resolveEvent_WhenLargeLoserPP_MultipliesPenaltyPerUnfedCharacter() {
            // Arrange
            Sustenance event = new Sustenance(false, 0, LOSER_PP_MINUS_4, 0, 407, ERA_I);
            PlayerInterface player = player("Poor", 1, 4, 0, 0, List.of());

            // Act
            event.resolveEvent(List.of(player));

            // Assert
            verify(player).addFood(-1);
            verify(player).addPP(-12);
        }

        /**
         * Verifies that {@code resolveEvent} with an empty player list still returns
         * a {@link SustenanceResolvedEvent} without throwing.
         */
        @Test
        @DisplayName("resolveEvent_WhenNoPlayers_ReturnsResolvedEventWithoutThrowing")
        void resolveEvent_WhenNoPlayers_ReturnsResolvedEventWithoutThrowing() {
            // Arrange
            Sustenance event = new Sustenance(false, 0, LOSER_PP_MINUS_2, 0, 408, ERA_I);

            // Act
            GameEventInterface result = event.resolveEvent(List.of());

            // Assert
            assertInstanceOf(SustenanceResolvedEvent.class, result);
        }
    }
}