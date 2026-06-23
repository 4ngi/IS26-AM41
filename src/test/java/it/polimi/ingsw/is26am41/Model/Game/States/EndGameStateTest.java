package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Database.LeaderboardEntry;
import it.polimi.ingsw.is26am41.Database.LeaderboardService;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEndedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the {@link EndGameState} class.
 *
 * <p>Covers the complete end-game flow: final building effects, final prestige
 * points, result collection, winner calculation, leaderboard persistence,
 * observer notification, and exceptional leaderboard failure handling.</p>
 */
@ExtendWith(MockitoExtension.class)
class EndGameStateTest {

    /** Mock for the game context used by the state under test. */
    @Mock private Game context;

    /** Mock for the leaderboard persistence service. */
    @Mock private LeaderboardService leaderboardService;

    /** Mock for the first player. */
    @Mock private PlayerInterface firstPlayer;

    /** Mock for the second player. */
    @Mock private PlayerInterface secondPlayer;

    /** Mock for the first player's tribe. */
    @Mock private MyTribeInterface firstTribe;

    /** Mock for the second player's tribe. */
    @Mock private MyTribeInterface secondTribe;

    /** Mock for a building owned by the first player. */
    @Mock private BuildingInterface firstBuilding;

    /** Mock for a building owned by the second player. */
    @Mock private BuildingInterface secondBuilding;

    /** State under test. */
    private EndGameState endGameState;

    /** Game identifier used in emitted events and leaderboard failure logging. */
    private static final int GAME_ID = 42;

    /** Number of players in the tested game. */
    private static final int NUM_PLAYERS = 2;

    /** First player's nickname. */
    private static final String FIRST_PLAYER_NICKNAME = "Alice";

    /** Second player's nickname. */
    private static final String SECOND_PLAYER_NICKNAME = "Bob";

    /** Final prestige-point bonus returned by the first player's tribe. */
    private static final int FIRST_PLAYER_FINAL_PP_BONUS = 7;

    /** Final prestige-point bonus returned by the second player's tribe. */
    private static final int SECOND_PLAYER_FINAL_PP_BONUS = 4;

    /** First player's final prestige points after bonuses. */
    private static final int FIRST_PLAYER_TOTAL_PP = 19;

    /** Second player's final prestige points after bonuses. */
    private static final int SECOND_PLAYER_TOTAL_PP = 12;

    /** First player's final food amount. */
    private static final int FIRST_PLAYER_FOOD = 5;

    /** Second player's final food amount. */
    private static final int SECOND_PLAYER_FOOD = 8;

    /** First player's leaderboard position. */
    private static final int FIRST_PLAYER_POSITION = 1;

    /** Second player's leaderboard position. */
    private static final int SECOND_PLAYER_POSITION = 2;

    /** Ordered list of players returned by the game context. */
    private ArrayList<PlayerInterface> players;

    /**
     * Creates a fresh {@link EndGameState} before each test.
     */
    @BeforeEach
    void setUp() {
        endGameState = new EndGameState(context);

        players = new ArrayList<>();
        players.add(firstPlayer);
        players.add(secondPlayer);
    }

    /**
     * Stubs the complete successful end-game scenario.
     *
     * @throws SQLException if leaderboard service stubbing fails
     */
    private void stubCompleteEndGameScenario() throws SQLException {
        stubCompleteEndGameScenario(
                FIRST_PLAYER_TOTAL_PP,
                SECOND_PLAYER_TOTAL_PP,
                FIRST_PLAYER_FOOD,
                SECOND_PLAYER_FOOD
        );
    }

