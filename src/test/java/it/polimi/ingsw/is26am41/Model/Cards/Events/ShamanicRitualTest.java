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

/**
 * Unit tests for {@link ShamanicRitual}.
 *
 * <p>Covers winner and loser resolution, shaman-related bonuses, immunity,
 * tie handling, single-player edge cases, and empty-player-list behavior.</p>
 */
class ShamanicRitualTest {

    private static final int WINNER_REWARD = 4;
    private static final int LOSER_PENALTY = -2;
    private static final int NO_EFFECT_VALUE = 0;

    private static final int DOUBLED_WINNER_REWARD = 8;
    private static final int TIED_WINNER_REWARD = 3;

    private static final int SHAMAN_STARS_LOW = 1;
    private static final int SHAMAN_STARS_MEDIUM = 3;
    private static final int SHAMAN_STARS_HIGH = 5;
    private static final int SHAMAN_STARS_HIGHEST = 6;

    private static final int EVENT_ID_BASE = 300;

    private static final String WINNER_NICKNAME = "Winner";
    private static final String LOSER_NICKNAME = "Loser";
    private static final String BOOSTED_NICKNAME = "Boosted";
    private static final String NORMAL_NICKNAME = "Normal";
    private static final String IMMUNE_NICKNAME = "Immune";
    private static final String FIRST_NICKNAME = "First";
    private static final String SECOND_NICKNAME = "Second";
    private static final String SOLO_NICKNAME = "Solo";

