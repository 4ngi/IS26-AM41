package it.polimi.ingsw.is26am41.Controller;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.JoinGameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PlaceTotemException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Game.GameInterface;
import it.polimi.ingsw.is26am41.Network.Client.CModel.GameInfo;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link Controller}.
 */
@ExtendWith(MockitoExtension.class)
class ControllerTest {

    /** Mocked game managed by the controller. */
    @Mock
    private GameInterface game;

    /** Mocked virtual view used when joining a game. */
    @Mock
    private VirtualView virtualView;

    /** System under test. */
    private Controller controller;

    /** Identifier assigned to the mocked game. */
    private static final int GAME_ID = 7;

    /** Number of players supported by the mocked game. */
    private static final int NUM_PLAYERS = 3;

    /** Number of players currently inside the mocked game. */
    private static final int CURRENT_PLAYERS = 1;

    /** First valid nickname used in tests. */
    private static final String NICKNAME_ALICE = "Alice";

    /** Second valid nickname used in tests. */
    private static final String NICKNAME_BOB = "Bob";

    /** Invalid nickname containing a forbidden character. */
    private static final String INVALID_NICKNAME = "Alice!";

    /** Tile identifier used in place-totem tests. */
    private static final char TILE_ID = 'A';

    /** Card identifier used in pick-card tests. */
    private static final int CARD_ID = 12;

    /** First totem used in tests. */
    private static final Totem FIRST_TOTEM = Totem.values()[0];

    /**
     * Creates a fresh controller before each test.
     */
    @BeforeEach
    void setUp() {
        controller = new Controller();
    }

    /**
     * Verifies that joining a valid non-full game delegates the operation
     * to the corresponding game instance.
     */
    @Test
    @DisplayName("joinGame_WhenRequestIsValid_AddsPlayerToGame")
    void joinGame_WhenRequestIsValid_AddsPlayerToGame() {
        addGameToController(game);

        when(game.getId()).thenReturn(GAME_ID);
        when(game.isLobbyFull()).thenReturn(false);
        when(game.isNicknameTaken(NICKNAME_ALICE)).thenReturn(false);
        when(game.isTotemTaken(FIRST_TOTEM)).thenReturn(false);

        assertDoesNotThrow(() ->
                controller.joinGame(
                        GAME_ID,
                        NICKNAME_ALICE,
                        FIRST_TOTEM,
                        virtualView
                )
        );

        assertDoesNotThrow(() ->
                verify(game).addPlayer(
                        NICKNAME_ALICE,
                        FIRST_TOTEM,
                        virtualView
                )
        );
    }

    /**
     * Verifies that joining a full lobby throws a join exception.
     */
    @Test
    @DisplayName("joinGame_WhenLobbyIsFull_ThrowsJoinGameException")
    void joinGame_WhenLobbyIsFull_ThrowsJoinGameException() {
        addGameToController(game);

        when(game.getId()).thenReturn(GAME_ID);
        when(game.isLobbyFull()).thenReturn(true);

        assertThrows(
                JoinGameException.class,
                () -> controller.joinGame(
                        GAME_ID,
                        NICKNAME_ALICE,
                        FIRST_TOTEM,
                        virtualView
                )
        );

        assertDoesNotThrow(() ->
                verify(game, never()).addPlayer(
                        NICKNAME_ALICE,
                        FIRST_TOTEM,
                        virtualView
                )
        );
    }

    /**
     * Verifies that joining with an already used nickname throws a join exception.
     */
    @Test
    @DisplayName("joinGame_WhenNicknameIsTaken_ThrowsJoinGameException")
    void joinGame_WhenNicknameIsTaken_ThrowsJoinGameException() {
        addGameToController(game);

        when(game.getId()).thenReturn(GAME_ID);
        when(game.isLobbyFull()).thenReturn(false);
        when(game.isNicknameTaken(NICKNAME_ALICE)).thenReturn(true);

        assertThrows(
                JoinGameException.class,
                () -> controller.joinGame(
                        GAME_ID,
                        NICKNAME_ALICE,
                        FIRST_TOTEM,
                        virtualView
                )
        );
    }

