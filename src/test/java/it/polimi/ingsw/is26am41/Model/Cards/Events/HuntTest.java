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

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HuntTest {

    private PlayerInterface playerWithHuntersAndBuildings(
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

    @Nested
    @DisplayName("Resolution")
    class ResolutionTest {

        @Test
        @DisplayName("resolveEvent adds food equal to hunters and PP equal to hunters times winner value")
        void resolveEventAddsFoodAndPrestigeFromHunters() {
            Hunt event = new Hunt(false, 2, -1, 0, 200, Era.I);
            PlayerInterface player = playerWithHuntersAndBuildings("Alice", 4, List.of());

            GameEventInterface resolvedEvent = event.resolveEvent(List.of(player));

            verify(player).addFood(4);
            verify(player).addPP(8);
            assertInstanceOf(HuntResolvedEvent.class, resolvedEvent);
        }

        @Test
        @DisplayName("resolveEvent adds zero food and zero PP when player has no hunters")
        void resolveEventAddsZeroValuesWhenPlayerHasNoHunters() {
            Hunt event = new Hunt(false, 3, -1, 0, 201, Era.II);
            PlayerInterface player = playerWithHuntersAndBuildings("Bob", 0, List.of());

            event.resolveEvent(List.of(player));

            verify(player).addFood(0);
            verify(player).addPP(0);
        }

        @Test
        @DisplayName("resolveEvent triggers every hunt building hook before applying rewards")
        void resolveEventTriggersEveryBuildingHookBeforeApplyingRewards() {
            Hunt event = new Hunt(false, 2, -1, 0, 202, Era.II);

            BuildingInterface firstBuilding = mock(BuildingInterface.class);
            BuildingInterface secondBuilding = mock(BuildingInterface.class);
            PlayerInterface player = playerWithHuntersAndBuildings(
                    "Carla",
                    3,
                    List.of(firstBuilding, secondBuilding)
            );

            event.resolveEvent(List.of(player));

            verify(firstBuilding).onHunt(player);
            verify(secondBuilding).onHunt(player);
            verify(player).addFood(3);
            verify(player).addPP(6);
        }

        @Test
        @DisplayName("resolveEvent resolves multiple players independently")
        void resolveEventResolvesMultiplePlayersIndependently() {
            Hunt event = new Hunt(true, 5, -1, 0, 203, Era.III);

            PlayerInterface first = playerWithHuntersAndBuildings("First", 1, List.of());
            PlayerInterface second = playerWithHuntersAndBuildings("Second", 3, List.of());

            event.resolveEvent(List.of(first, second));

            verify(first).addFood(1);
            verify(first).addPP(5);

            verify(second).addFood(3);
            verify(second).addPP(15);
        }

        @Test
        @DisplayName("negative winner value decreases PP while food still increases")
        void negativeWinnerValueDecreasesPrestigeButStillAddsFood() {
            Hunt event = new Hunt(false, -2, -1, 0, 204, Era.I);
            PlayerInterface player = playerWithHuntersAndBuildings("Alice", 3, List.of());

            event.resolveEvent(List.of(player));

            verify(player).addFood(3);
            verify(player).addPP(-6);
        }

        @Test
        @DisplayName("resolveEvent with empty player list returns a HuntResolvedEvent")
        void resolveEventWithEmptyPlayerListReturnsResolvedEvent() {
            Hunt event = new Hunt(false, 2, -1, 0, 205, Era.I);

            GameEventInterface resolvedEvent = event.resolveEvent(List.of());

            assertInstanceOf(HuntResolvedEvent.class, resolvedEvent);
        }
    }
}