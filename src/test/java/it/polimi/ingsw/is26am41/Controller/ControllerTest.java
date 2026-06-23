package it.polimi.ingsw.is26am41.Controller;

import it.polimi.ingsw.is26am41.Database.LeaderboardEntry;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.*;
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
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link Controller}.
 *
 * <p>Best practices applied:
 * <ol>
 *   <li>Naming: {@code MethodName_StateUnderTest_ExpectedBehavior}</li>
 *   <li>AAA Pattern with explicit Arrange / Act / Assert comments</li>
 *   <li>No complex logic in tests (no if/for/while/switch)</li>
 *   <li>One Act per test method</li>
 *   <li>Helper methods centralise repeated setup</li>
 *   <li>One concern per test</li>
 *   <li>Mock objects for all collaborators (Mockito strict-stub mode)</li>
 *   <li>Focus on methods with complex logic</li>
 *   <li>No I/O or network calls → tests are fast</li>
 *   <li>No magic strings or numbers: all literal values are named constants</li>
 * </ol>
 */
@ExtendWith(MockitoExtension.class)
class ControllerTest {

    // ================================================================== mocks

    @Mock private GameInterface game;
    @Mock private VirtualView   virtualView;

    // ================================================================== SUT

    private Controller controller;

    // ================================================================== named constants (BP #10)

    private static final int    GAME_ID              = 7;
    private static final int    UNKNOWN_GAME_ID      = 99;
    private static final int    NUM_PLAYERS          = 3;
    private static final int    CURRENT_PLAYERS      = 1;
    private static final String NICKNAME_ALICE       = "Alice";
    private static final String NICKNAME_BOB         = "Bob";
    private static final String INVALID_NICKNAME_SPECIAL = "Alice!";
    private static final String INVALID_NICKNAME_BLANK    = "   ";
    private static final String INVALID_NICKNAME_NULL     = null;
    private static final String INVALID_NICKNAME_TOO_SHORT = "Al";
    private static final String INVALID_NICKNAME_TOO_LONG  = "A".repeat(21);
    private static final char   TILE_ID              = 'A';
    private static final int    CARD_ID              = 12;
    private static final Totem  FIRST_TOTEM          = Totem.values()[0];
    private static final int    LEADERBOARD_PLAYERS  = 2;
    private static final int    ONE_GAME             = 1;
    private static final int    NO_GAMES             = 0;

    // ================================================================== setup helpers (BP #5)

    /**
     * Initializes a new controller instance before each test.
     */
    @BeforeEach
    void setUp() {
        controller = new Controller();
    }

    /** Injects a mocked game into the controller's private list via reflection. */
    @SuppressWarnings("unchecked")
    private void addGameToController(GameInterface gameToAdd) {
        try {
            Field gamesField = Controller.class.getDeclaredField("games");
            gamesField.setAccessible(true);
            ((ArrayList<GameInterface>) gamesField.get(controller)).add(gameToAdd);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to access Controller games collection", e);
        }
    }

    /**
     * Injects a LeaderboardEntry list directly into the controller's leaderboard cache
     * for the given numPlayers key, without hitting the database.
     */
    @SuppressWarnings("unchecked")
    private void putInLeaderboardCache(int numPlayers, List<LeaderboardEntry> entries) {
        try {
            Field cacheField = Controller.class.getDeclaredField("leaderboardCache");
            cacheField.setAccessible(true);
            ((Map<Integer, List<LeaderboardEntry>>) cacheField.get(controller))
                    .put(numPlayers, entries);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to access leaderboardCache", e);
        }
    }

    // ================================================================== joinGame – happy path

    /**
     * Verifies that a valid join request delegates player insertion to the game.
     *
     * @throws GameException if the join operation unexpectedly fails.
     */
    @Test
    @DisplayName("joinGame_WhenRequestIsValid_AddsPlayerToGame")
    void joinGame_WhenRequestIsValid_AddsPlayerToGame() throws GameException {
        // Arrange
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);
        when(game.isLobbyFull()).thenReturn(false);
        when(game.isNicknameTaken(NICKNAME_ALICE)).thenReturn(false);
        when(game.isTotemTaken(FIRST_TOTEM)).thenReturn(false);

