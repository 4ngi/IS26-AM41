package it.polimi.ingsw.is26am41.Model.Cards.Events;

import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.CavePaintingResolvedEvent;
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

class CavePaintingTest {

    private PlayerInterface playerWithArtistsAndBuildings(
            String nickname,
            int artistCount,
            List<BuildingInterface> buildings
    ) {
        PlayerInterface player = mock(PlayerInterface.class);
        MyTribeInterface tribe = mock(MyTribeInterface.class);

        when(player.getNickname()).thenReturn(nickname);
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getArtistCount()).thenReturn(artistCount);
        when(tribe.getBuildings()).thenReturn(new ArrayList<>(buildings));

        return player;
    }

    @Nested
    @DisplayName("Resolution")
    class ResolutionTest {

        @Test
        @DisplayName("resolveEvent awards artist count times winner PP when artist threshold is reached")
        void resolveEventAwardsWinnerPointsWhenThresholdIsReached() {
            CavePainting event = new CavePainting(false, 3, -2, 2, 100, Era.I);
            PlayerInterface player = playerWithArtistsAndBuildings("Alice", 4, List.of());

            GameEventInterface resolvedEvent = event.resolveEvent(List.of(player));

            verify(player).addPP(12);
            assertInstanceOf(CavePaintingResolvedEvent.class, resolvedEvent);
        }

        @Test
        @DisplayName("resolveEvent awards loser PP when artist threshold is not reached")
        void resolveEventAwardsLoserPointsWhenThresholdIsNotReached() {
            CavePainting event = new CavePainting(false, 3, -2, 3, 101, Era.I);
            PlayerInterface player = playerWithArtistsAndBuildings("Bob", 2, List.of());

            event.resolveEvent(List.of(player));

            verify(player).addPP(-2);
        }

        @Test
        @DisplayName("artist count equal to threshold is treated as a win")
        void artistCountEqualToThresholdIsTreatedAsWin() {
            CavePainting event = new CavePainting(false, 5, -1, 3, 102, Era.II);
            PlayerInterface player = playerWithArtistsAndBuildings("Carla", 3, List.of());

            event.resolveEvent(List.of(player));

            verify(player).addPP(15);
        }

        @Test
        @DisplayName("zero artists with zero threshold produces a winning result with zero PP")
        void zeroArtistsWithZeroThresholdProducesWinningResultWithZeroPoints() {
            CavePainting event = new CavePainting(false, 4, -2, 0, 103, Era.I);
            PlayerInterface player = playerWithArtistsAndBuildings("Zero", 0, List.of());

            event.resolveEvent(List.of(player));

            verify(player).addPP(0);
        }

        @Test
        @DisplayName("resolveEvent triggers every cave-painting building hook before scoring")
        void resolveEventTriggersEveryBuildingHookBeforeScoring() {
            CavePainting event = new CavePainting(false, 2, -1, 1, 104, Era.II);

            BuildingInterface firstBuilding = mock(BuildingInterface.class);
            BuildingInterface secondBuilding = mock(BuildingInterface.class);
            PlayerInterface player = playerWithArtistsAndBuildings(
                    "Dario",
                    2,
                    List.of(firstBuilding, secondBuilding)
            );

            event.resolveEvent(List.of(player));

            verify(firstBuilding).onCavePainting(player);
            verify(secondBuilding).onCavePainting(player);
            verify(player).addPP(4);
        }

        @Test
        @DisplayName("resolveEvent resolves multiple players independently")
        void resolveEventResolvesMultiplePlayersIndependently() {
            CavePainting event = new CavePainting(true, 2, -3, 2, 105, Era.III);

            PlayerInterface winner = playerWithArtistsAndBuildings("Winner", 3, List.of());
            PlayerInterface loser = playerWithArtistsAndBuildings("Loser", 1, List.of());

            GameEventInterface resolvedEvent = event.resolveEvent(List.of(winner, loser));

            verify(winner).addPP(6);
            verify(loser).addPP(-3);
            assertInstanceOf(CavePaintingResolvedEvent.class, resolvedEvent);
        }

        @Test
        @DisplayName("resolveEvent with empty player list returns a CavePaintingResolvedEvent")
        void resolveEventWithEmptyPlayerListReturnsResolvedEvent() {
            CavePainting event = new CavePainting(false, 2, -1, 1, 106, Era.I);

            GameEventInterface resolvedEvent = event.resolveEvent(List.of());

            assertInstanceOf(CavePaintingResolvedEvent.class, resolvedEvent);
        }
    }
}