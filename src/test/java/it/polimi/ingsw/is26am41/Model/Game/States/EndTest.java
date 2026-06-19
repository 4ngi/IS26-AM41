package it.polimi.ingsw.is26am41.Model.Game.States;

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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EndGameStateTest {

    // ================================================================ mocks

    @Mock private Game context;

    @Mock private PlayerInterface firstPlayer;
    @Mock private PlayerInterface secondPlayer;

    @Mock private MyTribeInterface firstTribe;
    @Mock private MyTribeInterface secondTribe;

    @Mock private BuildingInterface firstBuilding;
    @Mock private BuildingInterface secondBuilding;

    // ================================================================= SUT

    private EndGameState endGameState;

    // ======================================================= named constants

    private static final int GAME_ID = 42;

    private static final String FIRST_PLAYER_NICKNAME = "Alice";
    private static final String SECOND_PLAYER_NICKNAME = "Bob";

    private static final int FIRST_PLAYER_FINAL_PP_BONUS = 7;
    private static final int SECOND_PLAYER_FINAL_PP_BONUS = 4;

    /*
     * Questi sono i PP dopo l'esecuzione di addPP(...).
     * Essendo PlayerInterface un mock, dobbiamo simulare esplicitamente
     * il valore che getPP() restituirà nella costruzione dell'evento.
     */
    private static final int FIRST_PLAYER_TOTAL_PP = 19;
    private static final int SECOND_PLAYER_TOTAL_PP = 12;

    private static final int FIRST_PLAYER_FOOD = 5;
    private static final int SECOND_PLAYER_FOOD = 8;

    private ArrayList<PlayerInterface> players;

    // ================================================================= setup

    @BeforeEach
    void setUp() {
        endGameState = new EndGameState(context);

        players = new ArrayList<>();
        players.add(firstPlayer);
        players.add(secondPlayer);
    }

    /**
     * Tutti gli stub qui sotto sono usati da entry().
     * L'helper va quindi chiamato solo nei test che invocano entry().
     */
    private void stubCompleteEndGameScenario() {
        when(context.getPlayers()).thenReturn(players);
        when(context.getId()).thenReturn(GAME_ID);

        when(firstPlayer.getTribe()).thenReturn(firstTribe);
        when(secondPlayer.getTribe()).thenReturn(secondTribe);

        when(firstTribe.getBuildings())
                .thenReturn(new ArrayList<>(List.of(firstBuilding)));
        when(secondTribe.getBuildings())
                .thenReturn(new ArrayList<>(List.of(secondBuilding)));

        when(firstTribe.getFinalPP()).thenReturn(FIRST_PLAYER_FINAL_PP_BONUS);
        when(secondTribe.getFinalPP()).thenReturn(SECOND_PLAYER_FINAL_PP_BONUS);

        when(firstPlayer.getNickname()).thenReturn(FIRST_PLAYER_NICKNAME);
        when(secondPlayer.getNickname()).thenReturn(SECOND_PLAYER_NICKNAME);

        when(firstPlayer.getPP()).thenReturn(FIRST_PLAYER_TOTAL_PP);
        when(secondPlayer.getPP()).thenReturn(SECOND_PLAYER_TOTAL_PP);

        when(firstPlayer.getFood()).thenReturn(FIRST_PLAYER_FOOD);
        when(secondPlayer.getFood()).thenReturn(SECOND_PLAYER_FOOD);
    }

    // ======================================================== building effects

    @Test
    @DisplayName("entry_WhenGameEnds_CallsOnEndGameForEveryBuilding")
    void entry_WhenGameEnds_CallsOnEndGameForEveryBuilding() {
        // Arrange
        stubCompleteEndGameScenario();

        // Act
        assertDoesNotThrow(() -> endGameState.entry());

        // Assert
        verify(firstBuilding).onEndGame(firstPlayer);
        verify(secondBuilding).onEndGame(secondPlayer);
    }

    // ========================================================== final PP logic

    @Test
    @DisplayName("entry_WhenGameEnds_AddsFinalPrestigePointsToEveryPlayer")
    void entry_WhenGameEnds_AddsFinalPrestigePointsToEveryPlayer() {
        // Arrange
        stubCompleteEndGameScenario();

        // Act
        assertDoesNotThrow(() -> endGameState.entry());

        // Assert
        verify(firstPlayer).addPP(FIRST_PLAYER_FINAL_PP_BONUS);
        verify(secondPlayer).addPP(SECOND_PLAYER_FINAL_PP_BONUS);
    }

    @Test
    @DisplayName("entry_WhenGameEnds_AppliesBuildingEffectsBeforeFinalPrestigePoints")
    void entry_WhenGameEnds_AppliesBuildingEffectsBeforeFinalPrestigePoints() {
        // Arrange
        stubCompleteEndGameScenario();

        InOrder inOrder = inOrder(
                firstBuilding,
                secondBuilding,
                firstPlayer,
                secondPlayer
        );

        // Act
        assertDoesNotThrow(() -> endGameState.entry());

        // Assert
        inOrder.verify(firstBuilding).onEndGame(firstPlayer);
        inOrder.verify(secondBuilding).onEndGame(secondPlayer);

        inOrder.verify(firstPlayer).addPP(FIRST_PLAYER_FINAL_PP_BONUS);
        inOrder.verify(secondPlayer).addPP(SECOND_PLAYER_FINAL_PP_BONUS);
    }

    // ========================================================= event contents

    @Test
    @DisplayName("entry_WhenGameEnds_NotifiesGameEndedEventWithCorrectGameId")
    void entry_WhenGameEnds_NotifiesGameEndedEventWithCorrectGameId() {
        // Arrange
        stubCompleteEndGameScenario();

        ArgumentCaptor<GameEndedEvent> eventCaptor =
                ArgumentCaptor.forClass(GameEndedEvent.class);

        // Act
        assertDoesNotThrow(() -> endGameState.entry());

        // Assert
        verify(context).notifyObservers(eventCaptor.capture());

        GameEndedEvent event = eventCaptor.getValue();

        assertEquals(GAME_ID, event.gameId());
    }

    @Test
    @DisplayName("entry_WhenGameEnds_NotifiesGameEndedEventWithFinalScores")
    void entry_WhenGameEnds_NotifiesGameEndedEventWithFinalScores() {
        // Arrange
        stubCompleteEndGameScenario();

        ArgumentCaptor<GameEndedEvent> eventCaptor =
                ArgumentCaptor.forClass(GameEndedEvent.class);

        Map<String, Integer> expectedScores = Map.of(
                FIRST_PLAYER_NICKNAME, FIRST_PLAYER_TOTAL_PP,
                SECOND_PLAYER_NICKNAME, SECOND_PLAYER_TOTAL_PP
        );

        // Act
        assertDoesNotThrow(() -> endGameState.entry());

        // Assert
        verify(context).notifyObservers(eventCaptor.capture());

        GameEndedEvent event = eventCaptor.getValue();

        assertEquals(expectedScores, event.scores());
    }

    @Test
    @DisplayName("entry_WhenGameEnds_NotifiesGameEndedEventWithFinalFood")
    void entry_WhenGameEnds_NotifiesGameEndedEventWithFinalFood() {
        // Arrange
        stubCompleteEndGameScenario();

        ArgumentCaptor<GameEndedEvent> eventCaptor =
                ArgumentCaptor.forClass(GameEndedEvent.class);

        Map<String, Integer> expectedFood = Map.of(
                FIRST_PLAYER_NICKNAME, FIRST_PLAYER_FOOD,
                SECOND_PLAYER_NICKNAME, SECOND_PLAYER_FOOD
        );

        // Act
        assertDoesNotThrow(() -> endGameState.entry());

        // Assert
        verify(context).notifyObservers(eventCaptor.capture());

        GameEndedEvent event = eventCaptor.getValue();

        assertEquals(expectedFood, event.food());
    }

    // ===================================================== observers shutdown

    @Test
    @DisplayName("entry_WhenGameEnds_NotifiesEndOfGameObservers")
    void entry_WhenGameEnds_NotifiesEndOfGameObservers() {
        // Arrange
        stubCompleteEndGameScenario();

        // Act
        assertDoesNotThrow(() -> endGameState.entry());

        // Assert
        verify(context).notifyEndOfGameObservers();
    }

    @Test
    @DisplayName("entry_WhenGameEnds_NotifiesGameEndedEventBeforeClosingObservers")
    void entry_WhenGameEnds_NotifiesGameEndedEventBeforeClosingObservers() {
        // Arrange
        stubCompleteEndGameScenario();

        InOrder inOrder = inOrder(context);

        // Act
        assertDoesNotThrow(() -> endGameState.entry());

        // Assert
        inOrder.verify(context).notifyObservers(any(GameEndedEvent.class));
        inOrder.verify(context).notifyEndOfGameObservers();
    }

    // =============================================================== exit

    @Test
    @DisplayName("exit_WhenCalled_DoesNotThrowException")
    void exit_WhenCalled_DoesNotThrowException() {
        assertDoesNotThrow(() -> endGameState.exit());
    }
}