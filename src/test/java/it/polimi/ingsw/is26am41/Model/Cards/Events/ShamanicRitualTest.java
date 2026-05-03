package it.polimi.ingsw.is26am41.Model.Cards.Events;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.ShamanicRitualResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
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

class ShamanicRitualTest {

    private PlayerInterface player(
            String nickname,
            int shamanStars,
            boolean starBonus,
            boolean doubleWin,
            boolean immunity
    ) {
        PlayerInterface player = mock(PlayerInterface.class);
        MyTribeInterface tribe = mock(MyTribeInterface.class);

        when(player.getNickname()).thenReturn(nickname);
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getShamanStars()).thenReturn(shamanStars);
        when(tribe.hasAddedValue(MyTribe.AddedValue.SHAMAN_STARS_BONUS)).thenReturn(starBonus);
        when(tribe.hasAddedValue(MyTribe.AddedValue.SHAMAN_DOUBLE_WIN)).thenReturn(doubleWin);
        when(tribe.hasAddedValue(MyTribe.AddedValue.SHAMAN_IMMUNITY)).thenReturn(immunity);

        return player;
    }

    @Nested
    @DisplayName("Resolution")
    class ResolutionTest {

        @Test
        @DisplayName("resolveEvent awards winner points to max-stars player and loser points to min-stars player")
        void resolveEventAwardsWinnerAndLoserPoints() {
            ShamanicRitual event = new ShamanicRitual(false, 4, -2, 0, 300, Era.I);

            PlayerInterface winner = player("Winner", 5, false, false, false);
            PlayerInterface loser = player("Loser", 2, false, false, false);

            GameEventInterface resolvedEvent = event.resolveEvent(List.of(winner, loser));

            verify(winner).addPP(4);
            verify(loser).addPP(-2);
            assertInstanceOf(ShamanicRitualResolvedEvent.class, resolvedEvent);
        }

        @Test
        @DisplayName("SHAMAN_STARS_BONUS adds three stars before comparing players")
        void starBonusIsAppliedBeforeComparingPlayers() {
            ShamanicRitual event = new ShamanicRitual(false, 4, -2, 0, 301, Era.II);

            PlayerInterface boostedWinner = player("Boosted", 3, true, false, false);
            PlayerInterface normalLoser = player("Normal", 5, false, false, false);

            event.resolveEvent(List.of(boostedWinner, normalLoser));

            verify(boostedWinner).addPP(4);
            verify(normalLoser).addPP(-2);
        }

        @Test
        @DisplayName("SHAMAN_DOUBLE_WIN doubles only the winner reward")
        void doubleWinDoublesOnlyWinnerReward() {
            ShamanicRitual event = new ShamanicRitual(false, 4, -2, 0, 302, Era.II);

            PlayerInterface winner = player("Winner", 6, false, true, false);
            PlayerInterface loser = player("Loser", 1, false, false, false);

            event.resolveEvent(List.of(winner, loser));

            verify(winner).addPP(8);
            verify(loser).addPP(-2);
        }

        @Test
        @DisplayName("SHAMAN_IMMUNITY prevents loser penalty")
        void immunityPreventsLoserPenalty() {
            ShamanicRitual event = new ShamanicRitual(false, 4, -2, 0, 303, Era.III);

            PlayerInterface winner = player("Winner", 5, false, false, false);
            PlayerInterface immuneLoser = player("Immune", 1, false, false, true);

            event.resolveEvent(List.of(winner, immuneLoser));

            verify(winner).addPP(4);
            verify(immuneLoser, never()).addPP(anyInt());
        }

        @Test
        @DisplayName("all players tied at maximum stars receive winner reward")
        void tiedWinnersAllReceiveWinnerReward() {
            ShamanicRitual event = new ShamanicRitual(false, 3, -2, 0, 304, Era.III);

            PlayerInterface first = player("First", 4, false, false, false);
            PlayerInterface second = player("Second", 4, false, false, false);
            PlayerInterface loser = player("Loser", 1, false, false, false);

            event.resolveEvent(List.of(first, second, loser));

            verify(first).addPP(3);
            verify(second).addPP(3);
            verify(loser).addPP(-2);
        }

        @Test
        @DisplayName("all players tied at minimum stars receive loser penalty unless immune")
        void tiedLosersAllReceivePenaltyUnlessImmune() {
            ShamanicRitual event = new ShamanicRitual(false, 3, -2, 0, 305, Era.I);

            PlayerInterface winner = player("Winner", 5, false, false, false);
            PlayerInterface firstLoser = player("FirstLoser", 1, false, false, false);
            PlayerInterface immuneLoser = player("ImmuneLoser", 1, false, false, true);

            event.resolveEvent(List.of(winner, firstLoser, immuneLoser));

            verify(winner).addPP(3);
            verify(firstLoser).addPP(-2);
            verify(immuneLoser, never()).addPP(anyInt());
        }

        @Test
        @DisplayName("single non-immune player is both winner and loser according to current rules")
        void singleNonImmunePlayerIsBothWinnerAndLoser() {
            ShamanicRitual event = new ShamanicRitual(false, 4, -2, 0, 306, Era.I);
            PlayerInterface solo = player("Solo", 3, false, false, false);

            event.resolveEvent(List.of(solo));

            ArgumentCaptor<Integer> ppCaptor = ArgumentCaptor.forClass(Integer.class);
            verify(solo, times(2)).addPP(ppCaptor.capture());

            assertEquals(List.of(4, -2), ppCaptor.getAllValues());
        }

        @Test
        @DisplayName("single immune player receives winner reward but no loser penalty")
        void singleImmunePlayerReceivesOnlyWinnerReward() {
            ShamanicRitual event = new ShamanicRitual(false, 4, -2, 0, 307, Era.I);
            PlayerInterface solo = player("Solo", 3, false, false, true);

            event.resolveEvent(List.of(solo));

            verify(solo).addPP(4);
            verify(solo, never()).addPP(-2);
        }

        @Test
        @DisplayName("resolveEvent with empty player list returns a ShamanicRitualResolvedEvent")
        void resolveEventWithEmptyPlayerListReturnsResolvedEvent() {
            ShamanicRitual event = new ShamanicRitual(false, 4, -2, 0, 308, Era.I);

            GameEventInterface resolvedEvent = event.resolveEvent(List.of());

            assertInstanceOf(ShamanicRitualResolvedEvent.class, resolvedEvent);
        }
    }
}