    /**
     * Verifies that joining with an occupied totem throws a game exception.
     */
    @Test
    @DisplayName("joinGame_WhenTotemIsTaken_ThrowsGameException")
    void joinGame_WhenTotemIsTaken_ThrowsGameException() {
        addGameToController(game);

        when(game.getId()).thenReturn(GAME_ID);
        when(game.isLobbyFull()).thenReturn(false);
        when(game.isNicknameTaken(NICKNAME_ALICE)).thenReturn(false);
        when(game.isTotemTaken(FIRST_TOTEM)).thenReturn(true);

        assertThrows(
                GameException.class,
                () -> controller.joinGame(
                        GAME_ID,
                        NICKNAME_ALICE,
                        FIRST_TOTEM,
                        virtualView
                )
        );
    }

    /**
     * Verifies that invalid nicknames are rejected before joining the game.
     */
    @Test
    @DisplayName("joinGame_WhenNicknameContainsForbiddenCharacter_ThrowsGameException")
    void joinGame_WhenNicknameContainsForbiddenCharacter_ThrowsGameException() {
        addGameToController(game);

        when(game.getId()).thenReturn(GAME_ID);

        assertThrows(
                GameException.class,
                () -> controller.joinGame(
                        GAME_ID,
                        INVALID_NICKNAME,
                        FIRST_TOTEM,
                        virtualView
                )
        );
    }

    /**
     * Verifies that the current player can place a totem.
     */
    @Test
    @DisplayName("placeTotem_WhenCalledByCurrentPlayer_DelegatesToGame")
    void placeTotem_WhenCalledByCurrentPlayer_DelegatesToGame() {
        addGameToController(game);

        when(game.getId()).thenReturn(GAME_ID);
        when(game.getCurrentPlayerByNickname()).thenReturn(NICKNAME_ALICE);

        assertDoesNotThrow(() ->
                controller.placeTotem(GAME_ID, NICKNAME_ALICE, TILE_ID)
        );

        assertDoesNotThrow(() ->
                verify(game).managePlaceTotem(NICKNAME_ALICE, TILE_ID)
        );
    }

    /**
     * Verifies that a player who is not currently active cannot place a totem.
     */
    @Test
    @DisplayName("placeTotem_WhenCalledByNonCurrentPlayer_ThrowsPlaceTotemException")
    void placeTotem_WhenCalledByNonCurrentPlayer_ThrowsPlaceTotemException() {
        addGameToController(game);

        when(game.getId()).thenReturn(GAME_ID);
        when(game.getCurrentPlayerByNickname()).thenReturn(NICKNAME_ALICE);

        assertThrows(
                PlaceTotemException.class,
                () -> controller.placeTotem(GAME_ID, NICKNAME_BOB, TILE_ID)
        );

        assertDoesNotThrow(() ->
                verify(game, never()).managePlaceTotem(NICKNAME_BOB, TILE_ID)
        );
    }

    /**
     * Verifies that the current player can pick a card.
     */
    @Test
    @DisplayName("pickCard_WhenCalledByCurrentPlayer_DelegatesToGame")
    void pickCard_WhenCalledByCurrentPlayer_DelegatesToGame() {
        addGameToController(game);

        when(game.getId()).thenReturn(GAME_ID);
        when(game.getCurrentPlayerByNickname()).thenReturn(NICKNAME_ALICE);

        assertDoesNotThrow(() ->
                controller.pickCard(GAME_ID, NICKNAME_ALICE, CARD_ID)
        );

        assertDoesNotThrow(() ->
                verify(game).managePickCard(NICKNAME_ALICE, CARD_ID)
        );
    }

    /**
     * Verifies that a player who is not currently active cannot pick a card.
     */
    @Test
    @DisplayName("pickCard_WhenCalledByNonCurrentPlayer_ThrowsPickCardException")
    void pickCard_WhenCalledByNonCurrentPlayer_ThrowsPickCardException() {
        addGameToController(game);

        when(game.getId()).thenReturn(GAME_ID);
        when(game.getCurrentPlayerByNickname()).thenReturn(NICKNAME_ALICE);

        assertThrows(
                PickCardException.class,
                () -> controller.pickCard(GAME_ID, NICKNAME_BOB, CARD_ID)
        );

        assertDoesNotThrow(() ->
                verify(game, never()).managePickCard(NICKNAME_BOB, CARD_ID)
        );
    }

