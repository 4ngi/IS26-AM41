package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Board.TurnOrderTileInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Decks.BuildingDeckInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Decks.TribeDeckInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Events.EventInterface;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link WaitingState}.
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
 *   <li>Focus on methods with complex logic (exit/prepareGameStart/giveInitialFood)</li>
 *   <li>No I/O or network calls → tests are fast</li>
 *   <li>No magic strings or numbers: all literal values are named constants</li>
 * </ol>
 */
@ExtendWith(MockitoExtension.class)
class WaitingStateTest {

    // ================================================================== mocks

    @Mock private Game                   context;
    @Mock private VirtualView            virtualView;
    @Mock private TurnOrderTileInterface turnOrderTile;
    @Mock private CardRowInterface       upperRow;
    @Mock private CardRowInterface       lowerRow;
    @Mock private TribeDeckInterface     tribeDeck;
    @Mock private BuildingDeckInterface  buildingDeck;

    // ================================================================== SUT

    private WaitingState waitingState;

    // ================================================================== named constants (BP #10)

    private static final Totem TOTEM_ALICE       = Totem.values()[0];
    private static final Totem TOTEM_BOB         = Totem.values()[1];
    private static final String NICKNAME_ALICE   = "Alice";
    private static final String NICKNAME_BOB     = "Bob";
    private static final int   NUM_PLAYERS_TWO   = 2;
    private static final int   NUM_PLAYERS_THREE = 3;
    private static final int   NUM_PLAYERS_FOUR  = 4;
    private static final int   FOOD_FIRST        = 2;
    private static final int   FOOD_SECOND_THIRD = 3;
    private static final int   FOOD_FOURTH       = 4;
    private static final int   ONE_EVENT         = 1;

    // ================================================================== setup helpers (BP #5)

    @BeforeEach
    void setUp() {
        waitingState = new WaitingState(context);
    }

    /**
     * Creates a plain PlayerInterface mock.
     * Nickname is NOT stubbed here: add it explicitly in the test only when needed,
     * to avoid UnnecessaryStubbingException in strict mode.
     */
    private PlayerInterface createPlayer() {
        return mock(PlayerInterface.class);
    }

