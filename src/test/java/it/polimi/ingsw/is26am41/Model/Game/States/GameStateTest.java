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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the abstract {@link GameState} class.
 *
 * <p>Tests the default behavior inherited by all concrete states:
 * no-op {@code entry()} and {@code exit()}, rejection of all commands that
 * do not belong to the current phase ({@code managePlaceTotem},
 * {@code managePickCard}, {@code addPlayer}, {@code manageSkipExtraPick},
 * {@code manageSkipTurn}), and the full {@code advanceOrTransition} branching
 * logic across all relevant scenarios.</p>
 *
 * <p>Because {@link GameState} is abstract, a minimal {@link TestGameState}
 * inner subclass is used to instantiate it and expose the package-private
 * {@code advanceOrTransition} method and the {@code currentPlayerIndex} field
 * for direct testing.</p>
 *
 * <p>Follows the AAA (Arrange, Act, Assert) pattern and uses Mockito
 * strict-stub mode. All literal values are extracted as named constants.</p>
 */
@ExtendWith(MockitoExtension.class)
class GameStateTest {

    // ================================================================ mocks

    /** Mock for the {@link Game} context that the state operates on. */
    @Mock private Game               context;

    /** Mock for the next {@link GameState} used in transition tests. */
    @Mock private GameState          nextState;

    /** Mock for a player, used in command-rejection and advance tests. */
    @Mock private PlayerInterface    player;

    /** Mock for the next player, used in advance tests. */
    @Mock private PlayerInterface    nextPlayer;

    /** Mock for an offer tile, used in the place-totem rejection test. */
    @Mock private OfferTileInterface tile;

    /** Mock for a pickable card, used in the pick-card rejection test. */
    @Mock private Pickable           card;

    /** Mock for a card row, used in the pick-card rejection test. */
    @Mock private CardRowInterface   row;

    /** Mock for a virtual view, used in the add-player rejection test. */
    @Mock private VirtualView        virtualView;

    // ================================================================= SUT

    /** The {@link TestGameState} instance under test, recreated before each test. */
    private TestGameState gameState;

    // ======================================================= constants

    /** Nickname used when building {@code TurnChangedEvent} assertions. */
    private static final String NICKNAME        = "Alice";

    /** Action label passed to {@code advanceOrTransition} in advance tests. */
    private static final String REQUIRED_ACTION = "pick card";

    /** Totem used in the add-player rejection test. */
    private static final Totem  TOTEM           = Totem.values()[0];

    /**
     * Single-player count: after one advance, index(1) &ge; 1
     * → {@code changeState} is called.
     */
    private static final int ONE_PLAYER         = 1;

    /**
     * Two-player count: after one advance, index(1) &lt; 2
     * → the next player is set and a {@code TurnChangedEvent} is sent.
     */
    private static final int TWO_PLAYERS        = 2;

    /**
     * Three-player count: used to verify that two successive advance calls
     * do not trigger a transition on the first call.
     */
    private static final int THREE_PLAYERS      = 3;

    /** Expected {@code currentPlayerIndex} after one advance step. */
    private static final int NEXT_PLAYER_INDEX  = 1;

    /** Expected {@code currentPlayerIndex} after two advance steps. */
    private static final int SECOND_NEXT_INDEX  = 2;

    // ================================================================= setup

    /**
     * Creates a fresh {@link TestGameState} before each test,
     * ensuring full isolation between test cases.
     */
    @BeforeEach
    void setUp() {
        gameState = new TestGameState(context);
    }

    // =========================================================== entry / exit

    /**
     * Verifies that the default {@code entry()} implementation is a no-op
     * and does not throw an exception.
     */
    @Test
    @DisplayName("entry_WhenCalled_DoesNotThrowException")
    void entry_WhenCalled_DoesNotThrowException() {
        assertDoesNotThrow(() -> gameState.entry());
    }