    /**
     * Stubs an end-game scenario with configurable final score and food values.
     *
     * @param firstScore  first player's final prestige points
     * @param secondScore second player's final prestige points
     * @param firstFood   first player's final food
     * @param secondFood  second player's final food
     * @throws SQLException if leaderboard service stubbing fails
     */
    private void stubCompleteEndGameScenario(
            int firstScore,
            int secondScore,
            int firstFood,
            int secondFood
    ) throws SQLException {
        when(context.getPlayers()).thenReturn(players);
        when(context.getId()).thenReturn(GAME_ID);
        when(context.getNumPlayers()).thenReturn(NUM_PLAYERS);
        when(context.getLeaderboardService()).thenReturn(leaderboardService);

        when(firstPlayer.getTribe()).thenReturn(firstTribe);
        when(secondPlayer.getTribe()).thenReturn(secondTribe);

        when(firstTribe.getBuildings()).thenReturn(new ArrayList<>(List.of(firstBuilding)));
        when(secondTribe.getBuildings()).thenReturn(new ArrayList<>(List.of(secondBuilding)));

        when(firstTribe.getFinalPP()).thenReturn(FIRST_PLAYER_FINAL_PP_BONUS);
        when(secondTribe.getFinalPP()).thenReturn(SECOND_PLAYER_FINAL_PP_BONUS);

        when(firstPlayer.getNickname()).thenReturn(FIRST_PLAYER_NICKNAME);
        when(secondPlayer.getNickname()).thenReturn(SECOND_PLAYER_NICKNAME);

        when(firstPlayer.getPP()).thenReturn(firstScore);
        when(secondPlayer.getPP()).thenReturn(secondScore);

        when(firstPlayer.getFood()).thenReturn(firstFood);
        when(secondPlayer.getFood()).thenReturn(secondFood);

        when(leaderboardService.saveGameResultsAndGetPositions(anyList()))
                .thenReturn(Map.of(
                        FIRST_PLAYER_NICKNAME, FIRST_PLAYER_POSITION,
                        SECOND_PLAYER_NICKNAME, SECOND_PLAYER_POSITION
                ));
    }

    /**
     * Captures the {@link GameEndedEvent} notified by the state.
     *
     * @return captured game-ended event
     */
    private GameEndedEvent captureGameEndedEvent() {
        ArgumentCaptor<GameEndedEvent> captor =
                ArgumentCaptor.forClass(GameEndedEvent.class);

        verify(context).notifyObservers(captor.capture());
        return captor.getValue();
    }

    /**
     * Verifies that each player's end-game building effect is applied.
     */
    @Test
    @DisplayName("entry_WhenGameEnds_CallsOnEndGameForEveryBuilding")
    void entry_WhenGameEnds_CallsOnEndGameForEveryBuilding() throws SQLException {
        stubCompleteEndGameScenario();

        assertDoesNotThrow(() -> endGameState.entry());

        verify(firstBuilding).onEndGame(firstPlayer);
        verify(secondBuilding).onEndGame(secondPlayer);
    }

    /**
     * Verifies that players without buildings are handled correctly.
     */
    @Test
    @DisplayName("entry_WhenPlayersHaveNoBuildings_DoesNotCallBuildingEffects")
    void entry_WhenPlayersHaveNoBuildings_DoesNotCallBuildingEffects() throws SQLException {
        stubCompleteEndGameScenario();
        when(firstTribe.getBuildings()).thenReturn(new ArrayList<>());
        when(secondTribe.getBuildings()).thenReturn(new ArrayList<>());

        assertDoesNotThrow(() -> endGameState.entry());

        verify(firstBuilding, never()).onEndGame(any());
        verify(secondBuilding, never()).onEndGame(any());
    }

    /**
     * Verifies that final prestige points are added to every player.
     */
    @Test
    @DisplayName("entry_WhenGameEnds_AddsFinalPrestigePointsToEveryPlayer")
    void entry_WhenGameEnds_AddsFinalPrestigePointsToEveryPlayer() throws SQLException {
        stubCompleteEndGameScenario();

        assertDoesNotThrow(() -> endGameState.entry());

        verify(firstPlayer).addPP(FIRST_PLAYER_FINAL_PP_BONUS);
        verify(secondPlayer).addPP(SECOND_PLAYER_FINAL_PP_BONUS);
    }

