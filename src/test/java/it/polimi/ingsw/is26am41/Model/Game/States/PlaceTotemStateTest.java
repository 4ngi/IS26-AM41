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
 * Unit tests for the {@link PlaceTotemState} class.
 *
 * <p>Covers the full behavior of the place-totem phase: turn-order initialization
 * on {@code entry()}, observer notification, the busy-tile guard in
 * {@code managePlaceTotem()}, the placement sequence (slot clearing, tile assignment,
 * event notification), and the {@code advanceOrTransition} branching logic.</p>
 *
 * <p>Key insight from {@link GameState#advanceOrTransition}:
 * a state transition happens when {@code ++currentPlayerIndex >= context.getNumPlayers()}.
 * <ul>
 *   <li>{@code numPlayers = 1} — after the first placement, index(1) &ge; 1 → transition</li>
 *   <li>{@code numPlayers = 2} — after the first placement, index(1) &lt; 2 → advance</li>
 * </ul>
 *
 * <p>Follows the AAA (Arrange, Act, Assert) pattern and uses Mockito strict-stub
 * mode to detect unnecessary stubs early. All literal values are extracted as
 * named constants to avoid magic strings and numbers.</p>
 */
@ExtendWith(MockitoExtension.class)
class PlaceTotemStateTest {

    // ================================================================== mocks

    /** Mock for the {@link Game} context that {@link PlaceTotemState} operates on. */
    @Mock private Game                   context;

    /** Mock for the turn-order tile used during order initialization and slot lookups. */
    @Mock private TurnOrderTileInterface turnOrderTile;

    /** Mock for the current player whose totem is being placed. */
    @Mock private PlayerInterface        currentPlayer;

    /** Mock for the offer tile targeted by the placement. */
    @Mock private OfferTileInterface     tile;

    /** Mock for the turn-order slot currently occupied by the current player. */
    @Mock private TurnOrderSlotInterface slot;

    // ================================================================== SUT

    /** The {@link PlaceTotemState} instance under test, recreated before each test. */
    private PlaceTotemState placeTotemState;

    // ================================================================== constants

    /** Nickname of the first test player (Alice). */
    private static final String FIRST_PLAYER_NICKNAME  = "Alice";

    /** Nickname of the second test player (Bob), used in two-player advance tests. */
    private static final String SECOND_PLAYER_NICKNAME = "Bob";

    /** Action label embedded in the {@code TurnChangedEvent} for the place-totem phase. */
    private static final String PLACE_TOTEM_ACTION     = "place totem";

    /** Round number representing the very first round of the game. */
    private static final int    FIRST_ROUND            = 1;

    /** Round number representing any round after the first. */
    private static final int    LATER_ROUND            = 2;

    /** Index of the first player in the players-order list. */
    private static final int    FIRST_PLAYER_INDEX     = 0;

    /** Slot position returned by the mock slot, used to build the {@code SlotClearedDTO}. */
    private static final int    SLOT_POSITION          = 2;

    /** Offer tile identifier returned by the mock tile, used to build the {@code TileBusyDTO}. */
    private static final char   TILE_ID                = 'B';

    /**
     * Single-player lobby size: after the first placement, index(1) &ge; 1
     * causes {@code advanceOrTransition} to trigger a state change.
     */
    private static final int    NUM_PLAYERS_ONE        = 1;

    /**
     * Two-player lobby size: after the first placement, index(1) &lt; 2
     * causes {@code advanceOrTransition} to advance to the next player instead.
     */
    private static final int    NUM_PLAYERS_TWO        = 2;

    // ================================================================== setup

    /**
     * Creates a fresh {@link PlaceTotemState} before each test,
     * ensuring full isolation between test cases.
     */
    @BeforeEach
    void setUp() {
        placeTotemState = new PlaceTotemState(context);
    }

    // ================================================================== helpers

    /**
     * Stubs the minimum context calls required by {@code entry()} → {@code initOrder()}.
     * Uses a single-player order so {@code setCurrentPlayer(0)} resolves without
     * additional stubs.
     *
     * @param currentRound the round number to return from {@code context.getCurrentRound()}
     */
    private void stubContextForEntry(int currentRound) {
        when(context.getCurrentRound()).thenReturn(currentRound);
        when(context.getTurnOrderTile()).thenReturn(turnOrderTile);
        when(turnOrderTile.getOrder()).thenReturn(new ArrayList<>(List.of(currentPlayer)));
        when(context.getCurrentPlayer()).thenReturn(currentPlayer);
        when(currentPlayer.getNickname()).thenReturn(FIRST_PLAYER_NICKNAME);
    }

    /**
     * Stubs the calls common to all {@code managePlaceTotem()} happy-path tests:
     * tile is free, slot and tile data are readable, and the current player's nickname
     * is available for the notification event.
     *
     * <p>Callers must additionally stub {@code context.getNumPlayers()} to control
     * whether {@code advanceOrTransition} advances or transitions.</p>
     *
     * @throws GameException never thrown by stubs; declared for method-reference compatibility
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
     * Full happy-path stub for the scenario where the current player is the last one
     * to place a totem ({@code numPlayers = 1}), causing {@code advanceOrTransition}
     * to trigger a state change to {@link PickCardState}.
     *
     * @throws GameException never thrown by stubs
     */
    private void stubContextForLastPlayerPlacement() throws GameException {
        stubContextForPlaceTotemBase();
        when(context.getNumPlayers()).thenReturn(NUM_PLAYERS_ONE);
    }

    /**
     * Full happy-path stub for the scenario where more players still need to place
     * their totems ({@code numPlayers = 2}), causing {@code advanceOrTransition} to
     * advance to the next player without changing state.
     *
     * @throws GameException never thrown by stubs
     */
    private void stubContextForNonLastPlayerPlacement() throws GameException {
        stubContextForPlaceTotemBase();
        when(context.getNumPlayers()).thenReturn(NUM_PLAYERS_TWO);
        PlayerInterface secondPlayer = mock(PlayerInterface.class);
        when(context.getCurrentPlayer()).thenReturn(secondPlayer);
        when(secondPlayer.getNickname()).thenReturn(SECOND_PLAYER_NICKNAME);
    }

    // ================================================================== entry – initOrder

    /**
     * Verifies that {@code entry()} retrieves the current turn order from the tile.
     */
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

    /**
     * Verifies that {@code entry()} stores the resolved turn order on the game context.
     */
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

    /**
     * Verifies that {@code entry()} sets the current player to the first index (0)
     * after initializing the turn order.
     */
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

    /**
     * Verifies that {@code entry()} notifies observers during the first round.
     */
    @Test
    @DisplayName("entry_WhenFirstRound_NotifiesObservers")
    void entry_WhenFirstRound_NotifiesObservers() {
        // Arrange
        stubContextForEntry(FIRST_ROUND);

        // Act
        placeTotemState.entry();

        // Assert
        verify(context).notifyObservers(any(GameEventInterface.class));
    }

    /**
     * Verifies that {@code entry()} notifies observers during rounds after the first.
     */
    @Test
    @DisplayName("entry_WhenLaterRound_NotifiesObservers")
    void entry_WhenLaterRound_NotifiesObservers() {
        // Arrange
        stubContextForEntry(LATER_ROUND);

        // Act
        placeTotemState.entry();

        // Assert
        verify(context).notifyObservers(any(GameEventInterface.class));
    }

    /**
     * Verifies that {@code entry()} reads the current player's nickname to build
     * the {@code TurnChangedEvent}.
     */
    @Test
    @DisplayName("entry_WhenCalled_NotifiesWithCurrentPlayerNickname")
    void entry_WhenCalled_NotifiesWithCurrentPlayerNickname() {
        // Arrange
        stubContextForEntry(FIRST_ROUND);

        // Act
        placeTotemState.entry();

        // Assert
        verify(currentPlayer).getNickname();
    }

    // ================================================================== managePlaceTotem – guard

    /**
     * Verifies that {@code managePlaceTotem()} throws {@link PlaceTotemException}
     * when the target tile is already occupied.
     */
    @Test
    @DisplayName("managePlaceTotem_WhenTileIsBusy_ThrowsPlaceTotemException")
    void managePlaceTotem_WhenTileIsBusy_ThrowsPlaceTotemException() {
        // Arrange
        when(tile.isBusy()).thenReturn(true);

        // Act & Assert
        assertThrows(PlaceTotemException.class,
                () -> placeTotemState.managePlaceTotem(currentPlayer, tile));
    }

    /**
     * Verifies that {@code managePlaceTotem()} does not interact with the turn-order
     * tile when the target tile is already occupied (early exit after the guard).
     */
    @Test
    @DisplayName("managePlaceTotem_WhenTileIsBusy_DoesNotInteractWithTurnOrderTile")
    void managePlaceTotem_WhenTileIsBusy_DoesNotInteractWithTurnOrderTile() {
        // Arrange
        when(tile.isBusy()).thenReturn(true);

        // Act
        try { placeTotemState.managePlaceTotem(currentPlayer, tile); } catch (GameException ignored) {}

        // Assert
        verify(context, never()).getTurnOrderTile();
    }

    // ================================================================== managePlaceTotem – executePlacement

    /**
     * Verifies that {@code managePlaceTotem()} clears the player's current
     * turn-order slot before moving them to the new tile.
     */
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

    /**
     * Verifies that {@code managePlaceTotem()} assigns the player to the selected
     * offer tile after clearing their current slot.
     */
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

    /**
     * Verifies that {@code managePlaceTotem()} reads the slot position to build
     * the {@code SlotClearedDTO} included in the notification event.
     */
    @Test
    @DisplayName("managePlaceTotem_WhenTileFree_ReadsSlotPositionForDTO")
    void managePlaceTotem_WhenTileFree_ReadsSlotPositionForDTO() throws GameException {
        // Arrange
        stubContextForLastPlayerPlacement();

        // Act
        placeTotemState.managePlaceTotem(currentPlayer, tile);

        // Assert
        verify(slot).getPosition();
    }

    /**
     * Verifies that {@code managePlaceTotem()} reads the tile identifier to build
     * the {@code TileBusyDTO} included in the notification event.
     */
    @Test
    @DisplayName("managePlaceTotem_WhenTileFree_ReadsTileIdForDTO")
    void managePlaceTotem_WhenTileFree_ReadsTileIdForDTO() throws GameException {
        // Arrange
        stubContextForLastPlayerPlacement();

        // Act
        placeTotemState.managePlaceTotem(currentPlayer, tile);

        // Assert
        verify(tile).getId();
    }

    /**
     * Verifies that {@code managePlaceTotem()} notifies observers with a
     * {@code TotemPlacedEvent} after a successful placement.
     */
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

    /**
     * Verifies that {@code managePlaceTotem()} transitions to {@link PickCardState}
     * when the last player places their totem ({@code numPlayers = 1}).
     */
    @Test
    @DisplayName("managePlaceTotem_WhenLastPlayerPlaces_TransitionsToPickCardState")
    void managePlaceTotem_WhenLastPlayerPlaces_TransitionsToPickCardState() throws GameException {
        // Arrange
        stubContextForLastPlayerPlacement();

        // Act
        placeTotemState.managePlaceTotem(currentPlayer, tile);

        // Assert
        verify(context).changeState(any(PickCardState.class));
    }

    /**
     * Verifies that {@code managePlaceTotem()} does not trigger a state change when
     * more players still need to place their totems ({@code numPlayers = 2}).
     */
    @Test
    @DisplayName("managePlaceTotem_WhenMorePlayersRemain_DoesNotTransitionState")
    void managePlaceTotem_WhenMorePlayersRemain_DoesNotTransitionState() throws GameException {
        // Arrange
        stubContextForNonLastPlayerPlacement();

        // Act
        placeTotemState.managePlaceTotem(currentPlayer, tile);

        // Assert
        verify(context, never()).changeState(any());
    }

    /**
     * Verifies that {@code managePlaceTotem()} advances the current player index
     * to 1 when more players remain ({@code numPlayers = 2}).
     */
    @Test
    @DisplayName("managePlaceTotem_WhenMorePlayersRemain_AdvancesCurrentPlayerIndex")
    void managePlaceTotem_WhenMorePlayersRemain_AdvancesCurrentPlayerIndex() throws GameException {
        // Arrange
        stubContextForNonLastPlayerPlacement();

        // Act
        placeTotemState.managePlaceTotem(currentPlayer, tile);

        // Assert
        verify(context).setCurrentPlayer(1);
    }

    /**
     * Verifies that {@code managePlaceTotem()} sends at least two observer notifications
     * when more players remain: one {@code TotemPlacedEvent} and one {@code TurnChangedEvent}
     * for the next player.
     */
    @Test
    @DisplayName("managePlaceTotem_WhenMorePlayersRemain_NotifiesTurnChangedForNextPlayer")
    void managePlaceTotem_WhenMorePlayersRemain_NotifiesTurnChangedForNextPlayer()
            throws GameException {
        // Arrange
        stubContextForNonLastPlayerPlacement();

        // Act
        placeTotemState.managePlaceTotem(currentPlayer, tile);

        // Assert
        verify(context, atLeast(NUM_PLAYERS_TWO)).notifyObservers(any(GameEventInterface.class));
    }

    // ================================================================== exit (inherited no-op)

    /**
     * Verifies that {@code exit()} completes without throwing an exception,
     * confirming it is a deliberate no-op in this state.
     */
    @Test
    @DisplayName("exit_WhenCalled_DoesNotThrowException")
    void exit_WhenCalled_DoesNotThrowException() {
        assertDoesNotThrow(() -> placeTotemState.exit());
    }
}