    /**
     * Creates a mocked player configured for a {@link ShamanicRitual} resolution.
     *
     * @param nickname player nickname
     * @param shamanStars base number of shaman stars
     * @param starBonus whether {@link MyTribe.AddedValue#SHAMAN_STARS_BONUS} is active
     * @param doubleWin whether {@link MyTribe.AddedValue#SHAMAN_DOUBLE_WIN} is active
     * @param immunity whether {@link MyTribe.AddedValue#SHAMAN_IMMUNITY} is active
     * @return configured mocked player
     */
    private PlayerInterface createPlayer(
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

    /**
     * Creates a standard {@link ShamanicRitual} event.
     *
     * @param id event identifier
     * @param era event era
     * @return configured ritual event
     */
    private ShamanicRitual createEvent(int id, Era era) {
        return new ShamanicRitual(
                false,
                WINNER_REWARD,
                LOSER_PENALTY,
                NO_EFFECT_VALUE,
                id,
                era
        );
    }

    /**
     * Creates a {@link ShamanicRitual} event with a custom winner reward.
     *
     * @param winnerReward reward assigned to winners
     * @param id event identifier
     * @param era event era
     * @return configured ritual event
     */
    private ShamanicRitual createEventWithWinnerReward(int winnerReward, int id, Era era) {
        return new ShamanicRitual(
                false,
                winnerReward,
                LOSER_PENALTY,
                NO_EFFECT_VALUE,
                id,
                era
        );
    }

    @Nested
    @DisplayName("Resolution")
    class ResolutionTest {

        /**
         * Verifies that the highest-stars player receives the winner reward
         * and the lowest-stars player receives the loser penalty.
         */
        @Test
        @DisplayName("resolveEvent_WhenPlayersHaveDifferentStars_AwardsWinnerAndPenalizesLoser")
        void resolveEvent_WhenPlayersHaveDifferentStars_AwardsWinnerAndPenalizesLoser() {
            // Arrange
            ShamanicRitual event = createEvent(EVENT_ID_BASE, Era.I);
            PlayerInterface winner = createPlayer(WINNER_NICKNAME, SHAMAN_STARS_HIGH, false, false, false);
            PlayerInterface loser = createPlayer(LOSER_NICKNAME, 2, false, false, false);

            // Act
            GameEventInterface resolvedEvent = event.resolveEvent(List.of(winner, loser));

            // Assert
            verify(winner).addPP(WINNER_REWARD);
            verify(loser).addPP(LOSER_PENALTY);
            assertInstanceOf(ShamanicRitualResolvedEvent.class, resolvedEvent);
        }

        /**
         * Verifies that the shaman stars bonus is applied before players are compared.
         */
        @Test
        @DisplayName("resolveEvent_WhenPlayerHasStarsBonus_AppliesBonusBeforeComparison")
        void resolveEvent_WhenPlayerHasStarsBonus_AppliesBonusBeforeComparison() {
            // Arrange
            ShamanicRitual event = createEvent(EVENT_ID_BASE + 1, Era.II);
            PlayerInterface boostedWinner =
                    createPlayer(BOOSTED_NICKNAME, SHAMAN_STARS_MEDIUM, true, false, false);
            PlayerInterface normalLoser =
                    createPlayer(NORMAL_NICKNAME, SHAMAN_STARS_HIGH, false, false, false);

            // Act
            event.resolveEvent(List.of(boostedWinner, normalLoser));

            // Assert
            verify(boostedWinner).addPP(WINNER_REWARD);
            verify(normalLoser).addPP(LOSER_PENALTY);
        }

        /**
         * Verifies that the double-win effect doubles only the winner reward.
         */
        @Test
        @DisplayName("resolveEvent_WhenWinnerHasDoubleWin_DoublesOnlyWinnerReward")
        void resolveEvent_WhenWinnerHasDoubleWin_DoublesOnlyWinnerReward() {
            // Arrange
            ShamanicRitual event = createEvent(EVENT_ID_BASE + 2, Era.II);
            PlayerInterface winner =
                    createPlayer(WINNER_NICKNAME, SHAMAN_STARS_HIGHEST, false, true, false);
            PlayerInterface loser =
                    createPlayer(LOSER_NICKNAME, SHAMAN_STARS_LOW, false, false, false);

            // Act
            event.resolveEvent(List.of(winner, loser));

            // Assert
            verify(winner).addPP(DOUBLED_WINNER_REWARD);
            verify(loser).addPP(LOSER_PENALTY);
        }

        /**
         * Verifies that immunity prevents the loser penalty from being applied.
         */
        @Test
        @DisplayName("resolveEvent_WhenLoserHasImmunity_DoesNotApplyLoserPenalty")
        void resolveEvent_WhenLoserHasImmunity_DoesNotApplyLoserPenalty() {
            // Arrange
            ShamanicRitual event = createEvent(EVENT_ID_BASE + 3, Era.III);
            PlayerInterface winner =
                    createPlayer(WINNER_NICKNAME, SHAMAN_STARS_HIGH, false, false, false);
            PlayerInterface immuneLoser =
                    createPlayer(IMMUNE_NICKNAME, SHAMAN_STARS_LOW, false, false, true);

            // Act
            event.resolveEvent(List.of(winner, immuneLoser));

            // Assert
            verify(winner).addPP(WINNER_REWARD);
            verify(immuneLoser, never()).addPP(anyInt());
        }

        /**
         * Verifies that all players tied for maximum stars receive the winner reward.
         */
        @Test
        @DisplayName("resolveEvent_WhenMultiplePlayersTieForMaxStars_RewardsAllWinners")
        void resolveEvent_WhenMultiplePlayersTieForMaxStars_RewardsAllWinners() {
            // Arrange
            ShamanicRitual event =
                    createEventWithWinnerReward(TIED_WINNER_REWARD, EVENT_ID_BASE + 4, Era.III);
            PlayerInterface first =
                    createPlayer(FIRST_NICKNAME, 4, false, false, false);
            PlayerInterface second =
                    createPlayer(SECOND_NICKNAME, 4, false, false, false);
            PlayerInterface loser =
                    createPlayer(LOSER_NICKNAME, SHAMAN_STARS_LOW, false, false, false);

            // Act
            event.resolveEvent(List.of(first, second, loser));

            // Assert
            verify(first).addPP(TIED_WINNER_REWARD);
            verify(second).addPP(TIED_WINNER_REWARD);
            verify(loser).addPP(LOSER_PENALTY);
        }

        /**
         * Verifies that all players tied for minimum stars receive the loser penalty,
         * except players protected by immunity.
         */
        @Test
        @DisplayName("resolveEvent_WhenMultiplePlayersTieForMinStars_PenalizesOnlyNonImmuneLosers")
        void resolveEvent_WhenMultiplePlayersTieForMinStars_PenalizesOnlyNonImmuneLosers() {
            // Arrange
            ShamanicRitual event =
                    createEventWithWinnerReward(TIED_WINNER_REWARD, EVENT_ID_BASE + 5, Era.I);
            PlayerInterface winner =
                    createPlayer(WINNER_NICKNAME, SHAMAN_STARS_HIGH, false, false, false);
            PlayerInterface firstLoser =
                    createPlayer("FirstLoser", SHAMAN_STARS_LOW, false, false, false);
            PlayerInterface immuneLoser =
                    createPlayer("ImmuneLoser", SHAMAN_STARS_LOW, false, false, true);

            // Act
            event.resolveEvent(List.of(winner, firstLoser, immuneLoser));

            // Assert
            verify(winner).addPP(TIED_WINNER_REWARD);
            verify(firstLoser).addPP(LOSER_PENALTY);
            verify(immuneLoser, never()).addPP(anyInt());
        }

        /**
         * Verifies the current single-player behavior: a non-immune player is both
         * winner and loser and therefore receives both score changes.
         */
        @Test
        @DisplayName("resolveEvent_WhenSinglePlayerIsNotImmune_AppliesWinnerRewardAndLoserPenalty")
        void resolveEvent_WhenSinglePlayerIsNotImmune_AppliesWinnerRewardAndLoserPenalty() {
            // Arrange
            ShamanicRitual event = createEvent(EVENT_ID_BASE + 6, Era.I);
            PlayerInterface solo =
                    createPlayer(SOLO_NICKNAME, SHAMAN_STARS_MEDIUM, false, false, false);

            // Act
            event.resolveEvent(List.of(solo));

            // Assert
            ArgumentCaptor<Integer> ppCaptor = ArgumentCaptor.forClass(Integer.class);
            verify(solo, times(2)).addPP(ppCaptor.capture());
            assertEquals(List.of(WINNER_REWARD, LOSER_PENALTY), ppCaptor.getAllValues());
        }

        /**
         * Verifies that a single immune player receives only the winner reward.
         */
        @Test
        @DisplayName("resolveEvent_WhenSinglePlayerIsImmune_AppliesOnlyWinnerReward")
        void resolveEvent_WhenSinglePlayerIsImmune_AppliesOnlyWinnerReward() {
            // Arrange
            ShamanicRitual event = createEvent(EVENT_ID_BASE + 7, Era.I);
            PlayerInterface solo =
                    createPlayer(SOLO_NICKNAME, SHAMAN_STARS_MEDIUM, false, false, true);

            // Act
            event.resolveEvent(List.of(solo));

            // Assert
            verify(solo).addPP(WINNER_REWARD);
            verify(solo, never()).addPP(LOSER_PENALTY);
        }

        /**
         * Verifies that resolving the event with no players still returns the expected event type.
         */
        @Test
        @DisplayName("resolveEvent_WhenPlayerListIsEmpty_ReturnsResolvedEvent")
        void resolveEvent_WhenPlayerListIsEmpty_ReturnsResolvedEvent() {
            // Arrange
            ShamanicRitual event = createEvent(EVENT_ID_BASE + 8, Era.I);

            // Act
            GameEventInterface resolvedEvent = event.resolveEvent(List.of());

            // Assert
            assertInstanceOf(ShamanicRitualResolvedEvent.class, resolvedEvent);
        }
    }
}