    /**
     * Verifies that the default {@code entry()} does not interact with the context.
     */
    @Test
    @DisplayName("entry_WhenCalled_DoesNotInteractWithContext")
    void entry_WhenCalled_DoesNotInteractWithContext() {
        // Act
        assertDoesNotThrow(() -> gameState.entry());

        // Assert
        verifyNoInteractions(context);
    }

    /**
     * Verifies that the default {@code exit()} implementation is a no-op
     * and does not throw an exception.
     */
    @Test
    @DisplayName("exit_WhenCalled_DoesNotThrowException")
    void exit_WhenCalled_DoesNotThrowException() {
        assertDoesNotThrow(() -> gameState.exit());
    }

    /**
     * Verifies that the default {@code exit()} does not interact with the context.
     */
    @Test
    @DisplayName("exit_WhenCalled_DoesNotInteractWithContext")
    void exit_WhenCalled_DoesNotInteractWithContext() {
        // Act
        assertDoesNotThrow(() -> gameState.exit());

        // Assert
        verifyNoInteractions(context);
    }

    // =============================================== default rejected commands

    /**
     * Verifies that the default {@code managePlaceTotem()} throws
     * {@link PlaceTotemException}, since placing a totem is not valid
     * in a generic game state.
     */
    @Test
    @DisplayName("managePlaceTotem_WhenCalledOnBaseState_ThrowsPlaceTotemException")
    void managePlaceTotem_WhenCalledOnBaseState_ThrowsPlaceTotemException() {
        assertThrows(PlaceTotemException.class,
                () -> gameState.managePlaceTotem(player, tile));
    }

    /**
     * Verifies that the default {@code managePlaceTotem()} does not interact
     * with the context before throwing.
     */
    @Test
    @DisplayName("managePlaceTotem_WhenCalledOnBaseState_DoesNotInteractWithContext")
    void managePlaceTotem_WhenCalledOnBaseState_DoesNotInteractWithContext() {
        // Act
        assertThrows(PlaceTotemException.class,
                () -> gameState.managePlaceTotem(player, tile));

        // Assert
        verifyNoInteractions(context);
    }

    /**
     * Verifies that the default {@code managePickCard()} throws
     * {@link PickCardException}, since picking a card is not valid
     * in a generic game state.
     */
    @Test
    @DisplayName("managePickCard_WhenCalledOnBaseState_ThrowsPickCardException")
    void managePickCard_WhenCalledOnBaseState_ThrowsPickCardException() {
        assertThrows(PickCardException.class,
                () -> gameState.managePickCard(player, card, row));
    }

    /**
     * Verifies that the default {@code managePickCard()} does not interact
     * with the context before throwing.
     */
    @Test
    @DisplayName("managePickCard_WhenCalledOnBaseState_DoesNotInteractWithContext")
    void managePickCard_WhenCalledOnBaseState_DoesNotInteractWithContext() {
        // Act
        assertThrows(PickCardException.class,
                () -> gameState.managePickCard(player, card, row));

        // Assert
        verifyNoInteractions(context);
    }

    /**
     * Verifies that the default {@code addPlayer()} throws
     * {@link JoinGameException}, since adding a player is not valid
     * in a generic game state.
     */
    @Test
    @DisplayName("addPlayer_WhenCalledOnBaseState_ThrowsJoinGameException")
    void addPlayer_WhenCalledOnBaseState_ThrowsJoinGameException() {
        assertThrows(JoinGameException.class,
                () -> gameState.addPlayer(NICKNAME, TOTEM, virtualView));
    }

    /**
     * Verifies that the default {@code addPlayer()} does not interact
     * with the context before throwing.
     */
    @Test
    @DisplayName("addPlayer_WhenCalledOnBaseState_DoesNotInteractWithContext")
    void addPlayer_WhenCalledOnBaseState_DoesNotInteractWithContext() {
        // Act
        assertThrows(JoinGameException.class,
                () -> gameState.addPlayer(NICKNAME, TOTEM, virtualView));

        // Assert
        verifyNoInteractions(context);
    }