        // Act
        controller.joinGame(GAME_ID, NICKNAME_ALICE, FIRST_TOTEM, virtualView);

        // Assert
        assertDoesNotThrow(() -> verify(game).addPlayer(NICKNAME_ALICE, FIRST_TOTEM, virtualView));
    }

    // ================================================================== joinGame – getGameById

    /**
     * Verifies that joining a non-existent game throws {@link GameNotFoundException}.
     */
    @Test
    @DisplayName("joinGame_WhenGameNotFound_ThrowsGameNotFoundException")
    void joinGame_WhenGameNotFound_ThrowsGameNotFoundException() {
        // Arrange – no game added to controller

        // Act & Assert
        assertThrows(GameNotFoundException.class,
                () -> controller.joinGame(UNKNOWN_GAME_ID, NICKNAME_ALICE, FIRST_TOTEM, virtualView));
    }

    // ================================================================== joinGame – validateNickname

    /**
     * Verifies that a null nickname is rejected.
     */
    @Test
    @DisplayName("joinGame_WhenNicknameIsNull_ThrowsGameException")
    void joinGame_WhenNicknameIsNull_ThrowsGameException() {
        // Arrange
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);

        // Act & Assert
        assertThrows(GameException.class,
                () -> controller.joinGame(GAME_ID, INVALID_NICKNAME_NULL, FIRST_TOTEM, virtualView));
    }

    /**
     * Verifies that a blank nickname is rejected.
     */
    @Test
    @DisplayName("joinGame_WhenNicknameIsBlank_ThrowsGameException")
    void joinGame_WhenNicknameIsBlank_ThrowsGameException() {
        // Arrange
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);

        // Act & Assert
        assertThrows(GameException.class,
                () -> controller.joinGame(GAME_ID, INVALID_NICKNAME_BLANK, FIRST_TOTEM, virtualView));
    }

    /**
     * Verifies that a nickname shorter than the minimum accepted length is rejected.
     */
    @Test
    @DisplayName("joinGame_WhenNicknameIsTooShort_ThrowsGameException")
    void joinGame_WhenNicknameIsTooShort_ThrowsGameException() {
        // Arrange
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);

        // Act & Assert
        assertThrows(GameException.class,
                () -> controller.joinGame(GAME_ID, INVALID_NICKNAME_TOO_SHORT, FIRST_TOTEM, virtualView));
    }

    /**
     * Verifies that a nickname longer than the maximum accepted length is rejected.
     */
    @Test
    @DisplayName("joinGame_WhenNicknameIsTooLong_ThrowsGameException")
    void joinGame_WhenNicknameIsTooLong_ThrowsGameException() {
        // Arrange
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);

        // Act & Assert
        assertThrows(GameException.class,
                () -> controller.joinGame(GAME_ID, INVALID_NICKNAME_TOO_LONG, FIRST_TOTEM, virtualView));
    }

    /**
     * Verifies that a nickname containing unsupported characters is rejected.
     */
    @Test
    @DisplayName("joinGame_WhenNicknameContainsForbiddenCharacter_ThrowsGameException")
    void joinGame_WhenNicknameContainsForbiddenCharacter_ThrowsGameException() {
        // Arrange
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);

        // Act & Assert
        assertThrows(GameException.class,
                () -> controller.joinGame(GAME_ID, INVALID_NICKNAME_SPECIAL, FIRST_TOTEM, virtualView));
    }

    // ================================================================== joinGame – lobby guards

    /**
     * Verifies that no player is added when the selected lobby is already full.
     */
    @Test
    @DisplayName("joinGame_WhenLobbyIsFull_ThrowsJoinGameException")
    void joinGame_WhenLobbyIsFull_ThrowsJoinGameException() {
        // Arrange
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);
        when(game.isLobbyFull()).thenReturn(true);

        // Act & Assert
        assertThrows(JoinGameException.class,
                () -> controller.joinGame(GAME_ID, NICKNAME_ALICE, FIRST_TOTEM, virtualView));
        assertDoesNotThrow(() -> verify(game, never()).addPlayer(NICKNAME_ALICE, FIRST_TOTEM, virtualView));
    }

    /**
     * Verifies that a nickname already used in the lobby cannot join again.
     */
    @Test
    @DisplayName("joinGame_WhenNicknameIsTaken_ThrowsJoinGameException")
    void joinGame_WhenNicknameIsTaken_ThrowsJoinGameException() {
        // Arrange
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);
        when(game.isLobbyFull()).thenReturn(false);
        when(game.isNicknameTaken(NICKNAME_ALICE)).thenReturn(true);

        // Act & Assert
        assertThrows(JoinGameException.class,
                () -> controller.joinGame(GAME_ID, NICKNAME_ALICE, FIRST_TOTEM, virtualView));
    }

    /**
     * Verifies that a player cannot select a totem already assigned to another player.
     */
    @Test
    @DisplayName("joinGame_WhenTotemIsTaken_ThrowsGameException")
    void joinGame_WhenTotemIsTaken_ThrowsGameException() {
        // Arrange
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);
        when(game.isLobbyFull()).thenReturn(false);
        when(game.isNicknameTaken(NICKNAME_ALICE)).thenReturn(false);
        when(game.isTotemTaken(FIRST_TOTEM)).thenReturn(true);

        // Act & Assert
        assertThrows(GameException.class,
                () -> controller.joinGame(GAME_ID, NICKNAME_ALICE, FIRST_TOTEM, virtualView));
    }

    // ================================================================== placeTotem

    /**
     * Verifies that the current player can place a totem through the associated game.
     */
    @Test
    @DisplayName("placeTotem_WhenCalledByCurrentPlayer_DelegatesToGame")
    void placeTotem_WhenCalledByCurrentPlayer_DelegatesToGame() {
        // Arrange
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);
        when(game.getCurrentPlayerByNickname()).thenReturn(NICKNAME_ALICE);

        // Act & Assert
        assertDoesNotThrow(() -> controller.placeTotem(GAME_ID, NICKNAME_ALICE, TILE_ID));
        assertDoesNotThrow(() -> verify(game).managePlaceTotem(NICKNAME_ALICE, TILE_ID));
    }

    /**
     * Verifies that a non-current player cannot place a totem.
     */
    @Test
    @DisplayName("placeTotem_WhenCalledByNonCurrentPlayer_ThrowsPlaceTotemException")
    void placeTotem_WhenCalledByNonCurrentPlayer_ThrowsPlaceTotemException() {
        // Arrange
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);
        when(game.getCurrentPlayerByNickname()).thenReturn(NICKNAME_ALICE);

        // Act & Assert
        assertThrows(PlaceTotemException.class,
                () -> controller.placeTotem(GAME_ID, NICKNAME_BOB, TILE_ID));
        assertDoesNotThrow(() -> verify(game, never()).managePlaceTotem(NICKNAME_BOB, TILE_ID));
    }

    /**
     * Verifies that placing a totem in a non-existent game throws an exception.
     */
    @Test
    @DisplayName("placeTotem_WhenGameNotFound_ThrowsGameNotFoundException")
    void placeTotem_WhenGameNotFound_ThrowsGameNotFoundException() {
        // Arrange – no game in controller

        // Act & Assert
        assertThrows(GameNotFoundException.class,
                () -> controller.placeTotem(UNKNOWN_GAME_ID, NICKNAME_ALICE, TILE_ID));
    }

    // ================================================================== pickCard

    /**
     * Verifies that the current player can pick a card through the associated game.
     */
    @Test
    @DisplayName("pickCard_WhenCalledByCurrentPlayer_DelegatesToGame")
    void pickCard_WhenCalledByCurrentPlayer_DelegatesToGame() {
        // Arrange
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);
        when(game.getCurrentPlayerByNickname()).thenReturn(NICKNAME_ALICE);

        // Act & Assert
        assertDoesNotThrow(() -> controller.pickCard(GAME_ID, NICKNAME_ALICE, CARD_ID));
        assertDoesNotThrow(() -> verify(game).managePickCard(NICKNAME_ALICE, CARD_ID));
    }

    /**
     * Verifies that a non-current player cannot pick a card.
     */
    @Test
    @DisplayName("pickCard_WhenCalledByNonCurrentPlayer_ThrowsPickCardException")
    void pickCard_WhenCalledByNonCurrentPlayer_ThrowsPickCardException() {
        // Arrange
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);
        when(game.getCurrentPlayerByNickname()).thenReturn(NICKNAME_ALICE);

        // Act & Assert
        assertThrows(PickCardException.class,
                () -> controller.pickCard(GAME_ID, NICKNAME_BOB, CARD_ID));
        assertDoesNotThrow(() -> verify(game, never()).managePickCard(NICKNAME_BOB, CARD_ID));
    }

    /**
     * Verifies that picking a card in a non-existent game throws an exception.
     */
    @Test
    @DisplayName("pickCard_WhenGameNotFound_ThrowsGameNotFoundException")
    void pickCard_WhenGameNotFound_ThrowsGameNotFoundException() {
        // Arrange – no game in controller

        // Act & Assert
        assertThrows(GameNotFoundException.class,
                () -> controller.pickCard(UNKNOWN_GAME_ID, NICKNAME_ALICE, CARD_ID));
    }

    // ================================================================== skipExtraPick

    /**
     * Verifies that the current player can skip the optional extra card pick.
     */
    @Test
    @DisplayName("skipExtraPick_WhenCalledByCurrentPlayer_DelegatesToGame")
    void skipExtraPick_WhenCalledByCurrentPlayer_DelegatesToGame() {
        // Arrange
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);
        when(game.getCurrentPlayerByNickname()).thenReturn(NICKNAME_ALICE);

        // Act & Assert
        assertDoesNotThrow(() -> controller.skipExtraPick(GAME_ID, NICKNAME_ALICE));
        assertDoesNotThrow(() -> verify(game).manageSkipExtraPick());
    }

    /**
     * Verifies that a non-current player cannot skip the extra pick.
     */
    @Test
    @DisplayName("skipExtraPick_WhenCalledByNonCurrentPlayer_ThrowsGameException")
    void skipExtraPick_WhenCalledByNonCurrentPlayer_ThrowsGameException() {
        // Arrange
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);
        when(game.getCurrentPlayerByNickname()).thenReturn(NICKNAME_ALICE);

        // Act & Assert
        assertThrows(GameException.class,
                () -> controller.skipExtraPick(GAME_ID, NICKNAME_BOB));
        assertDoesNotThrow(() -> verify(game, never()).manageSkipExtraPick());
    }

    /**
     * Verifies that skipping an extra pick in a non-existent game throws an exception.
     */
    @Test
    @DisplayName("skipExtraPick_WhenGameNotFound_ThrowsGameNotFoundException")
    void skipExtraPick_WhenGameNotFound_ThrowsGameNotFoundException() {
        // Arrange – no game in controller

        // Act & Assert
        assertThrows(GameNotFoundException.class,
                () -> controller.skipExtraPick(UNKNOWN_GAME_ID, NICKNAME_ALICE));
    }

    // ================================================================== skipTurn

    /**
     * Verifies that the current player can skip the current turn.
     */
    @Test
    @DisplayName("skipTurn_WhenCalledByCurrentPlayer_DelegatesToGame")
    void skipTurn_WhenCalledByCurrentPlayer_DelegatesToGame() {
        // Arrange
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);
        when(game.getCurrentPlayerByNickname()).thenReturn(NICKNAME_ALICE);

        // Act & Assert
        assertDoesNotThrow(() -> controller.skipTurn(GAME_ID, NICKNAME_ALICE));
        assertDoesNotThrow(() -> verify(game).manageSkipTurn());
    }

    /**
     * Verifies that a non-current player cannot skip the current turn.
     */
    @Test
    @DisplayName("skipTurn_WhenCalledByNonCurrentPlayer_ThrowsGameException")
    void skipTurn_WhenCalledByNonCurrentPlayer_ThrowsGameException() {
        // Arrange
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);
        when(game.getCurrentPlayerByNickname()).thenReturn(NICKNAME_ALICE);

        // Act & Assert
        assertThrows(GameException.class,
                () -> controller.skipTurn(GAME_ID, NICKNAME_BOB));
        assertDoesNotThrow(() -> verify(game, never()).manageSkipTurn());
    }

    /**
     * Verifies that skipping a turn in a non-existent game throws an exception.
     */
    @Test
    @DisplayName("skipTurn_WhenGameNotFound_ThrowsGameNotFoundException")
    void skipTurn_WhenGameNotFound_ThrowsGameNotFoundException() {
        // Arrange – no game in controller

        // Act & Assert
        assertThrows(GameNotFoundException.class,
                () -> controller.skipTurn(UNKNOWN_GAME_ID, NICKNAME_ALICE));
    }

    // ================================================================== getLeaderboard

    /**
     * Verifies that cached leaderboard entries are returned without accessing the database.
     *
     * @throws GameException if the cached leaderboard cannot be retrieved.
     */
    @Test
    @DisplayName("getLeaderboard_WhenCacheHit_ReturnsLeaderboardEntries")
    void getLeaderboard_WhenCacheHit_ReturnsLeaderboardEntries() throws GameException {
        // Arrange – inject a non-empty leaderboard directly into the cache
        List<LeaderboardEntry> entries = List.of(mock(LeaderboardEntry.class));
        putInLeaderboardCache(LEADERBOARD_PLAYERS, entries);

        // Act
        List<LeaderboardEntry> actual = controller.getLeaderboard(LEADERBOARD_PLAYERS);

        // Assert
        assertEquals(entries, actual);
    }

    /**
     * Verifies that requesting a leaderboard not present in the cache throws an exception.
     */
    @Test
    @DisplayName("getLeaderboard_WhenCacheMiss_ThrowsGameException")
    void getLeaderboard_WhenCacheMiss_ThrowsGameException() {
        // Arrange – request a numPlayers key that was never loaded (e.g. 1)
        int uncachedNumPlayers = 1;

        // Act & Assert
        assertThrows(GameException.class,
                () -> controller.getLeaderboard(uncachedNumPlayers));
    }

    // ================================================================== getGames

    /**
     * Verifies that game information is returned when one game is registered.
     */
    @Test
    @DisplayName("getGames_WhenOneGameExists_ReturnsOneGameInfo")
    void getGames_WhenOneGameExists_ReturnsOneGameInfo() {
        // Arrange
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);
        when(game.getNumPlayers()).thenReturn(NUM_PLAYERS);
        when(game.getCurrentPlayersNumber()).thenReturn(CURRENT_PLAYERS);
        when(game.getAvailableTotems()).thenReturn(new ArrayList<>());

        // Act
        ArrayList<GameInfo> actual = controller.getGames();

        // Assert
        assertEquals(ONE_GAME, actual.size());
    }

    /**
     * Verifies that an empty list is returned when no games are registered.
     */
    @Test
    @DisplayName("getGames_WhenNoGamesExist_ReturnsEmptyList")
    void getGames_WhenNoGamesExist_ReturnsEmptyList() {
        // Arrange – no game added

        // Act
        ArrayList<GameInfo> actual = controller.getGames();

        // Assert
        assertEquals(NO_GAMES, actual.size());
    }

    // ================================================================== endGame

    /**
     * Verifies that ending an existing game delegates the end operation to that game.
     */
    @Test
    @DisplayName("endGame_WhenGameExists_DelegatesEndToGame")
    void endGame_WhenGameExists_DelegatesEndToGame() {
        // Arrange
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);

        // Act & Assert
        assertDoesNotThrow(() -> controller.endGame(GAME_ID, NICKNAME_ALICE));
        assertDoesNotThrow(() -> verify(game).end(NICKNAME_ALICE));
    }

    /**
     * Verifies that ending an existing game removes it from the controller.
     */
    @Test
    @DisplayName("endGame_WhenGameExists_RemovesGameFromController")
    void endGame_WhenGameExists_RemovesGameFromController() {
        // Arrange
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);

        // Act
        assertDoesNotThrow(() -> controller.endGame(GAME_ID, NICKNAME_ALICE));

        // Assert
        assertEquals(NO_GAMES, controller.getGames().size());
    }

    /**
     * Verifies that ending a non-existent game throws an exception.
     */
    @Test
    @DisplayName("endGame_WhenGameNotFound_ThrowsGameNotFoundException")
    void endGame_WhenGameNotFound_ThrowsGameNotFoundException() {
        // Arrange – no game in controller

        // Act & Assert
        assertThrows(GameNotFoundException.class,
                () -> controller.endGame(UNKNOWN_GAME_ID, NICKNAME_ALICE));
    }

    // ================================================================== onEndOfGame

    /**
     * Verifies that the controller removes a completed game.
     */
    @Test
    @DisplayName("onEndOfGame_WhenGameExists_RemovesGame")
    void onEndOfGame_WhenGameExists_RemovesGame() {
        // Arrange
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);
        when(game.getNumPlayers()).thenReturn(NUM_PLAYERS);

        // Act
        controller.onEndOfGame(GAME_ID);

        // Assert
        assertEquals(NO_GAMES, controller.getGames().size());
    }

    /**
     * Verifies that completing a game retrieves its player count to refresh the leaderboard cache.
     */
    @Test
    @DisplayName("onEndOfGame_WhenGameExists_RefreshesLeaderboardCache")
    void onEndOfGame_WhenGameExists_RefreshesLeaderboardCache() {
        // Arrange
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);
        when(game.getNumPlayers()).thenReturn(NUM_PLAYERS);

        // Act
        controller.onEndOfGame(GAME_ID);

        // Assert – getNumPlayers() was called to know which cache to refresh
        verify(game).getNumPlayers();
    }

    /**
     * Verifies that receiving a completion event for an unknown game does not throw an exception.
     */
    @Test
    @DisplayName("onEndOfGame_WhenGameNotFound_DoesNotThrow")
    void onEndOfGame_WhenGameNotFound_DoesNotThrow() {
        // Arrange – no game in controller

        // Act & Assert
        assertDoesNotThrow(() -> controller.onEndOfGame(UNKNOWN_GAME_ID));
    }

    // ================================================================== removeView

    /**
     * Verifies that a view is removed from an existing game.
     */
    @Test
    @DisplayName("removeView_WhenGameExists_DelegatesViewRemovalToGame")
    void removeView_WhenGameExists_DelegatesViewRemovalToGame() {
        // Arrange
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);

        // Act
        controller.removeView(GAME_ID, virtualView);

        // Assert
        verify(game).removeView(virtualView);
    }

    /**
     * Verifies that removing a view from an unknown game does not throw an exception.
     */
    @Test
    @DisplayName("removeView_WhenGameDoesNotExist_DoesNotThrow")
    void removeView_WhenGameDoesNotExist_DoesNotThrow() {
        // Arrange – no game in controller

        // Act & Assert
        assertDoesNotThrow(() -> controller.removeView(UNKNOWN_GAME_ID, virtualView));
    }

    // ================================================================== validateNickname – OR branch coverage

    /**
     * Covers the second operand of (nickname == null || nickname.isBlank()):
     * nickname is not null but IS blank → same exception, different branch.
     * Already present as joinGame_WhenNicknameIsBlank, kept for clarity.
     *
     * Covers the second operand of (length < 3 || length > 20):
     * nickname is not too short but IS too long.
     */
    @Test
    @DisplayName("joinGame_WhenNicknameExactlyTooLong_ThrowsGameException")
    void joinGame_WhenNicknameExactlyTooLong_ThrowsGameException() {
        // Arrange – length == 21, passes the < 3 check but fails the > 20 check
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);
        String nicknameTwentyOneChars = "A".repeat(21);

        // Act & Assert
        assertThrows(GameException.class,
                () -> controller.joinGame(GAME_ID, nicknameTwentyOneChars, FIRST_TOTEM, virtualView));
    }

    /**
     * Verifies that a nickname with the minimum permitted length passes validation.
     */
    @Test
    @DisplayName("joinGame_WhenNicknameExactlyMinLength_DoesNotThrowForLength")
    void joinGame_WhenNicknameExactlyMinLength_DoesNotThrowForLength() {
        // Arrange – length == 3, passes both length branches; blocked later by lobby check
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);
        when(game.isLobbyFull()).thenReturn(false);
        when(game.isNicknameTaken("Ali")).thenReturn(false);
        when(game.isTotemTaken(FIRST_TOTEM)).thenReturn(false);
        String nicknameThreeChars = "Ali";

        // Act & Assert – passes validateNickname entirely
        assertDoesNotThrow(() ->
                controller.joinGame(GAME_ID, nicknameThreeChars, FIRST_TOTEM, virtualView));
    }

    /**
     * Verifies that a nickname with the maximum permitted length passes validation.
     */
    @Test
    @DisplayName("joinGame_WhenNicknameExactlyMaxLength_DoesNotThrowForLength")
    void joinGame_WhenNicknameExactlyMaxLength_DoesNotThrowForLength() {
        // Arrange – length == 20, passes both length branches
        addGameToController(game);
        when(game.getId()).thenReturn(GAME_ID);
        when(game.isLobbyFull()).thenReturn(false);
        String nicknameTwentyChars = "A".repeat(20);
        when(game.isNicknameTaken(nicknameTwentyChars)).thenReturn(false);
        when(game.isTotemTaken(FIRST_TOTEM)).thenReturn(false);

        // Act & Assert – passes validateNickname entirely
        assertDoesNotThrow(() ->
                controller.joinGame(GAME_ID, nicknameTwentyChars, FIRST_TOTEM, virtualView));
    }

    // ================================================================== createGame – validateNickname

    /**
     * Verifies that game creation is rejected when the nickname contains invalid characters.
     */
    @Test
    @DisplayName("createGame_WhenNicknameIsInvalid_ThrowsGameException")
    void createGame_WhenNicknameIsInvalid_ThrowsGameException() {
        // Arrange – special char triggers validateNickname before any game is created

        // Act & Assert
        assertThrows(GameException.class,
                () -> controller.createGame(INVALID_NICKNAME_SPECIAL, FIRST_TOTEM, NUM_PLAYERS, GAME_ID, virtualView, null));
    }

    /**
     * Verifies that game creation is rejected when the nickname is null.
     */
    @Test
    @DisplayName("createGame_WhenNicknameIsNull_ThrowsGameException")
    void createGame_WhenNicknameIsNull_ThrowsGameException() {
        // Arrange – null triggers validateNickname immediately

        // Act & Assert
        assertThrows(GameException.class,
                () -> controller.createGame(INVALID_NICKNAME_NULL, FIRST_TOTEM, NUM_PLAYERS, GAME_ID, virtualView, null));
    }
}