    /**
     * Builds an ordered list of {@code count} plain PlayerInterface mocks.
     * No stub is configured on them — add only what each test actually needs.
     */
    private ArrayList<PlayerInterface> createPlayersOrder(int count) {
        ArrayList<PlayerInterface> order = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            order.add(createPlayer());
        }
        return order;
    }

    /**
     * Stubs all context calls needed by exit() → prepareGameStart() → initRows().
     * The same list is returned by both getPlayers() (for shuffle) and getPlayersOrder()
     * (for the tile/food loop), which simulates the state after shufflePlayersOrder().
     */
    private void stubContextForExit(int numPlayers, ArrayList<PlayerInterface> playersOrder) {
        when(context.getPlayers()).thenReturn(playersOrder);
        when(context.getPlayersOrder()).thenReturn(playersOrder);
        when(context.getNumPlayers()).thenReturn(numPlayers);
        when(context.getTurnOrderTile()).thenReturn(turnOrderTile);
        when(context.getCardRow(false)).thenReturn(lowerRow);
        when(context.getCardRow(true)).thenReturn(upperRow);
        when(context.getTribeDeck()).thenReturn(tribeDeck);
        when(context.getBuildingDeck()).thenReturn(buildingDeck);
        // buildSnapshot() result is passed directly to notifyObservers() in exit().
        // Without this stub the mock returns null, making any(GameEventInterface.class) fail.
        when(context.buildSnapshot()).thenReturn(
                mock(it.polimi.ingsw.is26am41.Model.Game.Events.GameStartedEvent.class));
    }

    /**
     * Stubs row/deck interactions for initRows() when no events or sustenances
     * are present on the lower row.
     */
    private void stubRowsNoEvents(int numPlayers) {
        when(lowerRow.getCharacterCount()).thenReturn(numPlayers + 1);
        when(lowerRow.getEventRow()).thenReturn(new ArrayList<>());
        when(lowerRow.getSustenanceRow()).thenReturn(new ArrayList<>());
        when(tribeDeck.draw(numPlayers + 4)).thenReturn(createTribeCardList(numPlayers + 4));
        when(buildingDeck.revealEra(Era.I)).thenReturn(new ArrayList<>());
    }

    /**
     * Stubs row/deck interactions for initRows() with events and/or sustenances
     * present on the lower row that must be moved to the upper row.
     */
    private void stubRowsWithEvents(int numPlayers,
                                    ArrayList<EventInterface> events,
                                    ArrayList<EventInterface> sustenances) {
        when(lowerRow.getCharacterCount()).thenReturn(numPlayers + 1);
        when(lowerRow.getEventRow()).thenReturn(events);
        when(lowerRow.getSustenanceRow()).thenReturn(sustenances);
        int tribeDrawCount = numPlayers + 4 - events.size() - sustenances.size();
        when(tribeDeck.draw(tribeDrawCount)).thenReturn(createTribeCardList(tribeDrawCount));
        when(buildingDeck.revealEra(Era.I)).thenReturn(new ArrayList<>());
    }

    /** Returns a list of {@code count} distinct TribeCardInterface mocks. */
    private ArrayList<TribeCardInterface> createTribeCardList(int count) {
        ArrayList<TribeCardInterface> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            list.add(mock(TribeCardInterface.class));
        }
        return list;
    }

    /** Returns a list of {@code count} distinct EventInterface mocks. */
    private ArrayList<EventInterface> createEventList(int count) {
        ArrayList<EventInterface> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            list.add(mock(EventInterface.class));
        }
        return list;
    }

    // ================================================================== addPlayer

    @Test
    @DisplayName("addPlayer_WhenCalled_AddsPlayerToGameList")
    void addPlayer_WhenCalled_AddsPlayerToGameList() throws GameException {
        // Arrange
        when(context.getNumPlayers()).thenReturn(NUM_PLAYERS_TWO);
        when(context.getPlayers()).thenReturn(new ArrayList<>(List.of(createPlayer())));
        when(context.isLobbyFull()).thenReturn(false);

        // Act
        waitingState.addPlayer(NICKNAME_ALICE, TOTEM_ALICE, virtualView);

        // Assert
        verify(context).addPlayerToList(NICKNAME_ALICE, TOTEM_ALICE, virtualView);
    }

    @Test
    @DisplayName("addPlayer_WhenCalled_NotifiesObserversWithPlayerJoinedEvent")
    void addPlayer_WhenCalled_NotifiesObserversWithPlayerJoinedEvent() throws GameException {
        // Arrange
        when(context.getNumPlayers()).thenReturn(NUM_PLAYERS_TWO);
        when(context.getPlayers()).thenReturn(new ArrayList<>(List.of(createPlayer())));
        when(context.isLobbyFull()).thenReturn(false);

        // Act
        waitingState.addPlayer(NICKNAME_ALICE, TOTEM_ALICE, virtualView);

        // Assert
        verify(context).notifyObservers(any(GameEventInterface.class));
    }

    @Test
    @DisplayName("addPlayer_WhenLobbyNotFull_DoesNotChangeState")
    void addPlayer_WhenLobbyNotFull_DoesNotChangeState() throws GameException {
        // Arrange
        when(context.getNumPlayers()).thenReturn(NUM_PLAYERS_TWO);
        when(context.getPlayers()).thenReturn(new ArrayList<>(List.of(createPlayer())));
        when(context.isLobbyFull()).thenReturn(false);

        // Act
        waitingState.addPlayer(NICKNAME_ALICE, TOTEM_ALICE, virtualView);

        // Assert
        verify(context, never()).changeState(any());
    }

    @Test
    @DisplayName("addPlayer_WhenLobbyBecomesFullAfterJoin_ChangesStateToPlaceTotemState")
    void addPlayer_WhenLobbyBecomesFullAfterJoin_ChangesStateToPlaceTotemState()
            throws GameException {
        // Arrange
        when(context.getNumPlayers()).thenReturn(NUM_PLAYERS_TWO);
        when(context.getPlayers()).thenReturn(
                new ArrayList<>(List.of(createPlayer(), createPlayer())));
        when(context.isLobbyFull()).thenReturn(true);

        // Act
        waitingState.addPlayer(NICKNAME_BOB, TOTEM_BOB, virtualView);

        // Assert
        verify(context).changeState(any(PlaceTotemState.class));
    }

    @Test
    @DisplayName("addPlayer_WhenCalled_NotifiesWithNonNullEvent")
    void addPlayer_WhenCalled_NotifiesWithNonNullEvent() throws GameException {
        // Arrange
        when(context.getNumPlayers()).thenReturn(NUM_PLAYERS_TWO);
        when(context.getPlayers()).thenReturn(new ArrayList<>(List.of(createPlayer())));
        when(context.isLobbyFull()).thenReturn(false);

        ArgumentCaptor<GameEventInterface> eventCaptor =
                ArgumentCaptor.forClass(GameEventInterface.class);

        // Act
        waitingState.addPlayer(NICKNAME_ALICE, TOTEM_ALICE, virtualView);

        // Assert
        verify(context).notifyObservers(eventCaptor.capture());
        assertNotNull(eventCaptor.getValue());
    }

    // ================================================================== exit → shufflePlayersOrder

    @Test
    @DisplayName("exit_WhenCalled_SetsPlayersOrderOnContext")
    void exit_WhenCalled_SetsPlayersOrderOnContext() throws GameException {
        // Arrange
        ArrayList<PlayerInterface> players = createPlayersOrder(NUM_PLAYERS_TWO);
        stubContextForExit(NUM_PLAYERS_TWO, players);
        stubRowsNoEvents(NUM_PLAYERS_TWO);

        // Act
        waitingState.exit();

        // Assert
        verify(context).setPlayersOrder(any());
    }

    // ================================================================== exit → setInFirstFreeSlot

    @Test
    @DisplayName("exit_WhenCalled_SetsEveryPlayerOnTurnOrderTile")
    void exit_WhenCalled_SetsEveryPlayerOnTurnOrderTile() throws GameException {
        // Arrange
        ArrayList<PlayerInterface> players = createPlayersOrder(NUM_PLAYERS_TWO);
        stubContextForExit(NUM_PLAYERS_TWO, players);
        stubRowsNoEvents(NUM_PLAYERS_TWO);

        // Act
        waitingState.exit();

        // Assert
        verify(turnOrderTile, times(NUM_PLAYERS_TWO)).setInFirstFreeSlot(any(PlayerInterface.class));
    }

    // ================================================================== exit → incRound / snapshot

    @Test
    @DisplayName("exit_WhenCalled_IncrementsRound")
    void exit_WhenCalled_IncrementsRound() throws GameException {
        // Arrange
        ArrayList<PlayerInterface> players = createPlayersOrder(NUM_PLAYERS_TWO);
        stubContextForExit(NUM_PLAYERS_TWO, players);
        stubRowsNoEvents(NUM_PLAYERS_TWO);

        // Act
        waitingState.exit();

        // Assert
        verify(context).incRound();
    }

    @Test
    @DisplayName("exit_WhenCalled_SendsSnapshotToObservers")
    void exit_WhenCalled_SendsSnapshotToObservers() throws GameException {
        // Arrange
        ArrayList<PlayerInterface> players = createPlayersOrder(NUM_PLAYERS_TWO);
        stubContextForExit(NUM_PLAYERS_TWO, players);
        stubRowsNoEvents(NUM_PLAYERS_TWO);

        // Act
        waitingState.exit();

        // Assert
        verify(context).notifyObservers(any(GameEventInterface.class));
    }

    // ================================================================== exit → giveInitialFood

    @Test
    @DisplayName("exit_WhenFirstPlayerInOrder_GivesFood2")
    void exit_WhenFirstPlayerInOrder_GivesFood2() throws GameException {
        // Arrange
        ArrayList<PlayerInterface> players = createPlayersOrder(NUM_PLAYERS_TWO);
        stubContextForExit(NUM_PLAYERS_TWO, players);
        stubRowsNoEvents(NUM_PLAYERS_TWO);

        // Act
        waitingState.exit();

        // Assert – index 0 → FOOD_FIRST
        verify(players.get(0)).addFood(FOOD_FIRST);
    }

    @Test
    @DisplayName("exit_WhenSecondPlayerInOrder_GivesFood3")
    void exit_WhenSecondPlayerInOrder_GivesFood3() throws GameException {
        // Arrange
        ArrayList<PlayerInterface> players = createPlayersOrder(NUM_PLAYERS_TWO);
        stubContextForExit(NUM_PLAYERS_TWO, players);
        stubRowsNoEvents(NUM_PLAYERS_TWO);

        // Act
        waitingState.exit();

        // Assert – index 1 → FOOD_SECOND_THIRD
        verify(players.get(1)).addFood(FOOD_SECOND_THIRD);
    }

    @Test
    @DisplayName("exit_WhenThirdPlayerInOrder_GivesFood3")
    void exit_WhenThirdPlayerInOrder_GivesFood3() throws GameException {
        // Arrange
        ArrayList<PlayerInterface> players = createPlayersOrder(NUM_PLAYERS_THREE);
        stubContextForExit(NUM_PLAYERS_THREE, players);
        stubRowsNoEvents(NUM_PLAYERS_THREE);

        // Act
        waitingState.exit();

        // Assert – index 2 → FOOD_SECOND_THIRD
        verify(players.get(2)).addFood(FOOD_SECOND_THIRD);
    }

    @Test
    @DisplayName("exit_WhenFourthPlayerInOrder_GivesFood4")
    void exit_WhenFourthPlayerInOrder_GivesFood4() throws GameException {
        // Arrange
        ArrayList<PlayerInterface> players = createPlayersOrder(NUM_PLAYERS_FOUR);
        stubContextForExit(NUM_PLAYERS_FOUR, players);
        stubRowsNoEvents(NUM_PLAYERS_FOUR);

        // Act
        waitingState.exit();

        // Assert – index 3 → FOOD_FOURTH
        verify(players.get(3)).addFood(FOOD_FOURTH);
    }

    // ================================================================== exit → initRows (no events)

    @Test
    @DisplayName("exit_WhenLowerRowAlreadyFull_DoesNotDrawFromTribeDeckForLowerRow")
    void exit_WhenLowerRowAlreadyFull_DoesNotDrawFromTribeDeckForLowerRow() throws GameException {
        // Arrange
        ArrayList<PlayerInterface> players = createPlayersOrder(NUM_PLAYERS_TWO);
        stubContextForExit(NUM_PLAYERS_TWO, players);
        stubRowsNoEvents(NUM_PLAYERS_TWO);

        // Act
        waitingState.exit();

        // Assert – drawOne() never called since lowerRow is already full
        verify(tribeDeck, never()).drawOne();
    }

    @Test
    @DisplayName("exit_WhenLowerRowNeedsOneCard_DrawsOneCardFromTribeDeck")
    void exit_WhenLowerRowNeedsOneCard_DrawsOneCardFromTribeDeck() throws GameException {
        // Arrange
        ArrayList<PlayerInterface> players = createPlayersOrder(NUM_PLAYERS_TWO);
        stubContextForExit(NUM_PLAYERS_TWO, players);

        int lowerTarget = NUM_PLAYERS_TWO + 1;
        // First call: one card short; second call: full → loop exits
        when(lowerRow.getCharacterCount())
                .thenReturn(lowerTarget - 1)
                .thenReturn(lowerTarget);
        when(lowerRow.getEventRow()).thenReturn(new ArrayList<>());
        when(lowerRow.getSustenanceRow()).thenReturn(new ArrayList<>());

        TribeCardInterface drawnCard = mock(TribeCardInterface.class);
        when(tribeDeck.drawOne()).thenReturn(drawnCard);
        when(tribeDeck.draw(NUM_PLAYERS_TWO + 4)).thenReturn(createTribeCardList(NUM_PLAYERS_TWO + 4));
        when(buildingDeck.revealEra(Era.I)).thenReturn(new ArrayList<>());

        // Act
        waitingState.exit();

        // Assert
        verify(tribeDeck, times(1)).drawOne();
        verify(drawnCard).addToRow(lowerRow);
    }

    @Test
    @DisplayName("exit_WhenNoEventsOnLowerRow_FillsUpperRowWithNumPlayersPlusFourCards")
    void exit_WhenNoEventsOnLowerRow_FillsUpperRowWithNumPlayersPlusFourCards()
            throws GameException {
        // Arrange
        ArrayList<PlayerInterface> players = createPlayersOrder(NUM_PLAYERS_TWO);
        stubContextForExit(NUM_PLAYERS_TWO, players);
        stubRowsNoEvents(NUM_PLAYERS_TWO);

        // Act
        waitingState.exit();

        // Assert
        verify(tribeDeck).draw(NUM_PLAYERS_TWO + 4);
        verify(upperRow).refill(any());
    }

    @Test
    @DisplayName("exit_WhenNoEventsOnLowerRow_RevealsBuildingCardsForEraI")
    void exit_WhenNoEventsOnLowerRow_RevealsBuildingCardsForEraI() throws GameException {
        // Arrange
        ArrayList<PlayerInterface> players = createPlayersOrder(NUM_PLAYERS_TWO);
        stubContextForExit(NUM_PLAYERS_TWO, players);
        stubRowsNoEvents(NUM_PLAYERS_TWO);

        // Act
        waitingState.exit();

        // Assert
        verify(buildingDeck).revealEra(Era.I);
        verify(upperRow).refillBuildings(any());
    }

    @Test
    @DisplayName("exit_WhenNoEventsOnLowerRow_DoesNotAddEventsToUpperRow")
    void exit_WhenNoEventsOnLowerRow_DoesNotAddEventsToUpperRow() throws GameException {
        // Arrange
        ArrayList<PlayerInterface> players = createPlayersOrder(NUM_PLAYERS_TWO);
        stubContextForExit(NUM_PLAYERS_TWO, players);
        stubRowsNoEvents(NUM_PLAYERS_TWO);

        // Act
        waitingState.exit();

        // Assert
        verify(upperRow, never()).addEvents(any());
    }

    @Test
    @DisplayName("exit_WhenNoEventsOnLowerRow_ClearsEventsAndSustenancesFromLowerRow")
    void exit_WhenNoEventsOnLowerRow_ClearsEventsAndSustenancesFromLowerRow() throws GameException {
        // Arrange
        ArrayList<PlayerInterface> players = createPlayersOrder(NUM_PLAYERS_TWO);
        stubContextForExit(NUM_PLAYERS_TWO, players);
        stubRowsNoEvents(NUM_PLAYERS_TWO);

        // Act
        waitingState.exit();

        // Assert – always called regardless of whether events were present
        verify(lowerRow).clearEvents();
        verify(lowerRow).clearSustenances();
    }

    // ================================================================== exit → initRows (with events)

    @Test
    @DisplayName("exit_WhenEventsOnLowerRow_MovesEventsToUpperRow")
    void exit_WhenEventsOnLowerRow_MovesEventsToUpperRow() throws GameException {
        // Arrange
        ArrayList<PlayerInterface> players = createPlayersOrder(NUM_PLAYERS_TWO);
        stubContextForExit(NUM_PLAYERS_TWO, players);
        ArrayList<EventInterface> events = createEventList(ONE_EVENT);
        stubRowsWithEvents(NUM_PLAYERS_TWO, events, new ArrayList<>());

        // Act
        waitingState.exit();

        // Assert
        verify(upperRow).addEvents(events);
        verify(lowerRow).clearEvents();
    }

    @Test
    @DisplayName("exit_WhenSustenancesOnLowerRow_MovesSustenancesToUpperRow")
    void exit_WhenSustenancesOnLowerRow_MovesSustenancesToUpperRow() throws GameException {
        // Arrange
        ArrayList<PlayerInterface> players = createPlayersOrder(NUM_PLAYERS_TWO);
        stubContextForExit(NUM_PLAYERS_TWO, players);
        ArrayList<EventInterface> sustenances = createEventList(ONE_EVENT);
        stubRowsWithEvents(NUM_PLAYERS_TWO, new ArrayList<>(), sustenances);

        // Act
        waitingState.exit();

        // Assert
        verify(upperRow).addEvents(sustenances);
        verify(lowerRow).clearSustenances();
    }

    @Test
    @DisplayName("exit_WhenEventsOnLowerRow_ReducesUpperRowTribeCardDrawByEventCount")
    void exit_WhenEventsOnLowerRow_ReducesUpperRowTribeCardDrawByEventCount()
            throws GameException {
        // Arrange
        ArrayList<PlayerInterface> players = createPlayersOrder(NUM_PLAYERS_TWO);
        stubContextForExit(NUM_PLAYERS_TWO, players);
        ArrayList<EventInterface> events = createEventList(ONE_EVENT);
        stubRowsWithEvents(NUM_PLAYERS_TWO, events, new ArrayList<>());

        // Act
        waitingState.exit();

        // Assert – tribe draw reduced by event count
        int expectedDraw = NUM_PLAYERS_TWO + 4 - ONE_EVENT;
        verify(tribeDeck).draw(expectedDraw);
    }

    // ================================================================== entry (inherited no-op)

    @Test
    @DisplayName("entry_WhenCalled_DoesNotThrowException")
    void entry_WhenCalled_DoesNotThrowException() {
        // Arrange – no setup needed

        // Act & Assert
        assertDoesNotThrow(() -> waitingState.entry());
    }
}