    /**
     * Verifies that the default {@code manageSkipExtraPick()} throws
     * {@link GameException}, since skipping an extra pick is not valid
     * in a generic game state.
     */
    @Test
    @DisplayName("manageSkipExtraPick_WhenCalledOnBaseState_ThrowsGameException")
    void manageSkipExtraPick_WhenCalledOnBaseState_ThrowsGameException() {
        assertThrows(GameException.class,
                () -> gameState.manageSkipExtraPick());
    }

    /**
     * Verifies that the default {@code manageSkipExtraPick()} does not interact
     * with the context before throwing.
     */
    @Test
    @DisplayName("manageSkipExtraPick_WhenCalledOnBaseState_DoesNotInteractWithContext")
    void manageSkipExtraPick_WhenCalledOnBaseState_DoesNotInteractWithContext() {
        // Act
        assertThrows(GameException.class,
                () -> gameState.manageSkipExtraPick());

        // Assert
        verifyNoInteractions(context);
    }

    /**
     * Verifies that the default {@code manageSkipTurn()} throws
     * {@link GameException}, since skipping a turn is not valid
     * in a generic game state.
     */
    @Test
    @DisplayName("manageSkipTurn_WhenCalledOnBaseState_ThrowsGameException")
    void manageSkipTurn_WhenCalledOnBaseState_ThrowsGameException() {
        assertThrows(GameException.class,
                () -> gameState.manageSkipTurn(player));
    }

    /**
     * Verifies that the default {@code manageSkipTurn()} does not interact
     * with the context before throwing.
     */
    @Test
    @DisplayName("manageSkipTurn_WhenCalledOnBaseState_DoesNotInteractWithContext")
    void manageSkipTurn_WhenCalledOnBaseState_DoesNotInteractWithContext() {
        // Act
        assertThrows(GameException.class,
                () -> gameState.manageSkipTurn(player));

        // Assert
        verifyNoInteractions(context);
    }

    // ==================================================== advanceOrTransition

    /**
     * Verifies that {@code advanceOrTransition} calls {@code changeState} on the
     * context when the current player is the last one (single-player game).
     */
    @Test
    @DisplayName("advanceOrTransition_WhenCurrentPlayerIsLast_TransitionsToNextState")
    void advanceOrTransition_WhenCurrentPlayerIsLast_TransitionsToNextState() {
        // Arrange
        when(context.getNumPlayers()).thenReturn(ONE_PLAYER);

        // Act
        assertDoesNotThrow(() -> gameState.advance(REQUIRED_ACTION, nextState));

        // Assert
        assertDoesNotThrow(() -> verify(context).changeState(nextState));
    }

    /**
     * Verifies that {@code advanceOrTransition} increments {@code currentPlayerIndex}
     * to 1 when the last player transitions (single-player game).
     */
    @Test
    @DisplayName("advanceOrTransition_WhenCurrentPlayerIsLast_IndexIncrementedBeforeTransition")
    void advanceOrTransition_WhenCurrentPlayerIsLast_IndexIncrementedBeforeTransition() {
        // Arrange
        when(context.getNumPlayers()).thenReturn(ONE_PLAYER);

        // Act
        assertDoesNotThrow(() -> gameState.advance(REQUIRED_ACTION, nextState));

        // Assert
        assertEquals(ONE_PLAYER, gameState.getCurrentPlayerIndex());
    }

