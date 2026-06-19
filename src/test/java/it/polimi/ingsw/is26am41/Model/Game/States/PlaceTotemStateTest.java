package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Model.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Model.Board.TurnOrderTileInterface;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PlaceTotemException;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link PlaceTotemState}.
 *
 * <p>Key insight from {@link GameState#advanceOrTransition}:
 * transition happens when {@code ++currentPlayerIndex >= context.getNumPlayers()}.
 * So:
 * <ul>
 *   <li>numPlayers = 1 → after first placement index(1) >= 1 → transition</li>
 *   <li>numPlayers = 2 → after first placement index(1) < 2  → advance + notify</li>
 * </ul>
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
 *   <li>Focus on methods with complex logic (entry, managePlaceTotem)</li>
 *   <li>No I/O or network calls → tests are fast</li>
 *   <li>No magic strings or numbers: all literal values are named constants</li>
 * </ol>
 */
@ExtendWith(MockitoExtension.class)
class PlaceTotemStateTest {

    // ================================================================== mocks

    @Mock private Game                   context;
    @Mock private TurnOrderTileInterface turnOrderTile;
    @Mock private PlayerInterface        currentPlayer;
    @Mock private OfferTileInterface     tile;
    @Mock private TurnOrderSlotInterface slot;

    // ================================================================== SUT

    private PlaceTotemState placeTotemState;

    // ================================================================== named constants (BP #10)

    private static final String FIRST_PLAYER_NICKNAME  = "Alice";
    private static final String SECOND_PLAYER_NICKNAME = "Bob";
    private static final String PLACE_TOTEM_ACTION     = "place totem";
    private static final int    FIRST_ROUND            = 1;
    private static final int    LATER_ROUND            = 2;
    private static final int    FIRST_PLAYER_INDEX     = 0;
    private static final int    SLOT_POSITION          = 2;
    private static final char   TILE_ID                = 'B';
    // numPlayers = 1 → currentPlayerIndex(1) >= 1 → transition to next state
    private static final int    NUM_PLAYERS_ONE        = 1;
    // numPlayers = 2 → currentPlayerIndex(1) < 2  → advance to next player
    private static final int    NUM_PLAYERS_TWO        = 2;

    // ================================================================== setup helpers (BP #5)

    @BeforeEach
    void setUp() {
        placeTotemState = new PlaceTotemState(context);
    }

    /**
     * Stubs the minimum context calls needed by entry() → initOrder().
     * One-player order so setCurrentPlayer(0) resolves without extra stubs.
     */
    private void stubContextForEntry(int currentRound) {
        when(context.getCurrentRound()).thenReturn(currentRound);
        when(context.getTurnOrderTile()).thenReturn(turnOrderTile);
        when(turnOrderTile.getOrder()).thenReturn(new ArrayList<>(List.of(currentPlayer)));
        when(context.getCurrentPlayer()).thenReturn(currentPlayer);
        when(currentPlayer.getNickname()).thenReturn(FIRST_PLAYER_NICKNAME);
    }

    /**
     * Stubs the common calls needed by managePlaceTotem() on the happy path,
     * shared across both the "last player" and "more players remain" scenarios.
     * The caller must add the numPlayers stub to control advanceOrTransition.
     */
    private void stubContextForPlaceTotemBase() throws GameException {
        when(tile.isBusy()).thenReturn(false);
        when(context.getTurnOrderTile()).thenReturn(turnOrderTile);
        when(turnOrderTile.getSlotByPlayer(currentPlayer)).thenReturn(slot);
        when(slot.getPosition()).thenReturn(SLOT_POSITION);
        when(currentPlayer.getNickname()).thenReturn(FIRST_PLAYER_NICKNAME);
        when(tile.getId()).thenReturn(TILE_ID);
    }

    /**
     * Full happy-path stub: tile free + single player game
     * → advanceOrTransition triggers changeState().
     */
    private void stubContextForLastPlayerPlacement() throws GameException {
        stubContextForPlaceTotemBase();
        // index(1) >= numPlayers(1) → changeState
        when(context.getNumPlayers()).thenReturn(NUM_PLAYERS_ONE);
    }

    /**
     * Full happy-path stub: tile free + two-player game, currentPlayerIndex starts at 0
     * → advanceOrTransition advances to index 1, sets next player, notifies.
     */
    private void stubContextForNonLastPlayerPlacement() throws GameException {
        stubContextForPlaceTotemBase();
        // index(1) < numPlayers(2) → advance
        when(context.getNumPlayers()).thenReturn(NUM_PLAYERS_TWO);
        PlayerInterface secondPlayer = mock(PlayerInterface.class);
        when(context.getCurrentPlayer()).thenReturn(secondPlayer);
        when(secondPlayer.getNickname()).thenReturn(SECOND_PLAYER_NICKNAME);
    }

    // ================================================================== entry – initOrder

    @Test
    @DisplayName("entry_WhenCalled_RetrievesOrderFromTurnOrderTile")
    void entry_WhenCalled_RetrievesOrderFromTurnOrderTile() {
        // Arrange
        stubContextForEntry(FIRST_ROUND);

        // Act
        placeTotemState.entry();

        // Assert
        verify(turnOrderTile).getOrder();
    }

    @Test
    @DisplayName("entry_WhenCalled_SetsPlayersOrderOnContext")
    void entry_WhenCalled_SetsPlayersOrderOnContext() {
        // Arrange
        stubContextForEntry(FIRST_ROUND);

        // Act
        placeTotemState.entry();

        // Assert
        verify(context).setPlayersOrder(any());
    }

    @Test
    @DisplayName("entry_WhenCalled_SetsCurrentPlayerToFirstIndex")
    void entry_WhenCalled_SetsCurrentPlayerToFirstIndex() {
        // Arrange
        stubContextForEntry(FIRST_ROUND);

        // Act
        placeTotemState.entry();

        // Assert
        verify(context).setCurrentPlayer(FIRST_PLAYER_INDEX);
    }

    // ================================================================== entry – TurnChangedEvent

    @Test
    @DisplayName("entry_WhenFirstRound_NotifiesObservers")
    void entry_WhenFirstRound_NotifiesObservers() {
        // Arrange
        stubContextForEntry(FIRST_ROUND);

        // Act
        placeTotemState.entry();

        // Assert – TurnChangedEvent(nickname, "place totem", isFirst=true) is dispatched
        verify(context).notifyObservers(any(GameEventInterface.class));
    }

    @Test
    @DisplayName("entry_WhenLaterRound_NotifiesObservers")
    void entry_WhenLaterRound_NotifiesObservers() {
        // Arrange
        stubContextForEntry(LATER_ROUND);

        // Act
        placeTotemState.entry();

        // Assert – TurnChangedEvent(nickname, "place totem", isFirst=false) is dispatched
        verify(context).notifyObservers(any(GameEventInterface.class));
    }

    @Test
    @DisplayName("entry_WhenCalled_NotifiesWithCurrentPlayerNickname")
    void entry_WhenCalled_NotifiesWithCurrentPlayerNickname() {
        // Arrange
        stubContextForEntry(FIRST_ROUND);

        // Act
        placeTotemState.entry();

        // Assert – nickname is read from currentPlayer to build TurnChangedEvent
        verify(currentPlayer).getNickname();
    }

    // ================================================================== managePlaceTotem – guard

    @Test
    @DisplayName("managePlaceTotem_WhenTileIsBusy_ThrowsPlaceTotemException")
    void managePlaceTotem_WhenTileIsBusy_ThrowsPlaceTotemException() {
        // Arrange
        when(tile.isBusy()).thenReturn(true);

        // Act & Assert
        assertThrows(PlaceTotemException.class,
                () -> placeTotemState.managePlaceTotem(currentPlayer, tile));
    }

    @Test
    @DisplayName("managePlaceTotem_WhenTileIsBusy_DoesNotInteractWithTurnOrderTile")
    void managePlaceTotem_WhenTileIsBusy_DoesNotInteractWithTurnOrderTile() {
        // Arrange
        when(tile.isBusy()).thenReturn(true);

        // Act
        try { placeTotemState.managePlaceTotem(currentPlayer, tile); } catch (GameException ignored) {}

        // Assert – execution must stop before any slot/tile interaction
        verify(context, never()).getTurnOrderTile();
    }

    // ================================================================== managePlaceTotem – executePlacement

    @Test
    @DisplayName("managePlaceTotem_WhenTileFree_ClearsCurrentSlot")
    void managePlaceTotem_WhenTileFree_ClearsCurrentSlot() throws GameException {
        // Arrange
        stubContextForLastPlayerPlacement();

        // Act
        placeTotemState.managePlaceTotem(currentPlayer, tile);

        // Assert
        verify(slot).clearOrderSlot();
    }

    @Test
    @DisplayName("managePlaceTotem_WhenTileFree_SetsPlayerOnSelectedTile")
    void managePlaceTotem_WhenTileFree_SetsPlayerOnSelectedTile() throws GameException {
        // Arrange
        stubContextForLastPlayerPlacement();

        // Act
        placeTotemState.managePlaceTotem(currentPlayer, tile);

        // Assert
        verify(tile).setPlayer(currentPlayer);
    }

    // ================================================================== managePlaceTotem – notification

    @Test
    @DisplayName("managePlaceTotem_WhenTileFree_ReadsSlotPositionForDTO")
    void managePlaceTotem_WhenTileFree_ReadsSlotPositionForDTO() throws GameException {
        // Arrange
        stubContextForLastPlayerPlacement();

        // Act
        placeTotemState.managePlaceTotem(currentPlayer, tile);

        // Assert – slotPosition is read to build SlotClearedDTO
        verify(slot).getPosition();
    }

    @Test
    @DisplayName("managePlaceTotem_WhenTileFree_ReadsTileIdForDTO")
    void managePlaceTotem_WhenTileFree_ReadsTileIdForDTO() throws GameException {
        // Arrange
        stubContextForLastPlayerPlacement();

        // Act
        placeTotemState.managePlaceTotem(currentPlayer, tile);

        // Assert – tileId is read to build TileBusyDTO
        verify(tile).getId();
    }

    @Test
    @DisplayName("managePlaceTotem_WhenTileFree_NotifiesObserversWithTotemPlacedEvent")
    void managePlaceTotem_WhenTileFree_NotifiesObserversWithTotemPlacedEvent()
            throws GameException {
        // Arrange
        stubContextForLastPlayerPlacement();

        // Act
        placeTotemState.managePlaceTotem(currentPlayer, tile);

        // Assert
        verify(context, atLeastOnce()).notifyObservers(any(GameEventInterface.class));
    }

    // ================================================================== managePlaceTotem – advanceOrTransition

    @Test
    @DisplayName("managePlaceTotem_WhenLastPlayerPlaces_TransitionsToPickCardState")
    void managePlaceTotem_WhenLastPlayerPlaces_TransitionsToPickCardState() throws GameException {
        // Arrange – numPlayers=1, so after index++ (→1) >= 1 → changeState
        stubContextForLastPlayerPlacement();

        // Act
        placeTotemState.managePlaceTotem(currentPlayer, tile);

        // Assert
        verify(context).changeState(any(PickCardState.class));
    }

    @Test
    @DisplayName("managePlaceTotem_WhenMorePlayersRemain_DoesNotTransitionState")
    void managePlaceTotem_WhenMorePlayersRemain_DoesNotTransitionState() throws GameException {
        // Arrange – numPlayers=2, after index++ (→1) < 2 → advance, no transition
        stubContextForNonLastPlayerPlacement();

        // Act
        placeTotemState.managePlaceTotem(currentPlayer, tile);

        // Assert
        verify(context, never()).changeState(any());
    }

    @Test
    @DisplayName("managePlaceTotem_WhenMorePlayersRemain_AdvancesCurrentPlayerIndex")
    void managePlaceTotem_WhenMorePlayersRemain_AdvancesCurrentPlayerIndex() throws GameException {
        // Arrange – numPlayers=2 → setCurrentPlayer(1) is called
        stubContextForNonLastPlayerPlacement();

        // Act
        placeTotemState.managePlaceTotem(currentPlayer, tile);

        // Assert – setCurrentPlayer(1) called by advanceOrTransition
        verify(context).setCurrentPlayer(1);
    }

    @Test
    @DisplayName("managePlaceTotem_WhenMorePlayersRemain_NotifiesTurnChangedForNextPlayer")
    void managePlaceTotem_WhenMorePlayersRemain_NotifiesTurnChangedForNextPlayer()
            throws GameException {
        // Arrange – numPlayers=2 → TurnChangedEvent for index 1 is sent
        stubContextForNonLastPlayerPlacement();

        // Act
        placeTotemState.managePlaceTotem(currentPlayer, tile);

        // Assert – at least two notifyObservers: TotemPlacedEvent + TurnChangedEvent
        verify(context, atLeast(NUM_PLAYERS_TWO)).notifyObservers(any(GameEventInterface.class));
    }

    // ================================================================== exit (inherited no-op)

    @Test
    @DisplayName("exit_WhenCalled_DoesNotThrowException")
    void exit_WhenCalled_DoesNotThrowException() {
        // Arrange – no setup needed

        // Act & Assert
        assertDoesNotThrow(() -> placeTotemState.exit());
    }
}