    /**
     * Verifies that building effects are applied before final prestige points.
     */
    @Test
    @DisplayName("entry_WhenGameEnds_AppliesBuildingEffectsBeforeFinalPrestigePoints")
    void entry_WhenGameEnds_AppliesBuildingEffectsBeforeFinalPrestigePoints()
            throws SQLException {
        stubCompleteEndGameScenario();

        InOrder inOrder = inOrder(firstBuilding, secondBuilding, firstPlayer, secondPlayer);

        assertDoesNotThrow(() -> endGameState.entry());

        inOrder.verify(firstBuilding).onEndGame(firstPlayer);
        inOrder.verify(secondBuilding).onEndGame(secondPlayer);
        inOrder.verify(firstPlayer).addPP(FIRST_PLAYER_FINAL_PP_BONUS);
        inOrder.verify(secondPlayer).addPP(SECOND_PLAYER_FINAL_PP_BONUS);
    }

    /**
     * Verifies that the emitted event contains the correct game id.
     */
    @Test
    @DisplayName("entry_WhenGameEnds_NotifiesGameEndedEventWithCorrectGameId")
    void entry_WhenGameEnds_NotifiesGameEndedEventWithCorrectGameId() throws SQLException {
        stubCompleteEndGameScenario();

        assertDoesNotThrow(() -> endGameState.entry());

        assertEquals(GAME_ID, captureGameEndedEvent().gameId());
    }

    /**
     * Verifies that the emitted event contains final scores.
     */
    @Test
    @DisplayName("entry_WhenGameEnds_NotifiesGameEndedEventWithFinalScores")
    void entry_WhenGameEnds_NotifiesGameEndedEventWithFinalScores() throws SQLException {
        stubCompleteEndGameScenario();

        assertDoesNotThrow(() -> endGameState.entry());

        assertEquals(
                Map.of(
                        FIRST_PLAYER_NICKNAME, FIRST_PLAYER_TOTAL_PP,
                        SECOND_PLAYER_NICKNAME, SECOND_PLAYER_TOTAL_PP
                ),
                captureGameEndedEvent().scores()
        );
    }

    /**
     * Verifies that the emitted event contains final food values.
     */
    @Test
    @DisplayName("entry_WhenGameEnds_NotifiesGameEndedEventWithFinalFood")
    void entry_WhenGameEnds_NotifiesGameEndedEventWithFinalFood() throws SQLException {
        stubCompleteEndGameScenario();

        assertDoesNotThrow(() -> endGameState.entry());

        assertEquals(
                Map.of(
                        FIRST_PLAYER_NICKNAME, FIRST_PLAYER_FOOD,
                        SECOND_PLAYER_NICKNAME, SECOND_PLAYER_FOOD
                ),
                captureGameEndedEvent().food()
        );
    }

    /**
     * Verifies that the player with the highest prestige score wins.
     */
    @Test
    @DisplayName("entry_WhenOnePlayerHasHigherScore_NotifiesSingleWinner")
    void entry_WhenOnePlayerHasHigherScore_NotifiesSingleWinner() throws SQLException {
        stubCompleteEndGameScenario();

        assertDoesNotThrow(() -> endGameState.entry());

        assertEquals(List.of(FIRST_PLAYER_NICKNAME), captureGameEndedEvent().winners());
    }

    /**
     * Verifies that food breaks ties when players have the same prestige score.
     */
    @Test
    @DisplayName("entry_WhenPlayersTieOnScore_HigherFoodWins")
    void entry_WhenPlayersTieOnScore_HigherFoodWins() throws SQLException {
        stubCompleteEndGameScenario(
                FIRST_PLAYER_TOTAL_PP,
                FIRST_PLAYER_TOTAL_PP,
                FIRST_PLAYER_FOOD,
                SECOND_PLAYER_FOOD
        );

        assertDoesNotThrow(() -> endGameState.entry());

        assertEquals(List.of(SECOND_PLAYER_NICKNAME), captureGameEndedEvent().winners());
    }