    /**
     * Verifies that {@code advanceOrTransition} does not call {@code setCurrentPlayer}
     * or {@code notifyObservers} when transitioning (last player case).
     */
    @Test
    @DisplayName("advanceOrTransition_WhenCurrentPlayerIsLast_DoesNotAdvanceOrNotify")
    void advanceOrTransition_WhenCurrentPlayerIsLast_DoesNotAdvanceOrNotify() {
        // Arrange
        when(context.getNumPlayers()).thenReturn(ONE_PLAYER);

        // Act
        assertDoesNotThrow(() -> gameState.advance(REQUIRED_ACTION, nextState));

        // Assert
        verify(context, never()).setCurrentPlayer(anyInt());
        verify(context, never()).notifyObservers(any());
    }

    /**
     * Verifies that {@code advanceOrTransition} increments {@code currentPlayerIndex}
     * and calls {@code setCurrentPlayer} when more players remain.
     */
    @Test
    @DisplayName("advanceOrTransition_WhenPlayersRemain_AdvancesCurrentPlayerIndex")
    void advanceOrTransition_WhenPlayersRemain_AdvancesCurrentPlayerIndex() {
        // Arrange
        when(context.getNumPlayers()).thenReturn(TWO_PLAYERS);
        when(context.getCurrentPlayer()).thenReturn(nextPlayer);
        when(nextPlayer.getNickname()).thenReturn(NICKNAME);

        // Act
        assertDoesNotThrow(() -> gameState.advance(REQUIRED_ACTION, nextState));

        // Assert
        assertEquals(NEXT_PLAYER_INDEX, gameState.getCurrentPlayerIndex());
        verify(context).setCurrentPlayer(NEXT_PLAYER_INDEX);
    }

    /**
     * Verifies that {@code advanceOrTransition} notifies observers with a
     * {@link TurnChangedEvent} for the next player when more players remain.
     */
    @Test
    @DisplayName("advanceOrTransition_WhenPlayersRemain_NotifiesTurnChangedEvent")
    void advanceOrTransition_WhenPlayersRemain_NotifiesTurnChangedEvent() {
        // Arrange
        when(context.getNumPlayers()).thenReturn(TWO_PLAYERS);
        when(context.getCurrentPlayer()).thenReturn(nextPlayer);
        when(nextPlayer.getNickname()).thenReturn(NICKNAME);

        // Act
        assertDoesNotThrow(() -> gameState.advance(REQUIRED_ACTION, nextState));

        // Assert
        verify(context).notifyObservers(any(TurnChangedEvent.class));
    }

    /**
     * Verifies that {@code advanceOrTransition} reads the next player's nickname
     * to build the {@code TurnChangedEvent} when more players remain.
     */
    @Test
    @DisplayName("advanceOrTransition_WhenPlayersRemain_ReadsNextPlayerNickname")
    void advanceOrTransition_WhenPlayersRemain_ReadsNextPlayerNickname() {
        // Arrange
        when(context.getNumPlayers()).thenReturn(TWO_PLAYERS);
        when(context.getCurrentPlayer()).thenReturn(nextPlayer);
        when(nextPlayer.getNickname()).thenReturn(NICKNAME);

        // Act
        assertDoesNotThrow(() -> gameState.advance(REQUIRED_ACTION, nextState));

        // Assert
        verify(nextPlayer).getNickname();
    }

    /**
     * Verifies that {@code advanceOrTransition} does not call {@code changeState}
     * when more players remain — only the last player triggers a transition.
     */
    @Test
    @DisplayName("advanceOrTransition_WhenPlayersRemain_DoesNotChangeState")
    void advanceOrTransition_WhenPlayersRemain_DoesNotChangeState() {
        // Arrange
        when(context.getNumPlayers()).thenReturn(TWO_PLAYERS);
        when(context.getCurrentPlayer()).thenReturn(nextPlayer);
        when(nextPlayer.getNickname()).thenReturn(NICKNAME);

        // Act
        assertDoesNotThrow(() -> gameState.advance(REQUIRED_ACTION, nextState));

        // Assert
        assertDoesNotThrow(() -> verify(context, never()).changeState(any()));
    }

