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
import org.mockito.InOrder;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link CavePainting}.
 *
 * <p>Covers winner and loser scoring, artist-threshold boundaries,
 * zero-value edge cases, cave-painting building hooks, multiple-player
 * resolution, and empty-player-list behavior.</p>
 */
class CavePaintingTest {

    private static final int STANDARD_WINNER_PP = 3;
    private static final int STANDARD_LOSER_PP = -2;
    private static final int STANDARD_MIN_ARTISTS_TO_WIN = 2;

    private static final int HIGH_WINNER_PP = 5;
    private static final int HIGH_LOSER_PP = -1;
    private static final int HIGH_MIN_ARTISTS_TO_WIN = 3;

    private static final int ZERO_ARTISTS = 0;
    private static final int ONE_ARTIST = 1;
    private static final int TWO_ARTISTS = 2;
    private static final int THREE_ARTISTS = 3;
    private static final int FOUR_ARTISTS = 4;

    private static final int EXPECTED_FOUR_ARTISTS_PP = 12;
    private static final int EXPECTED_THREE_ARTISTS_HIGH_PP = 15;
    private static final int EXPECTED_TWO_ARTISTS_PP = 4;
    private static final int EXPECTED_THREE_ARTISTS_PP = 6;
    private static final int ZERO_PP = 0;

    private static final int EVENT_ID_BASE = 100;

    private static final String ALICE_NICKNAME = "Alice";
    private static final String BOB_NICKNAME = "Bob";
    private static final String CARLA_NICKNAME = "Carla";
    private static final String ZERO_NICKNAME = "Zero";
    private static final String DARIO_NICKNAME = "Dario";
    private static final String WINNER_NICKNAME = "Winner";
    private static final String LOSER_NICKNAME = "Loser";

