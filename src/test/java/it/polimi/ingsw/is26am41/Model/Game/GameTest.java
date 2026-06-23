package it.polimi.ingsw.is26am41.Model.Game;

import it.polimi.ingsw.is26am41.BoardFactory.BoardFactory;
import it.polimi.ingsw.is26am41.Database.LeaderboardService;
import it.polimi.ingsw.is26am41.Model.Board.*;
import it.polimi.ingsw.is26am41.Model.Cards.Decks.BuildingDeckInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Decks.TribeDeckInterface;
import it.polimi.ingsw.is26am41.Model.EndOfGameObserver;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;
import it.polimi.ingsw.is26am41.Model.Game.States.GameState;
import it.polimi.ingsw.is26am41.Model.Player.MyTribe;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the {@link Game} class.
 *
 * <p>Follows the best practices described in the reference article:
 * <ol>
 *   <li>Naming: {@code MethodName_StateUnderTest_ExpectedBehavior}</li>
 *   <li>AAA Pattern: every test is structured with Arrange / Act / Assert sections</li>
 *   <li>No complex logic in tests (no {@code if/for/while/switch})</li>
 *   <li>One Act per test method</li>
 *   <li>Helper methods centralise repeated setup
 *       ({@link #setUp()}, {@link #createSecondView()},
 *       {@link #getAnotherTotem(Totem)}, {@link #setPrivateRow(Game, String, CardRowInterface)})</li>
 *   <li>One concern per test</li>
 *   <li>Mock objects for all external collaborators (Mockito strict-stub mode via
 *       {@link ExtendWith})</li>
 *   <li>Focus on methods with complex logic ({@code managePickCard} has 7 dedicated tests)</li>
 *   <li>No I/O or network calls — tests run fast</li>
 *   <li>No magic strings or numbers: all literal values are named constants</li>
 * </ol>
 */
@ExtendWith(MockitoExtension.class)
class GameTest {

    // ================================================================== mocks

    /** Mock for the factory that builds all board components. */
    @Mock private BoardFactory          boardFactory;

    /** Mock for the first player's virtual view. */
    @Mock private VirtualView           virtualView;

    /** Mock for the controller-side end-of-game observer. */
    @Mock private EndOfGameObserver     controllerObserver;

    /** Mock for the server-side end-of-game observer. */
    @Mock private EndOfGameObserver     serverObserver;

    /** Mock for the turn order tile built by the factory. */
    @Mock private TurnOrderTileInterface turnOrderTile;

    /** Mock for the offer track built by the factory. */
    @Mock private OfferTrackInterface   offerTrack;

    /** Mock for the building deck built by the factory. */
    @Mock private BuildingDeckInterface buildingDeck;

    /** Mock for the tribe deck built by the factory. */
    @Mock private TribeDeckInterface    tribeDeck;

    /** Mock for the game state used in delegation tests. */
    @Mock private GameState             mockState;

    /** Mock for the leaderboard service injected into Game. */
    @Mock private LeaderboardService    leaderboardService;

    // ================================================================== SUT

    /** The {@link Game} instance under test, recreated before each test. */
    private Game game;

    // ================================================================== constants

    /** Game identifier supplied at construction. */
    private static final int    GAME_ID            = 42;

    /** Total number of players for the game lobby. */
    private static final int    NUM_PLAYERS        = 2;

    /** Nickname of the first player registered at construction. */
    private static final String FIRST_NICKNAME     = "Alice";

    /** Nickname of the second player added in multi-player tests. */
    private static final String SECOND_NICKNAME    = "Bob";

    /** A nickname that is never registered, used to test not-found paths. */
    private static final String UNKNOWN_NICKNAME   = "Ghost";

    /** Nickname returned by a mocked current player. */
    private static final String CURRENT_NICKNAME   = "CurrentOne";

    /** Totem assigned to the first player at construction. */
    private static final Totem  FIRST_TOTEM        = Totem.values()[0];

    /** Offer tile identifier used in place-totem tests. */
    private static final char   OFFER_TILE_ID      = 'A';

    /** Card identifier that is placed in the upper row during tests. */
    private static final int    CARD_IN_UPPER_ROW  = 99;

    /** Card identifier that is placed in the lower row during tests. */
    private static final int    CARD_IN_LOWER_ROW  = 77;

    /** Card identifier used to test restricted (event/sustenance) card paths. */
    private static final int    RESTRICTED_CARD_ID = 55;

    /** Card identifier that does not exist on either row. */
    private static final int    UNKNOWN_CARD_ID    = 1;

    /** Food amount assigned to a mocked player in snapshot tests. */
    private static final int    PLAYER_FOOD_AMOUNT = 5;

    /** Expected round value immediately after construction. */
    private static final int    INITIAL_ROUND      = 0;

    /** Expected round value after a single call to {@code incRound}. */
    private static final int    ROUND_AFTER_INC    = 1;

    /** List index of the first player. */
    private static final int    FIRST_PLAYER_INDEX = 0;

    /** List index of the second player. */
    private static final int    SECOND_PLAYER_IDX  = 1;

    /** Expected player count immediately after construction. */
    private static final int    ONE_PLAYER         = 1;

    // ================================================================== setup helpers

    /**
     * Creates a fresh {@link Game} instance before each test by stubbing the
     * {@link BoardFactory} and allowing the {@link VirtualView} to silently
     * receive the {@link GameCreatedEvent} fired in the constructor.
     */
    @BeforeEach
    void setUp() throws CreateGameException {
        stubBoardFactory();
        game = new Game(
                GAME_ID, NUM_PLAYERS, FIRST_NICKNAME, FIRST_TOTEM,
                virtualView, boardFactory, controllerObserver, serverObserver,
                leaderboardService
        );
    }

    /**
     * Stubs all {@link BoardFactory} methods required by the {@link Game} constructor.
     */
    private void stubBoardFactory() {
        when(boardFactory.buildTurnOrderTile(NUM_PLAYERS)).thenReturn(turnOrderTile);
        when(boardFactory.buildOfferTrack(NUM_PLAYERS)).thenReturn(offerTrack);
        when(boardFactory.buildBuildingDeck(NUM_PLAYERS)).thenReturn(buildingDeck);
        when(boardFactory.buildTribeDeck(NUM_PLAYERS)).thenReturn(tribeDeck);
    }

    /**
     * Creates an additional {@link VirtualView} mock for tests involving multiple players.
     *
     * @return a new {@link VirtualView} mock instance
     */
    private VirtualView createSecondView() {
        return mock(VirtualView.class);
    }

    /**
     * Returns the first {@link Totem} value that is not equal to {@code exclude}.
     *
     * @param exclude the totem to skip
     * @return a different totem
     * @throws IllegalStateException if no other totem is available
     */
    private static Totem getAnotherTotem(Totem exclude) {
        return Arrays.stream(Totem.values())
                .filter(t -> t != exclude)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No other Totem available"));
    }

    /**
     * Uses reflection to replace a private {@link CardRowInterface} field inside
     * {@link Game} without modifying production code.
     *
     * @param target    the {@link Game} instance to modify
     * @param fieldName the name of the private field
     * @param value     the replacement value
     * @throws Exception if reflection fails
     */
    private static void setPrivateRow(Game target, String fieldName, CardRowInterface value)
            throws Exception {
        java.lang.reflect.Field field = Game.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    // ================================================================== getId

    /**
     * Verifies that {@code getId} returns the identifier supplied at construction.
     */
    @Test
    @DisplayName("getId_Always_ReturnsIdSuppliedAtConstruction")
    void getId_Always_ReturnsIdSuppliedAtConstruction() {
        // Act
        int actual = game.getId();

        // Assert
        assertEquals(GAME_ID, actual);
    }

    // ================================================================== getNumPlayers

    /**
     * Verifies that {@code getNumPlayers} returns the value supplied at construction.
     */
    @Test
    @DisplayName("getNumPlayers_Always_ReturnsNumPlayersSuppliedAtConstruction")
    void getNumPlayers_Always_ReturnsNumPlayersSuppliedAtConstruction() {
        // Act
        int actual = game.getNumPlayers();

        // Assert
        assertEquals(NUM_PLAYERS, actual);
    }

    // ================================================================== getCurrentPlayersNumber

    /**
     * Verifies that immediately after construction exactly one player has been registered.
     */
    @Test
    @DisplayName("getCurrentPlayersNumber_AfterConstruction_ReturnsOne")
    void getCurrentPlayersNumber_AfterConstruction_ReturnsOne() {
        // Act
        int actual = game.getCurrentPlayersNumber();

        // Assert
        assertEquals(ONE_PLAYER, actual);
    }

    // ================================================================== isLobbyFull

    /**
     * Verifies that {@code isLobbyFull} returns {@code false} when only one of two
     * required players has joined.
     */
    @Test
    @DisplayName("isLobbyFull_WhenLobbyIsNotFull_ReturnsFalse")
    void isLobbyFull_WhenLobbyIsNotFull_ReturnsFalse() {
        // Act
        boolean actual = game.isLobbyFull();

        // Assert
        assertFalse(actual);
    }

    /**
     * Verifies that {@code isLobbyFull} returns {@code true} when all required
     * players have joined.
     */
    @Test
    @DisplayName("isLobbyFull_WhenLobbyIsFull_ReturnsTrue")
    void isLobbyFull_WhenLobbyIsFull_ReturnsTrue() {
        // Arrange
        Totem secondTotem = getAnotherTotem(FIRST_TOTEM);
        game.addPlayerToList(SECOND_NICKNAME, secondTotem, createSecondView());

        // Act
        boolean actual = game.isLobbyFull();

        // Assert
        assertTrue(actual);
    }

    // ================================================================== isNicknameTaken

    /**
     * Verifies that {@code isNicknameTaken} returns {@code true} for a nickname
     * that was registered at construction.
     */
    @Test
    @DisplayName("isNicknameTaken_WhenNicknameExists_ReturnsTrue")
    void isNicknameTaken_WhenNicknameExists_ReturnsTrue() {
        // Act
        boolean actual = game.isNicknameTaken(FIRST_NICKNAME);

        // Assert
        assertTrue(actual);
    }

    /**
     * Verifies that {@code isNicknameTaken} returns {@code false} for a nickname
     * that was never registered.
     */
    @Test
    @DisplayName("isNicknameTaken_WhenNicknameDoesNotExist_ReturnsFalse")
    void isNicknameTaken_WhenNicknameDoesNotExist_ReturnsFalse() {
        // Act
        boolean actual = game.isNicknameTaken(UNKNOWN_NICKNAME);

        // Assert
        assertFalse(actual);
    }

    // ================================================================== isTotemTaken

    /**
     * Verifies that {@code isTotemTaken} returns {@code true} for a totem
     * already assigned to a player.
     */
    @Test
    @DisplayName("isTotemTaken_WhenTotemIsInUse_ReturnsTrue")
    void isTotemTaken_WhenTotemIsInUse_ReturnsTrue() {
        // Act
        boolean actual = game.isTotemTaken(FIRST_TOTEM);

        // Assert
        assertTrue(actual);
    }

    /**
     * Verifies that {@code isTotemTaken} returns {@code false} for a totem
     * not yet assigned to any player.
     */
    @Test
    @DisplayName("isTotemTaken_WhenTotemIsNotInUse_ReturnsFalse")
    void isTotemTaken_WhenTotemIsNotInUse_ReturnsFalse() {
        // Arrange
        Totem unusedTotem = getAnotherTotem(FIRST_TOTEM);

        // Act
        boolean actual = game.isTotemTaken(unusedTotem);

        // Assert
        assertFalse(actual);
    }

    // ================================================================== getAvailableTotems

    /**
     * Verifies that the taken totem is absent from the list returned by
     * {@code getAvailableTotems}.
     */
    @Test
    @DisplayName("getAvailableTotems_WhenOneTotemTaken_DoesNotContainThatTotem")
    void getAvailableTotems_WhenOneTotemTaken_DoesNotContainThatTotem() {
        // Act
        List<Totem> actual = game.getAvailableTotems();

        // Assert
        assertFalse(actual.contains(FIRST_TOTEM));
    }

    /**
     * Verifies that the size of the available totems list is reduced by one
     * for each totem that has been taken.
     */
    @Test
    @DisplayName("getAvailableTotems_WhenOneTotemTaken_ReturnsTotalMinusOne")
    void getAvailableTotems_WhenOneTotemTaken_ReturnsTotalMinusOne() {
        // Arrange
        int expectedSize = Totem.values().length - ONE_PLAYER;

        // Act
        List<Totem> actual = game.getAvailableTotems();

        // Assert
        assertEquals(expectedSize, actual.size());
    }

    // ================================================================== getCurrentEra / setCurrentEra

    /**
     * Verifies that the current era is {@link Era#I} immediately after construction.
     */
    @Test
    @DisplayName("getCurrentEra_AfterConstruction_ReturnsEraI")
    void getCurrentEra_AfterConstruction_ReturnsEraI() {
        // Act
        Era actual = game.getCurrentEra();

        // Assert
        assertEquals(Era.I, actual);
    }

    /**
     * Verifies that {@code setCurrentEra} updates the era returned by
     * {@code getCurrentEra}.
     */
    @Test
    @DisplayName("setCurrentEra_WhenCalledWithEraII_UpdatesCurrentEra")
    void setCurrentEra_WhenCalledWithEraII_UpdatesCurrentEra() {
        // Arrange
        Era newEra = Era.II;

        // Act
        game.setCurrentEra(newEra);

        // Assert
        assertEquals(newEra, game.getCurrentEra());
    }

    // ================================================================== getCurrentRound / incRound

    /**
     * Verifies that the round counter is zero immediately after construction.
     */
    @Test
    @DisplayName("getCurrentRound_AfterConstruction_ReturnsZero")
    void getCurrentRound_AfterConstruction_ReturnsZero() {
        // Act
        int actual = game.getCurrentRound();

        // Assert
        assertEquals(INITIAL_ROUND, actual);
    }

    /**
     * Verifies that {@code incRound} increments the round counter by exactly one.
     */
    @Test
    @DisplayName("incRound_WhenCalled_IncrementsRoundByOne")
    void incRound_WhenCalled_IncrementsRoundByOne() {
        // Act
        game.incRound();

        // Assert
        assertEquals(ROUND_AFTER_INC, game.getCurrentRound());
    }

    // ================================================================== setCurrentPlayer / getCurrentPlayer

    /**
     * Verifies that {@code setCurrentPlayer(int)} selects the correct player
     * from the current players-order list by index.
     */
    @Test
    @DisplayName("setCurrentPlayer_ByIndex_SetsCorrectPlayerFromPlayersOrder")
    void setCurrentPlayer_ByIndex_SetsCorrectPlayerFromPlayersOrder() {
        // Arrange
        PlayerInterface firstPlayer  = mock(PlayerInterface.class);
        PlayerInterface secondPlayer = mock(PlayerInterface.class);
        game.setPlayersOrder(new ArrayList<>(List.of(firstPlayer, secondPlayer)));

        // Act
        game.setCurrentPlayer(SECOND_PLAYER_IDX);

        // Assert
        assertSame(secondPlayer, game.getCurrentPlayer());
    }

    /**
     * Verifies that {@code setCurrentPlayer(PlayerInterface)} stores the given
     * player directly as the current player.
     */
    @Test
    @DisplayName("setCurrentPlayer_ByObject_SetsPlayerDirectly")
    void setCurrentPlayer_ByObject_SetsPlayerDirectly() {
        // Arrange
        PlayerInterface player = mock(PlayerInterface.class);

        // Act
        game.setCurrentPlayer(player);

        // Assert
        assertSame(player, game.getCurrentPlayer());
    }

    /**
     * Verifies that {@code getCurrentPlayerByNickname} returns the nickname of
     * the player that was set as current.
     */
    @Test
    @DisplayName("getCurrentPlayerByNickname_WhenCurrentPlayerIsSet_ReturnsItsNickname")
    void getCurrentPlayerByNickname_WhenCurrentPlayerIsSet_ReturnsItsNickname() {
        // Arrange
        PlayerInterface player = mock(PlayerInterface.class);
        when(player.getNickname()).thenReturn(CURRENT_NICKNAME);
        game.setCurrentPlayer(player);

        // Act
        String actual = game.getCurrentPlayerByNickname();

        // Assert
        assertEquals(CURRENT_NICKNAME, actual);
    }

    // ================================================================== setPlayersOrder / getPlayersOrder

    /**
     * Verifies that {@code getPlayersOrder} returns exactly the list supplied
     * to {@code setPlayersOrder}.
     */
    @Test
    @DisplayName("getPlayersOrder_AfterSetPlayersOrder_ReturnsSameList")
    void getPlayersOrder_AfterSetPlayersOrder_ReturnsSameList() {
        // Arrange
        ArrayList<PlayerInterface> order = new ArrayList<>(List.of(mock(PlayerInterface.class)));

        // Act
        game.setPlayersOrder(order);

        // Assert
        assertSame(order, game.getPlayersOrder());
    }

    // ================================================================== board accessors

    /**
     * Verifies that {@code getCardRow(true)} returns a non-null upper row.
     */
    @Test
    @DisplayName("getCardRow_WhenUpperRequested_ReturnsNonNullRow")
    void getCardRow_WhenUpperRequested_ReturnsNonNullRow() {
        // Act
        CardRowInterface actual = game.getCardRow(true);

        // Assert
        assertNotNull(actual);
    }

    /**
     * Verifies that {@code getCardRow(false)} returns a non-null lower row.
     */
    @Test
    @DisplayName("getCardRow_WhenLowerRequested_ReturnsNonNullRow")
    void getCardRow_WhenLowerRequested_ReturnsNonNullRow() {
        // Act
        CardRowInterface actual = game.getCardRow(false);

        // Assert
        assertNotNull(actual);
    }

    /**
     * Verifies that {@code getTurnOrderTile} returns the tile produced by the factory.
     */
    @Test
    @DisplayName("getTurnOrderTile_Always_ReturnsTileFromFactory")
    void getTurnOrderTile_Always_ReturnsTileFromFactory() {
        // Act
        TurnOrderTileInterface actual = game.getTurnOrderTile();

        // Assert
        assertSame(turnOrderTile, actual);
    }

    /**
     * Verifies that {@code getOfferTrack} returns the track produced by the factory.
     */
    @Test
    @DisplayName("getOfferTrack_Always_ReturnsTrackFromFactory")
    void getOfferTrack_Always_ReturnsTrackFromFactory() {
        // Act
        OfferTrackInterface actual = game.getOfferTrack();

        // Assert
        assertSame(offerTrack, actual);
    }

    /**
     * Verifies that {@code getTribeDeck} returns the deck produced by the factory.
     */
    @Test
    @DisplayName("getTribeDeck_Always_ReturnsDeckFromFactory")
    void getTribeDeck_Always_ReturnsDeckFromFactory() {
        // Act
        TribeDeckInterface actual = game.getTribeDeck();

        // Assert
        assertSame(tribeDeck, actual);
    }

    /**
     * Verifies that {@code getBuildingDeck} returns the deck produced by the factory.
     */
    @Test
    @DisplayName("getBuildingDeck_Always_ReturnsDeckFromFactory")
    void getBuildingDeck_Always_ReturnsDeckFromFactory() {
        // Act
        BuildingDeckInterface actual = game.getBuildingDeck();

        // Assert
        assertSame(buildingDeck, actual);
    }

    // ================================================================== getPlayers

    /**
     * Verifies that the players list contains the first player registered at construction.
     */
    @Test
    @DisplayName("getPlayers_AfterConstruction_ContainsFirstPlayer")
    void getPlayers_AfterConstruction_ContainsFirstPlayer() {
        // Act
        List<PlayerInterface> actual = game.getPlayers();

        // Assert
        assertEquals(FIRST_NICKNAME, actual.get(FIRST_PLAYER_INDEX).getNickname());
    }

    // ================================================================== addPlayer

    /**
     * Verifies that {@code addPlayer} delegates to the current game state.
     */
    @Test
    @DisplayName("addPlayer_Always_DelegatesToCurrentState")
    void addPlayer_Always_DelegatesToCurrentState() throws Exception {
        // Arrange
        game.currentState = mockState;
        Totem secondTotem = getAnotherTotem(FIRST_TOTEM);
        VirtualView secondView = createSecondView();

        // Act
        game.addPlayer(SECOND_NICKNAME, secondTotem, secondView);

        // Assert
        verify(mockState).addPlayer(SECOND_NICKNAME, secondTotem, secondView);
    }

    // ================================================================== managePlaceTotem

    /**
     * Verifies that {@code managePlaceTotem} resolves the player and tile, then
     * delegates to the current state.
     */
    @Test
    @DisplayName("managePlaceTotem_WhenPlayerExists_DelegatesToState")
    void managePlaceTotem_WhenPlayerExists_DelegatesToState() throws Exception {
        // Arrange
        game.currentState = mockState;
        OfferTileInterface tile = mock(OfferTileInterface.class);
        when(offerTrack.getTileById(OFFER_TILE_ID)).thenReturn(tile);

        // Act
        game.managePlaceTotem(FIRST_NICKNAME, OFFER_TILE_ID);

        // Assert
        verify(mockState).managePlaceTotem(any(PlayerInterface.class), eq(tile));
    }

    /**
     * Verifies that {@code managePlaceTotem} throws {@link PlayerNotFoundException}
     * when the nickname is not registered.
     */
    @Test
    @DisplayName("managePlaceTotem_WhenPlayerNotFound_ThrowsPlayerNotFoundException")
    void managePlaceTotem_WhenPlayerNotFound_ThrowsPlayerNotFoundException() {
        // Act & Assert
        assertThrows(PlayerNotFoundException.class,
                () -> game.managePlaceTotem(UNKNOWN_NICKNAME, OFFER_TILE_ID));
    }

    // ================================================================== managePickCard

    /**
     * Verifies that {@code managePickCard} delegates to the current state when
     * the card is found in the upper row.
     */
    @Test
    @DisplayName("managePickCard_WhenCardIsInUpperRow_DelegatesToState")
    void managePickCard_WhenCardIsInUpperRow_DelegatesToState() throws Exception {
        // Arrange
        CardRowInterface upperMock = mock(CardRowInterface.class);
        CardRowInterface lowerMock = mock(CardRowInterface.class);
        setPrivateRow(game, "upperRow", upperMock);
        setPrivateRow(game, "lowerRow", lowerMock);
        when(upperMock.containsCard(CARD_IN_UPPER_ROW)).thenReturn(true);
        doReturn(mock(it.polimi.ingsw.is26am41.Model.Cards.Pickable.class))
                .when(upperMock).getCardById(CARD_IN_UPPER_ROW);
        game.currentState = mockState;

        // Act
        game.managePickCard(FIRST_NICKNAME, CARD_IN_UPPER_ROW);

        // Assert
        verify(mockState).managePickCard(any(), any(), eq(upperMock));
    }

    /**
     * Verifies that {@code managePickCard} delegates to the current state when
     * the card is found in the lower row.
     */
    @Test
    @DisplayName("managePickCard_WhenCardIsInLowerRow_DelegatesToState")
    void managePickCard_WhenCardIsInLowerRow_DelegatesToState() throws Exception {
        // Arrange
        CardRowInterface upperMock = mock(CardRowInterface.class);
        CardRowInterface lowerMock = mock(CardRowInterface.class);
        setPrivateRow(game, "upperRow", upperMock);
        setPrivateRow(game, "lowerRow", lowerMock);
        when(upperMock.containsCard(CARD_IN_LOWER_ROW)).thenReturn(false);
        when(lowerMock.containsCard(CARD_IN_LOWER_ROW)).thenReturn(true);
        doReturn(mock(it.polimi.ingsw.is26am41.Model.Cards.Pickable.class))
                .when(lowerMock).getCardById(CARD_IN_LOWER_ROW);
        game.currentState = mockState;

        // Act
        game.managePickCard(FIRST_NICKNAME, CARD_IN_LOWER_ROW);

        // Assert
        verify(mockState).managePickCard(any(), any(), eq(lowerMock));
    }

    /**
     * Verifies that {@code managePickCard} throws {@link PickCardException} when
     * the requested card is an event card in the upper row.
     */
    @Test
    @DisplayName("managePickCard_WhenCardIsEventInUpperRow_ThrowsPickCardException")
    void managePickCard_WhenCardIsEventInUpperRow_ThrowsPickCardException() throws Exception {
        // Arrange
        CardRowInterface upperMock = mock(CardRowInterface.class);
        CardRowInterface lowerMock = mock(CardRowInterface.class);
        setPrivateRow(game, "upperRow", upperMock);
        setPrivateRow(game, "lowerRow", lowerMock);
        when(upperMock.containsCard(RESTRICTED_CARD_ID)).thenReturn(false);
        when(lowerMock.containsCard(RESTRICTED_CARD_ID)).thenReturn(false);
        when(upperMock.getEventCardIds()).thenReturn(List.of(RESTRICTED_CARD_ID));

        // Act & Assert
        assertThrows(PickCardException.class,
                () -> game.managePickCard(FIRST_NICKNAME, RESTRICTED_CARD_ID));
    }

    /**
     * Verifies that {@code managePickCard} throws {@link PickCardException} when
     * the requested card is a sustenance card in the upper row.
     */
    @Test
    @DisplayName("managePickCard_WhenCardIsSustenanceInUpperRow_ThrowsPickCardException")
    void managePickCard_WhenCardIsSustenanceInUpperRow_ThrowsPickCardException() throws Exception {
        // Arrange
        CardRowInterface upperMock = mock(CardRowInterface.class);
        CardRowInterface lowerMock = mock(CardRowInterface.class);
        setPrivateRow(game, "upperRow", upperMock);
        setPrivateRow(game, "lowerRow", lowerMock);
        when(upperMock.containsCard(RESTRICTED_CARD_ID)).thenReturn(false);
        when(lowerMock.containsCard(RESTRICTED_CARD_ID)).thenReturn(false);
        when(upperMock.getEventCardIds()).thenReturn(List.of());
        when(upperMock.getSustenanceCardIds()).thenReturn(List.of(RESTRICTED_CARD_ID));

        // Act & Assert
        assertThrows(PickCardException.class,
                () -> game.managePickCard(FIRST_NICKNAME, RESTRICTED_CARD_ID));
    }

    /**
     * Verifies that {@code managePickCard} throws {@link PickCardException} when
     * the requested card is an event card in the lower row.
     */
    @Test
    @DisplayName("managePickCard_WhenCardIsEventInLowerRow_ThrowsPickCardException")
    void managePickCard_WhenCardIsEventInLowerRow_ThrowsPickCardException() throws Exception {
        // Arrange
        CardRowInterface upperMock = mock(CardRowInterface.class);
        CardRowInterface lowerMock = mock(CardRowInterface.class);
        setPrivateRow(game, "upperRow", upperMock);
        setPrivateRow(game, "lowerRow", lowerMock);
        when(upperMock.containsCard(RESTRICTED_CARD_ID)).thenReturn(false);
        when(lowerMock.containsCard(RESTRICTED_CARD_ID)).thenReturn(false);
        when(upperMock.getEventCardIds()).thenReturn(List.of());
        when(upperMock.getSustenanceCardIds()).thenReturn(List.of());
        when(lowerMock.getEventCardIds()).thenReturn(List.of(RESTRICTED_CARD_ID));

        // Act & Assert
        assertThrows(PickCardException.class,
                () -> game.managePickCard(FIRST_NICKNAME, RESTRICTED_CARD_ID));
    }

    /**
     * Verifies that {@code managePickCard} throws {@link PickCardException} when
     * the requested card is a sustenance card in the lower row.
     */
    @Test
    @DisplayName("managePickCard_WhenCardIsSustenanceInLowerRow_ThrowsPickCardException")
    void managePickCard_WhenCardIsSustenanceInLowerRow_ThrowsPickCardException() throws Exception {
        // Arrange
        CardRowInterface upperMock = mock(CardRowInterface.class);
        CardRowInterface lowerMock = mock(CardRowInterface.class);
        setPrivateRow(game, "upperRow", upperMock);
        setPrivateRow(game, "lowerRow", lowerMock);
        when(upperMock.containsCard(RESTRICTED_CARD_ID)).thenReturn(false);
        when(lowerMock.containsCard(RESTRICTED_CARD_ID)).thenReturn(false);
        when(upperMock.getEventCardIds()).thenReturn(List.of());
        when(upperMock.getSustenanceCardIds()).thenReturn(List.of());
        when(lowerMock.getEventCardIds()).thenReturn(List.of());
        when(lowerMock.getSustenanceCardIds()).thenReturn(List.of(RESTRICTED_CARD_ID));

        // Act & Assert
        assertThrows(PickCardException.class,
                () -> game.managePickCard(FIRST_NICKNAME, RESTRICTED_CARD_ID));
    }

    /**
     * Verifies that {@code managePickCard} throws {@link PickCardException} when
     * the card does not exist in any row.
     */
    @Test
    @DisplayName("managePickCard_WhenCardNotFoundAnywhere_ThrowsPickCardException")
    void managePickCard_WhenCardNotFoundAnywhere_ThrowsPickCardException() throws Exception {
        // Arrange
        CardRowInterface upperMock = mock(CardRowInterface.class);
        CardRowInterface lowerMock = mock(CardRowInterface.class);
        setPrivateRow(game, "upperRow", upperMock);
        setPrivateRow(game, "lowerRow", lowerMock);
        when(upperMock.containsCard(UNKNOWN_CARD_ID)).thenReturn(false);
        when(lowerMock.containsCard(UNKNOWN_CARD_ID)).thenReturn(false);
        when(upperMock.getEventCardIds()).thenReturn(List.of());
        when(upperMock.getSustenanceCardIds()).thenReturn(List.of());
        when(lowerMock.getEventCardIds()).thenReturn(List.of());
        when(lowerMock.getSustenanceCardIds()).thenReturn(List.of());

        // Act & Assert
        assertThrows(PickCardException.class,
                () -> game.managePickCard(FIRST_NICKNAME, UNKNOWN_CARD_ID));
    }

    // ================================================================== manageSkipExtraPick

    /**
     * Verifies that {@code manageSkipExtraPick} delegates to the current game state.
     */
    @Test
    @DisplayName("manageSkipExtraPick_Always_DelegatesToCurrentState")
    void manageSkipExtraPick_Always_DelegatesToCurrentState() throws Exception {
        // Arrange
        game.currentState = mockState;

        // Act
        game.manageSkipExtraPick();

        // Assert
        verify(mockState).manageSkipExtraPick();
    }

    // ================================================================== changeState

    /**
     * Verifies that {@code changeState} calls {@code exit()} on the old state.
     */
    @Test
    @DisplayName("changeState_WhenCalled_ExitsOldState")
    void changeState_WhenCalled_ExitsOldState() throws Exception {
        // Arrange
        GameState oldState = mock(GameState.class);
        GameState newState = mock(GameState.class);
        game.currentState = oldState;

        // Act
        game.changeState(newState);

        // Assert
        verify(oldState).exit();
    }

    /**
     * Verifies that {@code changeState} calls {@code entry()} on the new state.
     */
    @Test
    @DisplayName("changeState_WhenCalled_EntersNewState")
    void changeState_WhenCalled_EntersNewState() throws Exception {
        // Arrange
        GameState oldState = mock(GameState.class);
        GameState newState = mock(GameState.class);
        game.currentState = oldState;

        // Act
        game.changeState(newState);

        // Assert
        verify(newState).entry();
    }

    /**
     * Verifies that {@code changeState} sets the new state as the current one.
     */
    @Test
    @DisplayName("changeState_WhenCalled_SetsNewStateAsCurrent")
    void changeState_WhenCalled_SetsNewStateAsCurrent() throws Exception {
        // Arrange
        GameState oldState = mock(GameState.class);
        GameState newState = mock(GameState.class);
        game.currentState = oldState;

        // Act
        game.changeState(newState);

        // Assert
        assertSame(newState, game.currentState);
    }

    // ================================================================== notifyObservers

    /**
     * Verifies that {@code notifyObservers} calls {@code accept} on the first registered view.
     */
    @Test
    @DisplayName("notifyObservers_WhenTwoViewsRegistered_CallsAcceptOnFirstView")
    void notifyObservers_WhenTwoViewsRegistered_CallsAcceptOnFirstView() throws Exception {
        // Arrange
        VirtualView secondView = createSecondView();
        game.addPlayerToList(SECOND_NICKNAME, getAnotherTotem(FIRST_TOTEM), secondView);
        GameEventInterface event = mock(GameEventInterface.class);

        // Act
        game.notifyObservers(event);

        // Assert
        verify(event).accept(virtualView);
    }

    /**
     * Verifies that {@code notifyObservers} calls {@code accept} on the second registered view.
     */
    @Test
    @DisplayName("notifyObservers_WhenTwoViewsRegistered_CallsAcceptOnSecondView")
    void notifyObservers_WhenTwoViewsRegistered_CallsAcceptOnSecondView() throws Exception {
        // Arrange
        VirtualView secondView = createSecondView();
        game.addPlayerToList(SECOND_NICKNAME, getAnotherTotem(FIRST_TOTEM), secondView);
        GameEventInterface event = mock(GameEventInterface.class);

        // Act
        game.notifyObservers(event);

        // Assert
        verify(event).accept(secondView);
    }

    /**
     * Verifies that {@code notifyObservers} does not propagate a {@link RemoteException}
     * thrown by a view, so other views can still be notified.
     */
    @Test
    @DisplayName("notifyObservers_WhenViewThrowsRemoteException_DoesNotPropagateException")
    void notifyObservers_WhenViewThrowsRemoteException_DoesNotPropagateException()
            throws Exception {
        // Arrange
        GameEventInterface event = mock(GameEventInterface.class);
        doThrow(new RemoteException("network error")).when(event).accept(virtualView);

        // Act & Assert
        assertDoesNotThrow(() -> game.notifyObservers(event));
    }

    // ================================================================== end

    /**
     * Verifies that {@code end} notifies the controller-side end-of-game observer.
     */
    @Test
    @DisplayName("end_WhenCalled_NotifiesControllerObserver")
    void end_WhenCalled_NotifiesControllerObserver() throws Exception {
        // Act
        game.end(FIRST_NICKNAME);

        // Assert
        verify(controllerObserver).onEndOfGame(GAME_ID);
    }

    /**
     * Verifies that {@code end} notifies the server-side end-of-game observer.
     */
    @Test
    @DisplayName("end_WhenCalled_NotifiesServerObserver")
    void end_WhenCalled_NotifiesServerObserver() throws Exception {
        // Act
        game.end(FIRST_NICKNAME);

        // Assert
        verify(serverObserver).onEndOfGame(GAME_ID);
    }

    // ================================================================== removeView

    /**
     * Verifies that a removed view does not receive future event notifications.
     */
    @Test
    @DisplayName("removeView_WhenViewRemoved_DoesNotReceiveFutureEvents")
    void removeView_WhenViewRemoved_DoesNotReceiveFutureEvents() throws Exception {
        // Arrange
        game.removeView(virtualView);
        GameEventInterface event = mock(GameEventInterface.class);

        // Act
        game.notifyObservers(event);

        // Assert
        verify(event, never()).accept(virtualView);
    }

    // ================================================================== getPlayerByNickname

    /**
     * Verifies that {@code getPlayerByNickname} returns the correct player
     * when the nickname is registered.
     */
    @Test
    @DisplayName("getPlayerByNickname_WhenPlayerExists_ReturnsCorrectPlayer")
    void getPlayerByNickname_WhenPlayerExists_ReturnsCorrectPlayer() throws Exception {
        // Act
        PlayerInterface actual = game.getPlayerByNickname(FIRST_NICKNAME);

        // Assert
        assertEquals(FIRST_NICKNAME, actual.getNickname());
    }

    /**
     * Verifies that {@code getPlayerByNickname} throws {@link PlayerNotFoundException}
     * when the nickname is not registered.
     */
    @Test
    @DisplayName("getPlayerByNickname_WhenPlayerNotFound_ThrowsPlayerNotFoundException")
    void getPlayerByNickname_WhenPlayerNotFound_ThrowsPlayerNotFoundException() {
        // Act & Assert
        assertThrows(PlayerNotFoundException.class,
                () -> game.getPlayerByNickname(UNKNOWN_NICKNAME));
    }

    // ================================================================== getPlayerWithExtraPick

    /**
     * Verifies that {@code getPlayerWithExtraPick} returns an empty {@link java.util.Optional}
     * when no player has the {@code EXTRA_PICK} added value.
     */
    @Test
    @DisplayName("getPlayerWithExtraPick_WhenNoPlayerHasExtraPick_ReturnsEmpty")
    void getPlayerWithExtraPick_WhenNoPlayerHasExtraPick_ReturnsEmpty() {
        // Act
        Optional<PlayerInterface> actual = game.getPlayerWithExtraPick();

        // Assert
        assertFalse(actual.isPresent());
    }

    /**
     * Verifies that {@code getPlayerWithExtraPick} returns the player that
     * has {@code EXTRA_PICK} set in their tribe.
     */
    @Test
    @DisplayName("getPlayerWithExtraPick_WhenOnePlayerHasExtraPick_ReturnsThatPlayer")
    void getPlayerWithExtraPick_WhenOnePlayerHasExtraPick_ReturnsThatPlayer() {
        // Arrange
        PlayerInterface extraPickPlayer = mock(PlayerInterface.class);
        MyTribe tribe = mock(MyTribe.class);
        when(extraPickPlayer.getTribe()).thenReturn(tribe);
        when(tribe.hasAddedValue(MyTribe.AddedValue.EXTRA_PICK)).thenReturn(true);
        game.getPlayers().add(extraPickPlayer);

        // Act
        Optional<PlayerInterface> actual = game.getPlayerWithExtraPick();

        // Assert
        assertSame(extraPickPlayer, actual.orElseThrow());
    }

    // ================================================================== buildSnapshot

    /**
     * Verifies that {@code buildSnapshot} returns a non-null {@link GameStartedEvent}
     * when the players order has been set.
     */
    @Test
    @DisplayName("buildSnapshot_WhenPlayersOrderSet_ReturnsNonNullEvent")
    void buildSnapshot_WhenPlayersOrderSet_ReturnsNonNullEvent() {
        // Arrange
        PlayerInterface player = mock(PlayerInterface.class);
        when(player.getNickname()).thenReturn(FIRST_NICKNAME);
        when(player.getTotem()).thenReturn(FIRST_TOTEM);
        when(player.getFood()).thenReturn(PLAYER_FOOD_AMOUNT);
        game.setPlayersOrder(new ArrayList<>(List.of(player)));

        OfferTileInterface tile = mock(OfferTileInterface.class);
        when(tile.getId()).thenReturn(OFFER_TILE_ID);
        when(offerTrack.getTilesInOrder()).thenReturn(List.of(tile));

        // Act
        GameStartedEvent actual = game.buildSnapshot();

        // Assert
        assertNotNull(actual);
    }
}