//package it.polimi.ingsw.is26am41.Model.Game;
//
//import it.polimi.ingsw.is26am41.BoardFactory.BoardFactory;
//import it.polimi.ingsw.is26am41.Model.Board.*;
//import it.polimi.ingsw.is26am41.Model.Cards.Decks.BuildingDeckInterface;
//import it.polimi.ingsw.is26am41.Model.Cards.Decks.TribeDeckInterface;
//import it.polimi.ingsw.is26am41.Model.EndOfGameObserver;
//import it.polimi.ingsw.is26am41.Model.Enums.Era;
//import it.polimi.ingsw.is26am41.Model.Enums.Totem;
//import it.polimi.ingsw.is26am41.Model.Exceptions.*;
//import it.polimi.ingsw.is26am41.Model.Game.Events.*;
//import it.polimi.ingsw.is26am41.Model.Game.States.GameState;
//import it.polimi.ingsw.is26am41.Model.Player.MyTribe;
//import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
//import it.polimi.ingsw.is26am41.Network.Server.VirtualView;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import java.rmi.RemoteException;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
///**
// * Unit tests for {@link Game}.
// *
// * <p>Best practices applied (ref: "Unit Testing Best Practices" article):
// * <ol>
// *   <li>Naming: {@code MethodName_StateUnderTest_ExpectedBehavior}</li>
// *   <li>AAA Pattern: every test is structured with Arrange / Act / Assert comments</li>
// *   <li>No complex logic in tests (no if/for/while/switch)</li>
// *   <li>One Act per test method</li>
// *   <li>Helper methods centralise repeated setup ({@code setUp}, {@code createSecondView},
// *       {@code getAnotherTotem}, {@code setPrivateRow})</li>
// *   <li>One concern per test</li>
// *   <li>Mock objects for all external collaborators (Mockito strict-stub mode)</li>
// *   <li>Focus on methods with complex logic ({@code managePickCard} gets 7 tests)</li>
// *   <li>No I/O or network calls → tests are fast</li>
// *   <li>No magic strings or numbers: all literal values are named constants</li>
// * </ol>
// */
//@ExtendWith(MockitoExtension.class)
//class GameTest {
//
//    // ================================================================== mocks
//
//    @Mock private BoardFactory           boardFactory;
//    @Mock private VirtualView            virtualView;
//    @Mock private EndOfGameObserver      controllerObserver;
//    @Mock private EndOfGameObserver      serverObserver;
//    @Mock private TurnOrderTileInterface turnOrderTile;
//    @Mock private OfferTrackInterface    offerTrack;
//    @Mock private BuildingDeckInterface  buildingDeck;
//    @Mock private TribeDeckInterface     tribeDeck;
//    @Mock private GameState              mockState;
//
//    // ================================================================== SUT
//
//    private Game game;
//
//    // ================================================================== named constants (best practice #10: no magic strings/numbers)
//
//    private static final int    GAME_ID            = 42;
//    private static final int    NUM_PLAYERS        = 2;
//    private static final String FIRST_NICKNAME     = "Alice";
//    private static final String SECOND_NICKNAME    = "Bob";
//    private static final String UNKNOWN_NICKNAME   = "Ghost";
//    private static final String CURRENT_NICKNAME   = "CurrentOne";
//    private static final Totem  FIRST_TOTEM        = Totem.values()[0];
//    private static final char   OFFER_TILE_ID      = 'A';
//    private static final int    CARD_IN_UPPER_ROW  = 99;
//    private static final int    CARD_IN_LOWER_ROW  = 77;
//    private static final int    RESTRICTED_CARD_ID = 55;
//    private static final int    UNKNOWN_CARD_ID    = 1;
//    private static final int    PLAYER_FOOD_AMOUNT = 5;
//    private static final int    INITIAL_ROUND      = 0;
//    private static final int    ROUND_AFTER_INC    = 1;
//    private static final int    FIRST_PLAYER_INDEX = 0;
//    private static final int    SECOND_PLAYER_IDX  = 1;
//    private static final int    ONE_PLAYER         = 1;
//    private static final int    TWO_PLAYERS        = 2;
//    private static final int    TWO_INVOCATIONS    = 2;
//
//    // ================================================================== setup helper methods (best practice #5)
//
//    @BeforeEach
//    void setUp() throws CreateGameException {
//        stubBoardFactory();
//        stubVirtualViewForGameCreatedEvent();
//
//        game = new Game(
//                GAME_ID, NUM_PLAYERS, FIRST_NICKNAME, FIRST_TOTEM,
//                virtualView, boardFactory, controllerObserver, serverObserver
//        );
//    }
//
//    /** Stubs all BoardFactory methods needed by the Game constructor. */
//    private void stubBoardFactory() {
//        when(boardFactory.buildTurnOrderTile(NUM_PLAYERS)).thenReturn(turnOrderTile);
//        when(boardFactory.buildOfferTrack(NUM_PLAYERS)).thenReturn(offerTrack);
//        when(boardFactory.buildBuildingDeck(NUM_PLAYERS)).thenReturn(buildingDeck);
//        when(boardFactory.buildTribeDeck(NUM_PLAYERS)).thenReturn(tribeDeck);
//    }
//
//    /**
//     * Allows the VirtualView to silently receive the GameCreatedEvent fired in the constructor.
//     * The event is dispatched via the Visitor pattern: Game calls event.accept(virtualView),
//     * which in turn calls the appropriate visit method on VirtualView. Since VirtualView is a
//     * mock, all its methods are no-ops by default — no explicit stub is needed here.
//     * The method is kept for clarity and future-proofing.
//     */
//    private void stubVirtualViewForGameCreatedEvent() {
//        // VirtualView is a Mockito mock: all methods are no-ops by default.
//        // No explicit stub required — the Visitor call event.accept(virtualView)
//        // will silently succeed without throwing.
//    }
//
//    /** Creates an additional VirtualView mock (used in multi-view tests). */
//    private VirtualView createSecondView() {
//        return mock(VirtualView.class);
//    }
//
//    /** Returns the first Totem that is not {@code exclude}. */
//    private static Totem getAnotherTotem(Totem exclude) {
//        return Arrays.stream(Totem.values())
//                .filter(t -> t != exclude)
//                .findFirst()
//                .orElseThrow(() -> new IllegalStateException("No other Totem available"));
//    }
//
//    /**
//     * Uses reflection to replace a private {@code CardRowInterface} field inside Game
//     * without modifying production code.
//     */
//    private static void setPrivateRow(Game target, String fieldName, CardRowInterface value)
//            throws Exception {
//        java.lang.reflect.Field field = Game.class.getDeclaredField(fieldName);
//        field.setAccessible(true);
//        field.set(target, value);
//    }
//
//    // ================================================================== getId
//
//    @Test
//    @DisplayName("getId_Always_ReturnsIdSuppliedAtConstruction")
//    void getId_Always_ReturnsIdSuppliedAtConstruction() {
//        // Arrange – game created in setUp()
//
//        // Act
//        int actual = game.getId();
//
//        // Assert
//        assertEquals(GAME_ID, actual);
//    }
//
//    // ================================================================== getNumPlayers
//
//    @Test
//    @DisplayName("getNumPlayers_Always_ReturnsNumPlayersSuppliedAtConstruction")
//    void getNumPlayers_Always_ReturnsNumPlayersSuppliedAtConstruction() {
//        // Arrange – game created in setUp()
//
//        // Act
//        int actual = game.getNumPlayers();
//
//        // Assert
//        assertEquals(NUM_PLAYERS, actual);
//    }
//
//    // ================================================================== getCurrentPlayersNumber
//
//    @Test
//    @DisplayName("getCurrentPlayersNumber_AfterConstruction_ReturnsOne")
//    void getCurrentPlayersNumber_AfterConstruction_ReturnsOne() {
//        // Arrange – one player added in the constructor
//
//        // Act
//        int actual = game.getCurrentPlayersNumber();
//
//        // Assert
//        assertEquals(ONE_PLAYER, actual);
//    }
//
//    // ================================================================== isLobbyFull
//
//    @Test
//    @DisplayName("isLobbyFull_WhenLobbyIsNotFull_ReturnsFalse")
//    void isLobbyFull_WhenLobbyIsNotFull_ReturnsFalse() {
//        // Arrange – only one player in a two-player game
//
//        // Act
//        boolean actual = game.isLobbyFull();
//
//        // Assert
//        assertFalse(actual);
//    }
//
//    @Test
//    @DisplayName("isLobbyFull_WhenLobbyIsFull_ReturnsTrue")
//    void isLobbyFull_WhenLobbyIsFull_ReturnsTrue() {
//        // Arrange
//        Totem secondTotem = getAnotherTotem(FIRST_TOTEM);
//        game.addPlayerToList(SECOND_NICKNAME, secondTotem, createSecondView());
//
//        // Act
//        boolean actual = game.isLobbyFull();
//
//        // Assert
//        assertTrue(actual);
//    }
//
//    // ================================================================== isNicknameTaken
//
//    @Test
//    @DisplayName("isNicknameTaken_WhenNicknameExists_ReturnsTrue")
//    void isNicknameTaken_WhenNicknameExists_ReturnsTrue() {
//        // Arrange – FIRST_NICKNAME registered during construction
//
//        // Act
//        boolean actual = game.isNicknameTaken(FIRST_NICKNAME);
//
//        // Assert
//        assertTrue(actual);
//    }
//
//    @Test
//    @DisplayName("isNicknameTaken_WhenNicknameDoesNotExist_ReturnsFalse")
//    void isNicknameTaken_WhenNicknameDoesNotExist_ReturnsFalse() {
//        // Arrange – UNKNOWN_NICKNAME was never registered
//
//        // Act
//        boolean actual = game.isNicknameTaken(UNKNOWN_NICKNAME);
//
//        // Assert
//        assertFalse(actual);
//    }
//
//    // ================================================================== isTotemTaken
//
//    @Test
//    @DisplayName("isTotemTaken_WhenTotemIsInUse_ReturnsTrue")
//    void isTotemTaken_WhenTotemIsInUse_ReturnsTrue() {
//        // Arrange – FIRST_TOTEM assigned during construction
//
//        // Act
//        boolean actual = game.isTotemTaken(FIRST_TOTEM);
//
//        // Assert
//        assertTrue(actual);
//    }
//
//    @Test
//    @DisplayName("isTotemTaken_WhenTotemIsNotInUse_ReturnsFalse")
//    void isTotemTaken_WhenTotemIsNotInUse_ReturnsFalse() {
//        // Arrange
//        Totem unusedTotem = getAnotherTotem(FIRST_TOTEM);
//
//        // Act
//        boolean actual = game.isTotemTaken(unusedTotem);
//
//        // Assert
//        assertFalse(actual);
//    }
//
//    // ================================================================== getAvailableTotems
//
//    @Test
//    @DisplayName("getAvailableTotems_WhenOneTotemTaken_DoesNotContainThatTotem")
//    void getAvailableTotems_WhenOneTotemTaken_DoesNotContainThatTotem() {
//        // Arrange – FIRST_TOTEM is already taken
//
//        // Act
//        List<Totem> actual = game.getAvailableTotems();
//
//        // Assert
//        assertFalse(actual.contains(FIRST_TOTEM));
//    }
//
//    @Test
//    @DisplayName("getAvailableTotems_WhenOneTotemTaken_ReturnsTotalMinusOne")
//    void getAvailableTotems_WhenOneTotemTaken_ReturnsTotalMinusOne() {
//        // Arrange
//        int expectedSize = Totem.values().length - ONE_PLAYER;
//
//        // Act
//        List<Totem> actual = game.getAvailableTotems();
//
//        // Assert
//        assertEquals(expectedSize, actual.size());
//    }
//
//    // ================================================================== getCurrentEra / setCurrentEra
//
//    @Test
//    @DisplayName("getCurrentEra_AfterConstruction_ReturnsEraI")
//    void getCurrentEra_AfterConstruction_ReturnsEraI() {
//        // Arrange – game created in setUp()
//
//        // Act
//        Era actual = game.getCurrentEra();
//
//        // Assert
//        assertEquals(Era.I, actual);
//    }
//
//    @Test
//    @DisplayName("setCurrentEra_WhenCalledWithEraII_UpdatesCurrentEra")
//    void setCurrentEra_WhenCalledWithEraII_UpdatesCurrentEra() {
//        // Arrange
//        Era newEra = Era.II;
//
//        // Act
//        game.setCurrentEra(newEra);
//
//        // Assert
//        assertEquals(newEra, game.getCurrentEra());
//    }
//
//    // ================================================================== getCurrentRound / incRound
//
//    @Test
//    @DisplayName("getCurrentRound_AfterConstruction_ReturnsZero")
//    void getCurrentRound_AfterConstruction_ReturnsZero() {
//        // Arrange – game created in setUp()
//
//        // Act
//        int actual = game.getCurrentRound();
//
//        // Assert
//        assertEquals(INITIAL_ROUND, actual);
//    }
//
//    @Test
//    @DisplayName("incRound_WhenCalled_IncrementsRoundByOne")
//    void incRound_WhenCalled_IncrementsRoundByOne() {
//        // Arrange – current round is INITIAL_ROUND
//
//        // Act
//        game.incRound();
//
//        // Assert
//        assertEquals(ROUND_AFTER_INC, game.getCurrentRound());
//    }
//
//    // ================================================================== setCurrentPlayer / getCurrentPlayer
//
//    @Test
//    @DisplayName("setCurrentPlayer_ByIndex_SetsCorrectPlayerFromPlayersOrder")
//    void setCurrentPlayer_ByIndex_SetsCorrectPlayerFromPlayersOrder() {
//        // Arrange
//        PlayerInterface firstPlayer  = mock(PlayerInterface.class);
//        PlayerInterface secondPlayer = mock(PlayerInterface.class);
//        game.setPlayersOrder(new ArrayList<>(List.of(firstPlayer, secondPlayer)));
//
//        // Act
//        game.setCurrentPlayer(SECOND_PLAYER_IDX);
//
//        // Assert
//        assertSame(secondPlayer, game.getCurrentPlayer());
//    }
//
//    @Test
//    @DisplayName("setCurrentPlayer_ByObject_SetsPlayerDirectly")
//    void setCurrentPlayer_ByObject_SetsPlayerDirectly() {
//        // Arrange
//        PlayerInterface player = mock(PlayerInterface.class);
//
//        // Act
//        game.setCurrentPlayer(player);
//
//        // Assert
//        assertSame(player, game.getCurrentPlayer());
//    }
//
//    @Test
//    @DisplayName("getCurrentPlayerByNickname_WhenCurrentPlayerIsSet_ReturnsItsNickname")
//    void getCurrentPlayerByNickname_WhenCurrentPlayerIsSet_ReturnsItsNickname() {
//        // Arrange
//        PlayerInterface player = mock(PlayerInterface.class);
//        when(player.getNickname()).thenReturn(CURRENT_NICKNAME);
//        game.setCurrentPlayer(player);
//
//        // Act
//        String actual = game.getCurrentPlayerByNickname();
//
//        // Assert
//        assertEquals(CURRENT_NICKNAME, actual);
//    }
//
//    // ================================================================== setPlayersOrder / getPlayersOrder
//
//    @Test
//    @DisplayName("getPlayersOrder_AfterSetPlayersOrder_ReturnsSameList")
//    void getPlayersOrder_AfterSetPlayersOrder_ReturnsSameList() {
//        // Arrange
//        ArrayList<PlayerInterface> order = new ArrayList<>(List.of(mock(PlayerInterface.class)));
//
//        // Act
//        game.setPlayersOrder(order);
//
//        // Assert
//        assertSame(order, game.getPlayersOrder());
//    }
//
//    // ================================================================== board accessors
//
//    @Test
//    @DisplayName("getCardRow_WhenUpperRequested_ReturnsNonNullRow")
//    void getCardRow_WhenUpperRequested_ReturnsNonNullRow() {
//        // Arrange – rows initialised in constructor
//
//        // Act
//        CardRowInterface actual = game.getCardRow(true);
//
//        // Assert
//        assertNotNull(actual);
//    }
//
//    @Test
//    @DisplayName("getCardRow_WhenLowerRequested_ReturnsNonNullRow")
//    void getCardRow_WhenLowerRequested_ReturnsNonNullRow() {
//        // Arrange – rows initialised in constructor
//
//        // Act
//        CardRowInterface actual = game.getCardRow(false);
//
//        // Assert
//        assertNotNull(actual);
//    }
//
//    @Test
//    @DisplayName("getTurnOrderTile_Always_ReturnsTileFromFactory")
//    void getTurnOrderTile_Always_ReturnsTileFromFactory() {
//        // Arrange – turnOrderTile injected via factory in setUp()
//
//        // Act
//        TurnOrderTileInterface actual = game.getTurnOrderTile();
//
//        // Assert
//        assertSame(turnOrderTile, actual);
//    }
//
//    @Test
//    @DisplayName("getOfferTrack_Always_ReturnsTrackFromFactory")
//    void getOfferTrack_Always_ReturnsTrackFromFactory() {
//        // Arrange – offerTrack injected via factory in setUp()
//
//        // Act
//        OfferTrackInterface actual = game.getOfferTrack();
//
//        // Assert
//        assertSame(offerTrack, actual);
//    }
//
//    @Test
//    @DisplayName("getTribeDeck_Always_ReturnsDeckFromFactory")
//    void getTribeDeck_Always_ReturnsDeckFromFactory() {
//        // Arrange – tribeDeck injected via factory in setUp()
//
//        // Act
//        TribeDeckInterface actual = game.getTribeDeck();
//
//        // Assert
//        assertSame(tribeDeck, actual);
//    }
//
//    @Test
//    @DisplayName("getBuildingDeck_Always_ReturnsDeckFromFactory")
//    void getBuildingDeck_Always_ReturnsDeckFromFactory() {
//        // Arrange – buildingDeck injected via factory in setUp()
//
//        // Act
//        BuildingDeckInterface actual = game.getBuildingDeck();
//
//        // Assert
//        assertSame(buildingDeck, actual);
//    }
//
//    // ================================================================== getPlayers
//
//    @Test
//    @DisplayName("getPlayers_AfterConstruction_ContainsFirstPlayer")
//    void getPlayers_AfterConstruction_ContainsFirstPlayer() {
//        // Arrange – first player added in constructor
//
//        // Act
//        List<PlayerInterface> actual = game.getPlayers();
//
//        // Assert
//        assertEquals(FIRST_NICKNAME, actual.get(FIRST_PLAYER_INDEX).getNickname());
//    }
//
//    // ================================================================== addPlayer (delegation to state)
//
//    @Test
//    @DisplayName("addPlayer_Always_DelegatesToCurrentState")
//    void addPlayer_Always_DelegatesToCurrentState() throws Exception {
//        // Arrange
//        game.currentState = mockState;
//        Totem secondTotem = getAnotherTotem(FIRST_TOTEM);
//        VirtualView secondView = createSecondView();
//
//        // Act
//        game.addPlayer(SECOND_NICKNAME, secondTotem, secondView);
//
//        // Assert
//        verify(mockState).addPlayer(SECOND_NICKNAME, secondTotem, secondView);
//    }
//
//    // ================================================================== managePlaceTotem
//
//    @Test
//    @DisplayName("managePlaceTotem_WhenPlayerExists_DelegatesToState")
//    void managePlaceTotem_WhenPlayerExists_DelegatesToState() throws Exception {
//        // Arrange
//        game.currentState = mockState;
//        OfferTileInterface tile = mock(OfferTileInterface.class);
//        when(offerTrack.getTileById(OFFER_TILE_ID)).thenReturn(tile);
//
//        // Act
//        game.managePlaceTotem(FIRST_NICKNAME, OFFER_TILE_ID);
//
//        // Assert
//        verify(mockState).managePlaceTotem(any(PlayerInterface.class), eq(tile));
//    }
//
//    @Test
//    @DisplayName("managePlaceTotem_WhenPlayerNotFound_ThrowsPlayerNotFoundException")
//    void managePlaceTotem_WhenPlayerNotFound_ThrowsPlayerNotFoundException() {
//        // Arrange – UNKNOWN_NICKNAME was never registered
//
//        // Act & Assert
//        assertThrows(PlayerNotFoundException.class,
//                () -> game.managePlaceTotem(UNKNOWN_NICKNAME, OFFER_TILE_ID));
//    }
//
//    // ================================================================== managePickCard
//
//    @Test
//    @DisplayName("managePickCard_WhenCardIsInUpperRow_DelegatesToState")
//    void managePickCard_WhenCardIsInUpperRow_DelegatesToState() throws Exception {
//        // Arrange
//        CardRowInterface upperMock = mock(CardRowInterface.class);
//        CardRowInterface lowerMock = mock(CardRowInterface.class);
//        setPrivateRow(game, "upperRow", upperMock);
//        setPrivateRow(game, "lowerRow", lowerMock);
//
//        when(upperMock.containsCard(CARD_IN_UPPER_ROW)).thenReturn(true);
//        doReturn(mock(it.polimi.ingsw.is26am41.Model.Cards.Pickable.class))
//                .when(upperMock).getCardById(CARD_IN_UPPER_ROW);
//        game.currentState = mockState;
//
//        // Act
//        game.managePickCard(FIRST_NICKNAME, CARD_IN_UPPER_ROW);
//
//        // Assert
//        verify(mockState).managePickCard(any(), any(), eq(upperMock));
//    }
//
//    @Test
//    @DisplayName("managePickCard_WhenCardIsInLowerRow_DelegatesToState")
//    void managePickCard_WhenCardIsInLowerRow_DelegatesToState() throws Exception {
//        // Arrange
//        CardRowInterface upperMock = mock(CardRowInterface.class);
//        CardRowInterface lowerMock = mock(CardRowInterface.class);
//        setPrivateRow(game, "upperRow", upperMock);
//        setPrivateRow(game, "lowerRow", lowerMock);
//
//        when(upperMock.containsCard(CARD_IN_LOWER_ROW)).thenReturn(false);
//        when(lowerMock.containsCard(CARD_IN_LOWER_ROW)).thenReturn(true);
//        doReturn(mock(it.polimi.ingsw.is26am41.Model.Cards.Pickable.class))
//                .when(lowerMock).getCardById(CARD_IN_LOWER_ROW);
//        game.currentState = mockState;
//
//        // Act
//        game.managePickCard(FIRST_NICKNAME, CARD_IN_LOWER_ROW);
//
//        // Assert
//        verify(mockState).managePickCard(any(), any(), eq(lowerMock));
//    }
//
//    @Test
//    @DisplayName("managePickCard_WhenCardIsEventInUpperRow_ThrowsPickCardException")
//    void managePickCard_WhenCardIsEventInUpperRow_ThrowsPickCardException() throws Exception {
//        // Arrange
//        CardRowInterface upperMock = mock(CardRowInterface.class);
//        CardRowInterface lowerMock = mock(CardRowInterface.class);
//        setPrivateRow(game, "upperRow", upperMock);
//        setPrivateRow(game, "lowerRow", lowerMock);
//
//        when(upperMock.containsCard(RESTRICTED_CARD_ID)).thenReturn(false);
//        when(lowerMock.containsCard(RESTRICTED_CARD_ID)).thenReturn(false);
//        when(upperMock.getEventCardIds()).thenReturn(List.of(RESTRICTED_CARD_ID));
//
//        // Act & Assert
//        assertThrows(PickCardException.class,
//                () -> game.managePickCard(FIRST_NICKNAME, RESTRICTED_CARD_ID));
//    }
//
//    @Test
//    @DisplayName("managePickCard_WhenCardIsSustenanceInUpperRow_ThrowsPickCardException")
//    void managePickCard_WhenCardIsSustenanceInUpperRow_ThrowsPickCardException() throws Exception {
//        // Arrange
//        CardRowInterface upperMock = mock(CardRowInterface.class);
//        CardRowInterface lowerMock = mock(CardRowInterface.class);
//        setPrivateRow(game, "upperRow", upperMock);
//        setPrivateRow(game, "lowerRow", lowerMock);
//
//        when(upperMock.containsCard(RESTRICTED_CARD_ID)).thenReturn(false);
//        when(lowerMock.containsCard(RESTRICTED_CARD_ID)).thenReturn(false);
//        when(upperMock.getEventCardIds()).thenReturn(List.of());
//        when(upperMock.getSustenanceCardIds()).thenReturn(List.of(RESTRICTED_CARD_ID));
//
//        // Act & Assert
//        assertThrows(PickCardException.class,
//                () -> game.managePickCard(FIRST_NICKNAME, RESTRICTED_CARD_ID));
//    }
//
//    @Test
//    @DisplayName("managePickCard_WhenCardIsEventInLowerRow_ThrowsPickCardException")
//    void managePickCard_WhenCardIsEventInLowerRow_ThrowsPickCardException() throws Exception {
//        // Arrange
//        CardRowInterface upperMock = mock(CardRowInterface.class);
//        CardRowInterface lowerMock = mock(CardRowInterface.class);
//        setPrivateRow(game, "upperRow", upperMock);
//        setPrivateRow(game, "lowerRow", lowerMock);
//
//        when(upperMock.containsCard(RESTRICTED_CARD_ID)).thenReturn(false);
//        when(lowerMock.containsCard(RESTRICTED_CARD_ID)).thenReturn(false);
//        when(upperMock.getEventCardIds()).thenReturn(List.of());
//        when(upperMock.getSustenanceCardIds()).thenReturn(List.of());
//        when(lowerMock.getEventCardIds()).thenReturn(List.of(RESTRICTED_CARD_ID));
//
//        // Act & Assert
//        assertThrows(PickCardException.class,
//                () -> game.managePickCard(FIRST_NICKNAME, RESTRICTED_CARD_ID));
//    }
//
//    @Test
//    @DisplayName("managePickCard_WhenCardIsSustenanceInLowerRow_ThrowsPickCardException")
//    void managePickCard_WhenCardIsSustenanceInLowerRow_ThrowsPickCardException() throws Exception {
//        // Arrange
//        CardRowInterface upperMock = mock(CardRowInterface.class);
//        CardRowInterface lowerMock = mock(CardRowInterface.class);
//        setPrivateRow(game, "upperRow", upperMock);
//        setPrivateRow(game, "lowerRow", lowerMock);
//
//        when(upperMock.containsCard(RESTRICTED_CARD_ID)).thenReturn(false);
//        when(lowerMock.containsCard(RESTRICTED_CARD_ID)).thenReturn(false);
//        when(upperMock.getEventCardIds()).thenReturn(List.of());
//        when(upperMock.getSustenanceCardIds()).thenReturn(List.of());
//        when(lowerMock.getEventCardIds()).thenReturn(List.of());
//        when(lowerMock.getSustenanceCardIds()).thenReturn(List.of(RESTRICTED_CARD_ID));
//
//        // Act & Assert
//        assertThrows(PickCardException.class,
//                () -> game.managePickCard(FIRST_NICKNAME, RESTRICTED_CARD_ID));
//    }
//
//    @Test
//    @DisplayName("managePickCard_WhenCardNotFoundAnywhere_ThrowsPickCardException")
//    void managePickCard_WhenCardNotFoundAnywhere_ThrowsPickCardException() throws Exception {
//        // Arrange
//        CardRowInterface upperMock = mock(CardRowInterface.class);
//        CardRowInterface lowerMock = mock(CardRowInterface.class);
//        setPrivateRow(game, "upperRow", upperMock);
//        setPrivateRow(game, "lowerRow", lowerMock);
//
//        when(upperMock.containsCard(UNKNOWN_CARD_ID)).thenReturn(false);
//        when(lowerMock.containsCard(UNKNOWN_CARD_ID)).thenReturn(false);
//        when(upperMock.getEventCardIds()).thenReturn(List.of());
//        when(upperMock.getSustenanceCardIds()).thenReturn(List.of());
//        when(lowerMock.getEventCardIds()).thenReturn(List.of());
//        when(lowerMock.getSustenanceCardIds()).thenReturn(List.of());
//
//        // Act & Assert
//        assertThrows(PickCardException.class,
//                () -> game.managePickCard(FIRST_NICKNAME, UNKNOWN_CARD_ID));
//    }
//
//    // ================================================================== manageSkipExtraPick
//
//    @Test
//    @DisplayName("manageSkipExtraPick_Always_DelegatesToCurrentState")
//    void manageSkipExtraPick_Always_DelegatesToCurrentState() throws Exception {
//        // Arrange
//        game.currentState = mockState;
//
//        // Act
//        game.manageSkipExtraPick();
//
//        // Assert
//        verify(mockState).manageSkipExtraPick();
//    }
//
//    // ================================================================== changeState
//
//    @Test
//    @DisplayName("changeState_WhenCalled_ExitsOldState")
//    void changeState_WhenCalled_ExitsOldState() throws Exception {
//        // Arrange
//        GameState oldState = mock(GameState.class);
//        GameState newState = mock(GameState.class);
//        game.currentState = oldState;
//
//        // Act
//        game.changeState(newState);
//
//        // Assert
//        verify(oldState).exit();
//    }
//
//    @Test
//    @DisplayName("changeState_WhenCalled_EntersNewState")
//    void changeState_WhenCalled_EntersNewState() throws Exception {
//        // Arrange
//        GameState oldState = mock(GameState.class);
//        GameState newState = mock(GameState.class);
//        game.currentState = oldState;
//
//        // Act
//        game.changeState(newState);
//
//        // Assert
//        verify(newState).entry();
//    }
//
//    @Test
//    @DisplayName("changeState_WhenCalled_SetsNewStateAsCurrent")
//    void changeState_WhenCalled_SetsNewStateAsCurrent() throws Exception {
//        // Arrange
//        GameState oldState = mock(GameState.class);
//        GameState newState = mock(GameState.class);
//        game.currentState = oldState;
//
//        // Act
//        game.changeState(newState);
//
//        // Assert
//        assertSame(newState, game.currentState);
//    }
//
//    // ================================================================== notifyObservers
//
//    @Test
//    @DisplayName("notifyObservers_WhenTwoViewsRegistered_CallsAcceptOnFirstView")
//    void notifyObservers_WhenTwoViewsRegistered_CallsAcceptOnFirstView() throws Exception {
//        // Arrange
//        VirtualView secondView = createSecondView();
//        game.addPlayerToList(SECOND_NICKNAME, getAnotherTotem(FIRST_TOTEM), secondView);
//        GameEventInterface event = mock(GameEventInterface.class);
//
//        // Act
//        game.notifyObservers(event);
//
//        // Assert
//        verify(event).accept(virtualView);
//    }
//
//    @Test
//    @DisplayName("notifyObservers_WhenTwoViewsRegistered_CallsAcceptOnSecondView")
//    void notifyObservers_WhenTwoViewsRegistered_CallsAcceptOnSecondView() throws Exception {
//        // Arrange
//        VirtualView secondView = createSecondView();
//        game.addPlayerToList(SECOND_NICKNAME, getAnotherTotem(FIRST_TOTEM), secondView);
//        GameEventInterface event = mock(GameEventInterface.class);
//
//        // Act
//        game.notifyObservers(event);
//
//        // Assert
//        verify(event).accept(secondView);
//    }
//
//    @Test
//    @DisplayName("notifyObservers_WhenViewThrowsRemoteException_DoesNotPropagateException")
//    void notifyObservers_WhenViewThrowsRemoteException_DoesNotPropagateException()
//            throws Exception {
//        // Arrange
//        GameEventInterface event = mock(GameEventInterface.class);
//        doThrow(new RemoteException("network error")).when(event).accept(virtualView);
//
//        // Act & Assert
//        assertDoesNotThrow(() -> game.notifyObservers(event));
//    }
//
//    // ================================================================== end
//
//    @Test
//    @DisplayName("end_WhenCalled_NotifiesControllerObserver")
//    void end_WhenCalled_NotifiesControllerObserver() throws Exception {
//        // Arrange – controllerObserver registered in constructor
//
//        // Act
//        game.end(FIRST_NICKNAME);
//
//        // Assert
//        verify(controllerObserver).onEndOfGame(GAME_ID);
//    }
//
//    @Test
//    @DisplayName("end_WhenCalled_NotifiesServerObserver")
//    void end_WhenCalled_NotifiesServerObserver() throws Exception {
//        // Arrange – serverObserver registered in constructor
//
//        // Act
//        game.end(FIRST_NICKNAME);
//
//        // Assert
//        verify(serverObserver).onEndOfGame(GAME_ID);
//    }
//
//    // ================================================================== removeView
//
//    @Test
//    @DisplayName("removeView_WhenViewRemoved_DoesNotReceiveFutureEvents")
//    void removeView_WhenViewRemoved_DoesNotReceiveFutureEvents() throws Exception {
//        // Arrange
//        game.removeView(virtualView);
//        GameEventInterface event = mock(GameEventInterface.class);
//
//        // Act
//        game.notifyObservers(event);
//
//        // Assert
//        verify(event, never()).accept(virtualView);
//    }
//
//    // ================================================================== getPlayerByNickname
//
//    @Test
//    @DisplayName("getPlayerByNickname_WhenPlayerExists_ReturnsCorrectPlayer")
//    void getPlayerByNickname_WhenPlayerExists_ReturnsCorrectPlayer() throws Exception {
//        // Arrange – FIRST_NICKNAME registered in constructor
//
//        // Act
//        PlayerInterface actual = game.getPlayerByNickname(FIRST_NICKNAME);
//
//        // Assert
//        assertEquals(FIRST_NICKNAME, actual.getNickname());
//    }
//
//    @Test
//    @DisplayName("getPlayerByNickname_WhenPlayerNotFound_ThrowsPlayerNotFoundException")
//    void getPlayerByNickname_WhenPlayerNotFound_ThrowsPlayerNotFoundException() {
//        // Arrange – UNKNOWN_NICKNAME was never registered
//
//        // Act & Assert
//        assertThrows(PlayerNotFoundException.class,
//                () -> game.getPlayerByNickname(UNKNOWN_NICKNAME));
//    }
//
//    // ================================================================== getPlayerWithExtraPick
//
//    @Test
//    @DisplayName("getPlayerWithExtraPick_WhenNoPlayerHasExtraPick_ReturnsEmpty")
//    void getPlayerWithExtraPick_WhenNoPlayerHasExtraPick_ReturnsEmpty() {
//        // Arrange – no player has EXTRA_PICK
//
//        // Act
//        Optional<PlayerInterface> actual = game.getPlayerWithExtraPick();
//
//        // Assert
//        assertFalse(actual.isPresent());
//    }
//
//    @Test
//    @DisplayName("getPlayerWithExtraPick_WhenOnePlayerHasExtraPick_ReturnsThatPlayer")
//    void getPlayerWithExtraPick_WhenOnePlayerHasExtraPick_ReturnsThatPlayer() {
//        // Arrange
//        PlayerInterface extraPickPlayer = mock(PlayerInterface.class);
//        MyTribe tribe = mock(MyTribe.class);
//        when(extraPickPlayer.getTribe()).thenReturn(tribe);
//        when(tribe.hasAddedValue(MyTribe.AddedValue.EXTRA_PICK)).thenReturn(true);
//        game.getPlayers().add(extraPickPlayer);
//
//        // Act
//        Optional<PlayerInterface> actual = game.getPlayerWithExtraPick();
//
//        // Assert
//        assertSame(extraPickPlayer, actual.orElseThrow());
//    }
//
//    // ================================================================== buildSnapshot
//
//    @Test
//    @DisplayName("buildSnapshot_WhenPlayersOrderSet_ReturnsNonNullEvent")
//    void buildSnapshot_WhenPlayersOrderSet_ReturnsNonNullEvent() {
//        // Arrange
//        PlayerInterface player = mock(PlayerInterface.class);
//        when(player.getNickname()).thenReturn(FIRST_NICKNAME);
//        when(player.getTotem()).thenReturn(FIRST_TOTEM);
//        when(player.getFood()).thenReturn(PLAYER_FOOD_AMOUNT);
//        game.setPlayersOrder(new ArrayList<>(List.of(player)));
//
//        OfferTileInterface tile = mock(OfferTileInterface.class);
//        when(tile.getId()).thenReturn(OFFER_TILE_ID);
//        when(offerTrack.getTilesInOrder()).thenReturn(List.of(tile));
//
//        // Act
//        GameStartedEvent actual = game.buildSnapshot();
//
//        // Assert
//        assertNotNull(actual);
//    }
//
//    // ================================================================== buildRowsUpdatedEvent
//
//    @Test
//    @DisplayName("buildRowsUpdatedEvent_Always_ReturnsNonNullEvent")
//    void buildRowsUpdatedEvent_Always_ReturnsNonNullEvent() {
//        // Arrange – real CardRow instances initialised in constructor
//
//        // Act
//        RowsUpdatedEvent actual = game.buildRowsUpdatedEvent();
//
//        // Assert
//        assertNotNull(actual);
//    }
//}