    /**
     * Creates a mocked player configured with artist count and buildings.
     *
     * @param nickname player nickname
     * @param artistCount number of artists owned by the player
     * @param buildings buildings owned by the player
     * @return configured mocked player
     */
    private PlayerInterface createPlayerWithArtistsAndBuildings(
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

    /**
     * Creates a standard {@link CavePainting} event.
     *
     * @param eventId event identifier
     * @param era event era
     * @return configured cave-painting event
     */
    private CavePainting createStandardEvent(int eventId, Era era) {
        return new CavePainting(
                false,
                STANDARD_WINNER_PP,
                STANDARD_LOSER_PP,
                STANDARD_MIN_ARTISTS_TO_WIN,
                eventId,
                era
        );
    }

    /**
     * Creates a {@link CavePainting} event with custom scoring values.
     *
     * @param isFinal whether the event is final
     * @param winnerPP prestige points multiplied by artist count on win
     * @param loserPP prestige points applied on loss
     * @param minArtistsToWin minimum artists required to win
     * @param eventId event identifier
     * @param era event era
     * @return configured cave-painting event
     */
    private CavePainting createEvent(
            boolean isFinal,
            int winnerPP,
            int loserPP,
            int minArtistsToWin,
            int eventId,
            Era era
    ) {
        return new CavePainting(isFinal, winnerPP, loserPP, minArtistsToWin, eventId, era);
    }

    @Nested
    @DisplayName("Resolution")
    class ResolutionTest {

        /**
         * Verifies that a player reaching the artist threshold receives
         * artist count multiplied by winner prestige points.
         */
        @Test
        @DisplayName("resolveEvent_WhenArtistThresholdIsReached_AwardsWinnerPoints")
        void resolveEvent_WhenArtistThresholdIsReached_AwardsWinnerPoints() {
            // Arrange
            CavePainting event = createStandardEvent(EVENT_ID_BASE, Era.I);
            PlayerInterface player = createPlayerWithArtistsAndBuildings(
                    ALICE_NICKNAME,
                    FOUR_ARTISTS,
                    List.of()
            );

            // Act
            GameEventInterface resolvedEvent = event.resolveEvent(List.of(player));

            // Assert
            verify(player).addPP(EXPECTED_FOUR_ARTISTS_PP);
            assertInstanceOf(CavePaintingResolvedEvent.class, resolvedEvent);
        }

        /**
         * Verifies that a player below the artist threshold receives loser prestige points.
         */
        @Test
        @DisplayName("resolveEvent_WhenArtistThresholdIsNotReached_AwardsLoserPoints")
        void resolveEvent_WhenArtistThresholdIsNotReached_AwardsLoserPoints() {
            // Arrange
            CavePainting event = createEvent(
                    false,
                    STANDARD_WINNER_PP,
                    STANDARD_LOSER_PP,
                    HIGH_MIN_ARTISTS_TO_WIN,
                    EVENT_ID_BASE + 1,
                    Era.I
            );
            PlayerInterface player = createPlayerWithArtistsAndBuildings(
                    BOB_NICKNAME,
                    TWO_ARTISTS,
                    List.of()
            );

            // Act
            event.resolveEvent(List.of(player));

            // Assert
            verify(player).addPP(STANDARD_LOSER_PP);
        }

        /**
         * Verifies that an artist count exactly equal to the threshold is treated as a win.
         */
        @Test
        @DisplayName("resolveEvent_WhenArtistCountEqualsThreshold_TreatsPlayerAsWinner")
        void resolveEvent_WhenArtistCountEqualsThreshold_TreatsPlayerAsWinner() {
            // Arrange
            CavePainting event = createEvent(
                    false,
                    HIGH_WINNER_PP,
                    HIGH_LOSER_PP,
                    HIGH_MIN_ARTISTS_TO_WIN,
                    EVENT_ID_BASE + 2,
                    Era.II
            );
            PlayerInterface player = createPlayerWithArtistsAndBuildings(
                    CARLA_NICKNAME,
                    THREE_ARTISTS,
                    List.of()
            );

            // Act
            event.resolveEvent(List.of(player));

            // Assert
            verify(player).addPP(EXPECTED_THREE_ARTISTS_HIGH_PP);
        }

        /**
         * Verifies that zero artists with a zero threshold is a winning case with zero points.
         */
        @Test
        @DisplayName("resolveEvent_WhenZeroArtistsAndZeroThreshold_AddsZeroWinnerPoints")
        void resolveEvent_WhenZeroArtistsAndZeroThreshold_AddsZeroWinnerPoints() {
            // Arrange
            CavePainting event = createEvent(
                    false,
                    4,
                    STANDARD_LOSER_PP,
                    ZERO_ARTISTS,
                    EVENT_ID_BASE + 3,
                    Era.I
            );
            PlayerInterface player = createPlayerWithArtistsAndBuildings(
                    ZERO_NICKNAME,
                    ZERO_ARTISTS,
                    List.of()
            );

            // Act
            event.resolveEvent(List.of(player));

            // Assert
            verify(player).addPP(ZERO_PP);
        }

        /**
         * Verifies that every cave-painting building hook is triggered before scoring.
         */
        @Test
        @DisplayName("resolveEvent_WhenPlayerHasBuildings_TriggersHooksBeforeScoring")
        void resolveEvent_WhenPlayerHasBuildings_TriggersHooksBeforeScoring() {
            // Arrange
            CavePainting event = createEvent(
                    false,
                    TWO_ARTISTS,
                    HIGH_LOSER_PP,
                    ONE_ARTIST,
                    EVENT_ID_BASE + 4,
                    Era.II
            );

            BuildingInterface firstBuilding = mock(BuildingInterface.class);
            BuildingInterface secondBuilding = mock(BuildingInterface.class);
            PlayerInterface player = createPlayerWithArtistsAndBuildings(
                    DARIO_NICKNAME,
                    TWO_ARTISTS,
                    List.of(firstBuilding, secondBuilding)
            );

            InOrder inOrder = inOrder(firstBuilding, secondBuilding, player);

            // Act
            event.resolveEvent(List.of(player));

            // Assert
            inOrder.verify(firstBuilding).onCavePainting(player);
            inOrder.verify(secondBuilding).onCavePainting(player);
            inOrder.verify(player).addPP(EXPECTED_TWO_ARTISTS_PP);
        }

        /**
         * Verifies that multiple players are resolved independently.
         */
        @Test
        @DisplayName("resolveEvent_WhenMultiplePlayers_ResolvesEachPlayerIndependently")
        void resolveEvent_WhenMultiplePlayers_ResolvesEachPlayerIndependently() {
            // Arrange
            CavePainting event = createEvent(
                    true,
                    TWO_ARTISTS,
                    -3,
                    TWO_ARTISTS,
                    EVENT_ID_BASE + 5,
                    Era.III
            );

            PlayerInterface winner = createPlayerWithArtistsAndBuildings(
                    WINNER_NICKNAME,
                    THREE_ARTISTS,
                    List.of()
            );
            PlayerInterface loser = createPlayerWithArtistsAndBuildings(
                    LOSER_NICKNAME,
                    ONE_ARTIST,
                    List.of()
            );

            // Act
            GameEventInterface resolvedEvent = event.resolveEvent(List.of(winner, loser));

            // Assert
            verify(winner).addPP(EXPECTED_THREE_ARTISTS_PP);
            verify(loser).addPP(-3);
            assertInstanceOf(CavePaintingResolvedEvent.class, resolvedEvent);
        }

        /**
         * Verifies that resolving the event with no players still returns the
         * expected resolved event type.
         */
        @Test
        @DisplayName("resolveEvent_WhenPlayerListIsEmpty_ReturnsResolvedEvent")
        void resolveEvent_WhenPlayerListIsEmpty_ReturnsResolvedEvent() {
            // Arrange
            CavePainting event = createEvent(
                    false,
                    TWO_ARTISTS,
                    HIGH_LOSER_PP,
                    ONE_ARTIST,
                    EVENT_ID_BASE + 6,
                    Era.I
            );

            // Act
            GameEventInterface resolvedEvent = event.resolveEvent(List.of());

            // Assert
            assertInstanceOf(CavePaintingResolvedEvent.class, resolvedEvent);
        }
    }
}