    /**
     * Verifies that calling {@code advanceOrTransition} twice in a three-player
     * game advances the index correctly on both calls without triggering a
     * state transition on the first call.
     */
    @Test
    @DisplayName("advanceOrTransition_WhenCalledTwiceInThreePlayerGame_IndexReachesTwo")
    void advanceOrTransition_WhenCalledTwiceInThreePlayerGame_IndexReachesTwo() {
        // Arrange
        when(context.getNumPlayers()).thenReturn(THREE_PLAYERS);
        when(context.getCurrentPlayer()).thenReturn(nextPlayer);
        when(nextPlayer.getNickname()).thenReturn(NICKNAME);

        // Act — first advance: index 0 → 1, no transition
        assertDoesNotThrow(() -> gameState.advance(REQUIRED_ACTION, nextState));
        assertEquals(NEXT_PLAYER_INDEX, gameState.getCurrentPlayerIndex());

        // Act — second advance: index 1 → 2, no transition
        assertDoesNotThrow(() -> gameState.advance(REQUIRED_ACTION, nextState));
        assertEquals(SECOND_NEXT_INDEX, gameState.getCurrentPlayerIndex());

        // Assert — changeState never called during these two advances
        assertDoesNotThrow(() -> verify(context, never()).changeState(any()));
    }

    /**
     * Verifies that calling {@code advanceOrTransition} three times in a
     * three-player game triggers {@code changeState} exactly once, on the
     * third call when the index reaches {@code numPlayers}.
     */
    @Test
    @DisplayName("advanceOrTransition_WhenThirdCallInThreePlayerGame_TransitionsState")
    void advanceOrTransition_WhenThirdCallInThreePlayerGame_TransitionsState() {
        // Arrange — first two calls advance without transitioning
        when(context.getNumPlayers()).thenReturn(THREE_PLAYERS);
        when(context.getCurrentPlayer()).thenReturn(nextPlayer);
        when(nextPlayer.getNickname()).thenReturn(NICKNAME);
        assertDoesNotThrow(() -> gameState.advance(REQUIRED_ACTION, nextState));
        assertDoesNotThrow(() -> gameState.advance(REQUIRED_ACTION, nextState));

        // Third call triggers transition — no more notify needed
        reset(context);
        when(context.getNumPlayers()).thenReturn(THREE_PLAYERS);

        // Act
        assertDoesNotThrow(() -> gameState.advance(REQUIRED_ACTION, nextState));

        // Assert
        assertDoesNotThrow(() -> verify(context).changeState(nextState));
        verify(context, never()).setCurrentPlayer(anyInt());
        verify(context, never()).notifyObservers(any());
    }

    /**
     * Verifies that {@code currentPlayerIndex} starts at zero for a freshly
     * created state, before any advance is called.
     */
    @Test
    @DisplayName("currentPlayerIndex_AfterConstruction_IsZero")
    void currentPlayerIndex_AfterConstruction_IsZero() {
        assertEquals(0, gameState.getCurrentPlayerIndex());
    }

    // ======================================================== test subclass

    /**
     * Minimal concrete subclass used to instantiate the abstract {@link GameState}
     * and expose the package-private {@code advanceOrTransition} method and the
     * {@code currentPlayerIndex} field for white-box testing.
     */
    private static class TestGameState extends GameState {

        TestGameState(Game context) {
            super(context);
        }

        /**
         * Delegates to the package-private {@code advanceOrTransition} method,
         * making it accessible from the test class.
         *
         * @param requiredAction the action label for the {@code TurnChangedEvent}
         * @param nextState      the state to transition to if all players have acted
         * @throws GameException if the state transition fails
         */
        void advance(String requiredAction, GameState nextState) throws GameException {
            advanceOrTransition(requiredAction, nextState);
        }

        /**
         * Returns the current value of {@code currentPlayerIndex} for assertion.
         *
         * @return the current player index
         */
        int getCurrentPlayerIndex() {
            return currentPlayerIndex;
        }
    }
}