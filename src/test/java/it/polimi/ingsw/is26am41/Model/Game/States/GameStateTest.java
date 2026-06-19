package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Pickable;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.JoinGameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PlaceTotemException;
import it.polimi.ingsw.is26am41.Model.Game.Events.TurnChangedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameStateTest {

    // ================================================================ mocks

    @Mock private Game context;
    @Mock private GameState nextState;

    @Mock private PlayerInterface player;
    @Mock private PlayerInterface nextPlayer;

    @Mock private OfferTileInterface tile;
    @Mock private Pickable card;
    @Mock private CardRowInterface row;

    @Mock private VirtualView virtualView;

    // ================================================================= SUT

    private TestGameState gameState;

    // ======================================================= named constants

    private static final String NICKNAME = "Alice";
    private static final String REQUIRED_ACTION = "pick card";

    private static final int ONE_PLAYER = 1;
    private static final int TWO_PLAYERS = 2;
    private static final int NEXT_PLAYER_INDEX = 1;

    private static final Totem TOTEM = Totem.values()[0];

    // ================================================================= setup

    @BeforeEach
    void setUp() {
        gameState = new TestGameState(context);
    }

    // =========================================================== entry / exit

    @Test
    @DisplayName("entry_WhenCalled_DoesNotThrowException")
    void entry_WhenCalled_DoesNotThrowException() {
        assertDoesNotThrow(() -> gameState.entry());
    }

    @Test
    @DisplayName("exit_WhenCalled_DoesNotThrowException")
    void exit_WhenCalled_DoesNotThrowException() {
        assertDoesNotThrow(() -> gameState.exit());
    }

    // =============================================== default rejected commands

    @Test
    @DisplayName("managePlaceTotem_WhenCalledOnBaseState_ThrowsPlaceTotemException")
    void managePlaceTotem_WhenCalledOnBaseState_ThrowsPlaceTotemException() {
        assertThrows(PlaceTotemException.class,
                () -> gameState.managePlaceTotem(player, tile));
    }

    @Test
    @DisplayName("managePickCard_WhenCalledOnBaseState_ThrowsPickCardException")
    void managePickCard_WhenCalledOnBaseState_ThrowsPickCardException() {
        assertThrows(PickCardException.class,
                () -> gameState.managePickCard(player, card, row));
    }

    @Test
    @DisplayName("addPlayer_WhenCalledOnBaseState_ThrowsJoinGameException")
    void addPlayer_WhenCalledOnBaseState_ThrowsJoinGameException() {
        assertThrows(JoinGameException.class,
                () -> gameState.addPlayer(NICKNAME, TOTEM, virtualView));
    }

    @Test
    @DisplayName("manageSkipExtraPick_WhenCalledOnBaseState_ThrowsGameException")
    void manageSkipExtraPick_WhenCalledOnBaseState_ThrowsGameException() {
        assertThrows(GameException.class,
                () -> gameState.manageSkipExtraPick());
    }

    // ==================================================== advanceOrTransition

    @Test
    @DisplayName("advanceOrTransition_WhenCurrentPlayerIsLast_TransitionsToNextState")
    void advanceOrTransition_WhenCurrentPlayerIsLast_TransitionsToNextState() {
        // Arrange
        when(context.getNumPlayers()).thenReturn(ONE_PLAYER);

        // Act
        assertDoesNotThrow(() ->
                gameState.advance(REQUIRED_ACTION, nextState)
        );

        // Assert
        assertEquals(ONE_PLAYER, gameState.getCurrentPlayerIndex());

        assertDoesNotThrow(() ->
                verify(context).changeState(nextState)
        );

        verify(context, never()).setCurrentPlayer(anyInt());
        verify(context, never()).notifyObservers(any());
    }

    @Test
    @DisplayName("advanceOrTransition_WhenPlayersRemain_AdvancesCurrentPlayerIndex")
    void advanceOrTransition_WhenPlayersRemain_AdvancesCurrentPlayerIndex() {
        // Arrange
        when(context.getNumPlayers()).thenReturn(TWO_PLAYERS);
        when(context.getCurrentPlayer()).thenReturn(nextPlayer);
        when(nextPlayer.getNickname()).thenReturn(NICKNAME);

        // Act
        assertDoesNotThrow(() ->
                gameState.advance(REQUIRED_ACTION, nextState)
        );

        // Assert
        assertEquals(NEXT_PLAYER_INDEX, gameState.getCurrentPlayerIndex());
        verify(context).setCurrentPlayer(NEXT_PLAYER_INDEX);
    }

    @Test
    @DisplayName("advanceOrTransition_WhenPlayersRemain_NotifiesTurnChangedEvent")
    void advanceOrTransition_WhenPlayersRemain_NotifiesTurnChangedEvent() {
        // Arrange
        when(context.getNumPlayers()).thenReturn(TWO_PLAYERS);
        when(context.getCurrentPlayer()).thenReturn(nextPlayer);
        when(nextPlayer.getNickname()).thenReturn(NICKNAME);

        // Act
        assertDoesNotThrow(() ->
                gameState.advance(REQUIRED_ACTION, nextState)
        );

        // Assert
        verify(context).notifyObservers(any(TurnChangedEvent.class));
    }

    @Test
    @DisplayName("advanceOrTransition_WhenPlayersRemain_ReadsNextPlayerNickname")
    void advanceOrTransition_WhenPlayersRemain_ReadsNextPlayerNickname() {
        // Arrange
        when(context.getNumPlayers()).thenReturn(TWO_PLAYERS);
        when(context.getCurrentPlayer()).thenReturn(nextPlayer);
        when(nextPlayer.getNickname()).thenReturn(NICKNAME);

        // Act
        assertDoesNotThrow(() ->
                gameState.advance(REQUIRED_ACTION, nextState)
        );

        // Assert
        verify(nextPlayer).getNickname();
    }

    @Test
    @DisplayName("advanceOrTransition_WhenPlayersRemain_DoesNotChangeState")
    void advanceOrTransition_WhenPlayersRemain_DoesNotChangeState() {
        // Arrange
        when(context.getNumPlayers()).thenReturn(TWO_PLAYERS);
        when(context.getCurrentPlayer()).thenReturn(nextPlayer);
        when(nextPlayer.getNickname()).thenReturn(NICKNAME);

        // Act
        assertDoesNotThrow(() ->
                gameState.advance(REQUIRED_ACTION, nextState)
        );

        // Assert
        assertDoesNotThrow(() ->
                verify(context, never()).changeState(any())
        );
    }

    // ======================================================== test subclass

    /**
     * Concrete subclass used only to instantiate the abstract GameState
     * and expose the package-private transition method/state for testing.
     */
    private static class TestGameState extends GameState {

        TestGameState(Game context) {
            super(context);
        }

        void advance(String requiredAction, GameState nextState)
                throws GameException {
            advanceOrTransition(requiredAction, nextState);
        }

        int getCurrentPlayerIndex() {
            return currentPlayerIndex;
        }
    }
}