    /**
     * Verifies that the current player can skip an extra pick.
     */
    @Test
    @DisplayName("skipExtraPick_WhenCalledByCurrentPlayer_DelegatesToGame")
    void skipExtraPick_WhenCalledByCurrentPlayer_DelegatesToGame() {
        addGameToController(game);

        when(game.getId()).thenReturn(GAME_ID);
        when(game.getCurrentPlayerByNickname()).thenReturn(NICKNAME_ALICE);

        assertDoesNotThrow(() ->
                controller.skipExtraPick(GAME_ID, NICKNAME_ALICE)
        );

        assertDoesNotThrow(() ->
                verify(game).manageSkipExtraPick()
        );
    }

    /**
     * Verifies that a player who is not currently active cannot skip an extra pick.
     */
    @Test
    @DisplayName("skipExtraPick_WhenCalledByNonCurrentPlayer_ThrowsGameException")
    void skipExtraPick_WhenCalledByNonCurrentPlayer_ThrowsGameException() {
        addGameToController(game);

        when(game.getId()).thenReturn(GAME_ID);
        when(game.getCurrentPlayerByNickname()).thenReturn(NICKNAME_ALICE);

        assertThrows(
                GameException.class,
                () -> controller.skipExtraPick(GAME_ID, NICKNAME_BOB)
        );

        assertDoesNotThrow(() ->
                verify(game, never()).manageSkipExtraPick()
        );
    }

    /**
     * Verifies that getGames returns one information object for each active game.
     */
    @Test
    @DisplayName("getGames_WhenOneGameExists_ReturnsOneGameInfo")
    void getGames_WhenOneGameExists_ReturnsOneGameInfo() {
        addGameToController(game);

        when(game.getId()).thenReturn(GAME_ID);
        when(game.getNumPlayers()).thenReturn(NUM_PLAYERS);
        when(game.getCurrentPlayersNumber()).thenReturn(CURRENT_PLAYERS);
        when(game.getAvailableTotems()).thenReturn(new ArrayList<>());

        ArrayList<GameInfo> gameInfos = controller.getGames();

        assertEquals(1, gameInfos.size());
        verify(game).getId();
        verify(game).getNumPlayers();
        verify(game).getCurrentPlayersNumber();
        verify(game).getAvailableTotems();
    }

    /**
     * Verifies that ending a game delegates the termination and removes it
     * from the controller game list.
     */
    @Test
    @DisplayName("endGame_WhenGameExists_EndsAndRemovesGame")
    void endGame_WhenGameExists_EndsAndRemovesGame() {
        addGameToController(game);

        when(game.getId()).thenReturn(GAME_ID);

        assertDoesNotThrow(() ->
                controller.endGame(GAME_ID, NICKNAME_ALICE)
        );

        assertDoesNotThrow(() ->
                verify(game).end(NICKNAME_ALICE)
        );
        assertEquals(0, controller.getGames().size());
    }

    /**
     * Verifies that an end-of-game notification removes the corresponding game.
     */
    @Test
    @DisplayName("onEndOfGame_WhenGameExists_RemovesGame")
    void onEndOfGame_WhenGameExists_RemovesGame() {
        addGameToController(game);

        when(game.getId()).thenReturn(GAME_ID);

        controller.onEndOfGame(GAME_ID);

        assertEquals(0, controller.getGames().size());
    }

    /**
     * Verifies that a disconnecting view is removed from its game.
     */
    @Test
    @DisplayName("removeView_WhenGameExists_DelegatesViewRemovalToGame")
    void removeView_WhenGameExists_DelegatesViewRemovalToGame() {
        addGameToController(game);

        when(game.getId()).thenReturn(GAME_ID);

        controller.removeView(GAME_ID, virtualView);

        verify(game).removeView(virtualView);
    }

    /**
     * Verifies that removing a view from an unknown game does not throw.
     */
    @Test
    @DisplayName("removeView_WhenGameDoesNotExist_DoesNotThrow")
    void removeView_WhenGameDoesNotExist_DoesNotThrow() {
        assertDoesNotThrow(() ->
                controller.removeView(GAME_ID, virtualView)
        );
    }

    /**
     * Adds a mocked game to the private list managed by the controller.
     *
     * @param gameToAdd mocked game to insert
     */
    @SuppressWarnings("unchecked")
    private void addGameToController(GameInterface gameToAdd) {
        try {
            Field gamesField = Controller.class.getDeclaredField("games");
            gamesField.setAccessible(true);

            ArrayList<GameInterface> games =
                    (ArrayList<GameInterface>) gamesField.get(controller);

            games.add(gameToAdd);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(
                    "Unable to access Controller games collection",
                    exception
            );
        }
    }
}