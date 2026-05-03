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

class SustenanceTest {

    private PlayerInterface player(
            String nickname,
            int food,
            int totalCharacters,
            int gatherersDiscount,
            int sustenanceDiscount,
            List<BuildingInterface> buildings
    ) {
        PlayerInterface player = mock(PlayerInterface.class);
        MyTribeInterface tribe = mock(MyTribeInterface.class);

        when(player.getNickname()).thenReturn(nickname);
        when(player.getFood()).thenReturn(food);
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getTotCount()).thenReturn(totalCharacters);
        when(tribe.getGatherersDiscount()).thenReturn(gatherersDiscount);
        when(tribe.getSusDiscount()).thenReturn(sustenanceDiscount);
        when(tribe.getBuildings()).thenReturn(new ArrayList<>(buildings));

        return player;
    }

    @Nested
    @DisplayName("Row interaction")
    class RowInteractionTest {

        @Test
        @DisplayName("addToRow delegates to CardRowInterface.addSustenanceCard")
        void addToRowDelegatesToSustenanceRow() {
            Sustenance sustenance = new Sustenance(false, 0, -2, 0, 400, Era.I);
            CardRowInterface row = mock(CardRowInterface.class);

            sustenance.addToRow(row);

            verify(row).addSustenanceCard(sustenance);
            verifyNoMoreInteractions(row);
        }
    }

    @Nested
    @DisplayName("Resolution")
    class ResolutionTest {

        @Test
        @DisplayName("resolveEvent makes player pay full sustenance when food is enough")
        void resolveEventMakesPlayerPayWhenFoodIsEnough() {
            Sustenance event = new Sustenance(false, 0, -2, 0, 401, Era.I);
            PlayerInterface player = player("Alice", 8, 5, 1, 1, List.of());

            GameEventInterface resolvedEvent = event.resolveEvent(List.of(player));

            verify(player).addFood(-3);
            verify(player, never()).addPP(anyInt());
            assertInstanceOf(SustenanceResolvedEvent.class, resolvedEvent);
        }

        @Test
        @DisplayName("resolveEvent accepts exact available food")
        void resolveEventAcceptsExactAvailableFood() {
            Sustenance event = new Sustenance(false, 0, -2, 0, 402, Era.I);
            PlayerInterface player = player("Bob", 4, 5, 1, 0, List.of());

            event.resolveEvent(List.of(player));

            verify(player).addFood(-4);
            verify(player, never()).addPP(anyInt());
        }

        @Test
        @DisplayName("resolveEvent consumes all food and applies penalty for unfed characters")
        void resolveEventConsumesAllFoodAndAppliesPenalty() {
            Sustenance event = new Sustenance(false, 0, -3, 0, 403, Era.II);
            PlayerInterface player = player("Carla", 2, 6, 1, 1, List.of());

            event.resolveEvent(List.of(player));

            verify(player).addFood(-2);
            verify(player).addPP(-6);
        }

        @Test
        @DisplayName("resolveEvent pays zero when discounts cover all characters")
        void resolveEventPaysZeroWhenDiscountsCoverAllCharacters() {
            Sustenance event = new Sustenance(false, 0, -2, 0, 404, Era.II);
            PlayerInterface player = player("Dario", 0, 3, 2, 5, List.of());

            event.resolveEvent(List.of(player));

            verify(player).addFood(0);
            verify(player, never()).addPP(anyInt());
        }

        @Test
        @DisplayName("resolveEvent triggers every sustenance building hook before calculating cost")
        void resolveEventTriggersBuildingHooksBeforeCostCalculation() {
            Sustenance event = new Sustenance(false, 0, -2, 0, 405, Era.III);

            BuildingInterface firstBuilding = mock(BuildingInterface.class);
            BuildingInterface secondBuilding = mock(BuildingInterface.class);

            PlayerInterface player = player(
                    "Eva",
                    5,
                    4,
                    1,
                    0,
                    List.of(firstBuilding, secondBuilding)
            );

            event.resolveEvent(List.of(player));

            verify(firstBuilding).onSustenance(player);
            verify(secondBuilding).onSustenance(player);
            verify(player).addFood(-3);
        }

        @Test
        @DisplayName("resolveEvent resolves multiple players independently")
        void resolveEventResolvesMultiplePlayersIndependently() {
            Sustenance event = new Sustenance(false, 0, -2, 0, 406, Era.III);

            PlayerInterface fedPlayer = player("Fed", 10, 4, 1, 1, List.of());
            PlayerInterface unfedPlayer = player("Unfed", 1, 5, 0, 1, List.of());

            event.resolveEvent(List.of(fedPlayer, unfedPlayer));

            verify(fedPlayer).addFood(-2);
            verify(fedPlayer, never()).addPP(anyInt());

            verify(unfedPlayer).addFood(-1);
            verify(unfedPlayer).addPP(-6);
        }

        @Test
        @DisplayName("negative loser value penalizes one PP value for each unfed character")
        void negativeLoserValuePenalizesUnfedCharacters() {
            Sustenance event = new Sustenance(false, 0, -4, 0, 407, Era.I);
            PlayerInterface player = player("Poor", 1, 4, 0, 0, List.of());

            event.resolveEvent(List.of(player));

            verify(player).addFood(-1);
            verify(player).addPP(-12);
        }

        @Test
        @DisplayName("resolveEvent with empty player list returns a SustenanceResolvedEvent")
        void resolveEventWithEmptyPlayerListReturnsResolvedEvent() {
            Sustenance event = new Sustenance(false, 0, -2, 0, 408, Era.I);

            GameEventInterface resolvedEvent = event.resolveEvent(List.of());

            assertInstanceOf(SustenanceResolvedEvent.class, resolvedEvent);
        }
    }
}