    /**
     * Verifies that victory is shared when prestige points and food are both tied.
     */
    @Test
    @DisplayName("entry_WhenPlayersTieOnScoreAndFood_NotifiesSharedWinners")
    void entry_WhenPlayersTieOnScoreAndFood_NotifiesSharedWinners() throws SQLException {
        stubCompleteEndGameScenario(
                FIRST_PLAYER_TOTAL_PP,
                FIRST_PLAYER_TOTAL_PP,
                FIRST_PLAYER_FOOD,
                FIRST_PLAYER_FOOD
        );

        assertDoesNotThrow(() -> endGameState.entry());

        assertEquals(
                List.of(FIRST_PLAYER_NICKNAME, SECOND_PLAYER_NICKNAME),
                captureGameEndedEvent().winners()
        );
    }

    /**
     * Verifies that leaderboard positions are included in the emitted event.
     */
    @Test
    @DisplayName("entry_WhenLeaderboardSaveSucceeds_NotifiesLeaderboardPositions")
    void entry_WhenLeaderboardSaveSucceeds_NotifiesLeaderboardPositions() throws SQLException {
        stubCompleteEndGameScenario();

        assertDoesNotThrow(() -> endGameState.entry());

        assertEquals(
                Map.of(
                        FIRST_PLAYER_NICKNAME, FIRST_PLAYER_POSITION,
                        SECOND_PLAYER_NICKNAME, SECOND_PLAYER_POSITION
                ),
                captureGameEndedEvent().leaderboardPositions()
        );
    }

    /**
     * Verifies that one leaderboard entry is saved for each player.
     */
    @Test
    @DisplayName("entry_WhenGameEnds_SavesOneLeaderboardEntryPerPlayer")
    void entry_WhenGameEnds_SavesOneLeaderboardEntryPerPlayer() throws SQLException {
        stubCompleteEndGameScenario();

        ArgumentCaptor<List<LeaderboardEntry>> captor =
                ArgumentCaptor.forClass(List.class);

        assertDoesNotThrow(() -> endGameState.entry());

        verify(leaderboardService).saveGameResultsAndGetPositions(captor.capture());
        assertEquals(NUM_PLAYERS, captor.getValue().size());
    }

    /**
     * Verifies that leaderboard persistence failures do not stop event notification.
     */
    @Test
    @DisplayName("entry_WhenLeaderboardSaveFails_NotifiesEmptyLeaderboardPositions")
    void entry_WhenLeaderboardSaveFails_NotifiesEmptyLeaderboardPositions() throws SQLException {
        stubCompleteEndGameScenario();

        when(leaderboardService.saveGameResultsAndGetPositions(anyList()))
                .thenThrow(new SQLException("database unavailable"));

        assertDoesNotThrow(() -> endGameState.entry());

        assertEquals(Map.of(), captureGameEndedEvent().leaderboardPositions());
    }

    /**
     * Verifies that the public game-ended event is emitted before observer shutdown.
     */
    @Test
    @DisplayName("entry_WhenGameEnds_NotifiesGameEndedEventBeforeEndOfGameObservers")
    void entry_WhenGameEnds_NotifiesGameEndedEventBeforeEndOfGameObservers()
            throws SQLException {
        stubCompleteEndGameScenario();

        InOrder inOrder = inOrder(context);

        assertDoesNotThrow(() -> endGameState.entry());

        inOrder.verify(context).notifyObservers(any(GameEndedEvent.class));
        inOrder.verify(context).notifyEndOfGameObservers();
    }

    /**
     * Verifies the exceptional path triggered when the game has no players.
     */
    @Test
    @DisplayName("entry_WhenNoPlayersExist_ThrowsNoSuchElementException")
    void entry_WhenNoPlayersExist_ThrowsNoSuchElementException() {
        when(context.getPlayers()).thenReturn(new ArrayList<>());

        assertThrows(NoSuchElementException.class, () -> endGameState.entry());

        verify(context, never()).notifyObservers(any());
        verify(context, never()).notifyEndOfGameObservers();
    }

    /**
     * Verifies that the inherited exit method is a no-op and does not throw.
     */
    @Test
    @DisplayName("exit_WhenCalled_DoesNotThrowException")
    void exit_WhenCalled_DoesNotThrowException() {
        assertDoesNotThrow(() -> endGameState.exit());
    }
}