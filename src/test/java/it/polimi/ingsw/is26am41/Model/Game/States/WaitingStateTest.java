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
 * Unit tests for the {@link WaitingState} class.
 *
 * <p>Covers all significant behaviors of the waiting lobby state, including
 * player registration, state transition when the lobby fills, and the full
 * {@code exit()} sequence: player-order shuffling, turn-order tile assignment,
 * initial food distribution, row initialization, and snapshot notification.</p>
 *
 * <p>Follows the AAA (Arrange, Act, Assert) pattern and uses Mockito strict-stub
 * mode to catch unnecessary stubs early. All literal values are extracted as
 * named constants to avoid magic strings and numbers.</p>
 */
@ExtendWith(MockitoExtension.class)
class WaitingStateTest {

    // ================================================================== mocks

    /** Mock for the {@link Game} context that {@link WaitingState} operates on. */
    @Mock private Game                   context;

    /** Mock for the first player's virtual view, used in {@code addPlayer} tests. */
    @Mock private VirtualView            virtualView;

    /** Mock for the turn-order tile on which players are placed during {@code exit()}. */
    @Mock private TurnOrderTileInterface turnOrderTile;

    /** Mock for the upper card row, used in row-initialization tests. */
    @Mock private CardRowInterface       upperRow;

    /** Mock for the lower card row, used in row-initialization tests. */
    @Mock private CardRowInterface       lowerRow;

    /** Mock for the tribe deck drawn during row initialization. */
    @Mock private TribeDeckInterface     tribeDeck;

    /** Mock for the building deck revealed during row initialization. */
    @Mock private BuildingDeckInterface  buildingDeck;

    // ================================================================== SUT

    /** The {@link WaitingState} instance under test, recreated before each test. */
    private WaitingState waitingState;

    // ================================================================== constants

    /** Totem assigned to the first test player (Alice). */
    private static final Totem  TOTEM_ALICE       = Totem.values()[0];

    /** Totem assigned to the second test player (Bob). */
    private static final Totem  TOTEM_BOB         = Totem.values()[1];

    /** Nickname of the first test player. */
    private static final String NICKNAME_ALICE    = "Alice";

    /** Nickname of the second test player. */
    private static final String NICKNAME_BOB      = "Bob";

    /** Two-player lobby size used in the majority of tests. */
    private static final int    NUM_PLAYERS_TWO   = 2;

    /** Three-player lobby size used in food-distribution tests. */
    private static final int    NUM_PLAYERS_THREE = 3;

    /** Four-player lobby size used in food-distribution tests. */
    private static final int    NUM_PLAYERS_FOUR  = 4;

    /** Food given to the first player in turn order (game rule). */
    private static final int    FOOD_FIRST        = 2;

    /** Food given to the second and third players in turn order (game rule). */
    private static final int    FOOD_SECOND_THIRD = 3;

    /** Food given to the fourth player in turn order (game rule). */
    private static final int    FOOD_FOURTH       = 4;

    /** Number of event/sustenance cards used in single-event tests. */
    private static final int    ONE_EVENT         = 1;

    // ================================================================== setup helpers

    /**
     * Creates a fresh {@link WaitingState} backed by the mocked {@link Game} context
     * before each test, ensuring full isolation between test cases.
     */
    @BeforeEach
    void setUp() {
        waitingState = new WaitingState(context);
    }

    /**
     * Creates a plain {@link PlayerInterface} mock with no stubs configured.
     * Callers must add only the stubs required by their specific test to avoid
     * {@code UnnecessaryStubbingException} in Mockito strict mode.
     *
     * @return a new unstubbed {@link PlayerInterface} mock
     */
    private PlayerInterface createPlayer() {
        return mock(PlayerInterface.class);
    }

    /**
     * Builds an ordered list of {@code count} plain {@link PlayerInterface} mocks.
     * No stubs are configured — callers add only what their test actually needs.
     *
     * @param count number of player mocks to create
     * @return a new list of unstubbed player mocks
     */
    private ArrayList<PlayerInterface> createPlayersOrder(int count) {
        ArrayList<PlayerInterface> order = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            order.add(createPlayer());
        }
        return order;
    }

    /**
     * Stubs all {@link Game} context calls required by the full {@code exit()} path,
     * including {@code prepareGameStart()} and {@code initRows()}.
     *
     * <p>The same {@code playersOrder} list is returned by both {@code getPlayers()}
     * (used during shuffling) and {@code getPlayersOrder()} (used in the tile/food loop),
     * simulating the state after {@code shufflePlayersOrder()} has been called.</p>
     *
     * @param numPlayers   the number of players in the game
     * @param playersOrder the ordered list of player mocks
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
        when(context.buildSnapshot()).thenReturn(
                mock(it.polimi.ingsw.is26am41.Model.Game.Events.GameStartedEvent.class));
    }

    /**
     * Stubs row and deck interactions for {@code initRows()} in the common case
     * where the lower row contains no event or sustenance cards.
     *
     * @param numPlayers the number of players, used to compute draw counts
     */
    private void stubRowsNoEvents(int numPlayers) {
        when(lowerRow.getCharacterCount()).thenReturn(numPlayers + 1);
        when(lowerRow.getEventRow()).thenReturn(new ArrayList<>());
        when(lowerRow.getSustenanceRow()).thenReturn(new ArrayList<>());
        when(tribeDeck.draw(numPlayers + 4)).thenReturn(createTribeCardList(numPlayers + 4));
        when(buildingDeck.revealEra(Era.I)).thenReturn(new ArrayList<>());
    }

    /**
     * Stubs row and deck interactions for {@code initRows()} when the lower row
     * contains event and/or sustenance cards that must be moved to the upper row.
     * The tribe-card draw count is reduced accordingly.
     *
     * @param numPlayers  the number of players, used to compute draw counts
     * @param events      event cards present on the lower row
     * @param sustenances sustenance cards present on the lower row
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

    /**
     * Creates a list of {@code count} distinct {@link TribeCardInterface} mocks.
     *
     * @param count number of mocks to create
     * @return a new list of tribe card mocks
     */
    private ArrayList<TribeCardInterface> createTribeCardList(int count) {
        ArrayList<TribeCardInterface> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            list.add(mock(TribeCardInterface.class));
        }
        return list;
    }

    /**
     * Creates a list of {@code count} distinct {@link EventInterface} mocks.
     *
     * @param count number of mocks to create
     * @return a new list of event card mocks
     */
    private ArrayList<EventInterface> createEventList(int count) {
        ArrayList<EventInterface> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            list.add(mock(EventInterface.class));
        }
        return list;
    }

    // ================================================================== addPlayer

    /**
     * Verifies that {@code addPlayer} delegates the registration to the game context.
     */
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

    /**
     * Verifies that {@code addPlayer} notifies observers with a player-joined event.
     */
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

    /**
     * Verifies that {@code addPlayer} does not trigger a state transition when
     * the lobby is not yet full after the player joins.
     */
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

    /**
     * Verifies that {@code addPlayer} triggers a transition to {@link PlaceTotemState}
     * when the lobby becomes full after the player joins.
     */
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

    /**
     * Verifies that the event passed to {@code notifyObservers} during {@code addPlayer}
     * is non-null.
     */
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

    /**
     * Verifies that {@code exit()} calls {@code setPlayersOrder} on the context,
     * confirming that the player order is computed and stored before the game starts.
     */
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

    /**
     * Verifies that {@code exit()} places every player on the turn-order tile exactly once.
     */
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

    /**
     * Verifies that {@code exit()} increments the round counter on the context.
     */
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

    /**
     * Verifies that {@code exit()} sends the game snapshot to all registered observers.
     */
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

    /**
     * Verifies that the first player in turn order receives {@value #FOOD_FIRST} food,
     * as required by the initial food distribution rule.
     */
    @Test
    @DisplayName("exit_WhenFirstPlayerInOrder_GivesFood2")
    void exit_WhenFirstPlayerInOrder_GivesFood2() throws GameException {
        // Arrange
        ArrayList<PlayerInterface> players = createPlayersOrder(NUM_PLAYERS_TWO);
        stubContextForExit(NUM_PLAYERS_TWO, players);
        stubRowsNoEvents(NUM_PLAYERS_TWO);

        // Act
        waitingState.exit();

        // Assert
        verify(players.get(0)).addFood(FOOD_FIRST);
    }

    /**
     * Verifies that the second player in turn order receives {@value #FOOD_SECOND_THIRD} food.
     */
    @Test
    @DisplayName("exit_WhenSecondPlayerInOrder_GivesFood3")
    void exit_WhenSecondPlayerInOrder_GivesFood3() throws GameException {
        // Arrange
        ArrayList<PlayerInterface> players = createPlayersOrder(NUM_PLAYERS_TWO);
        stubContextForExit(NUM_PLAYERS_TWO, players);
        stubRowsNoEvents(NUM_PLAYERS_TWO);

        // Act
        waitingState.exit();

        // Assert
        verify(players.get(1)).addFood(FOOD_SECOND_THIRD);
    }

    /**
     * Verifies that the third player in turn order receives {@value #FOOD_SECOND_THIRD} food.
     */
    @Test
    @DisplayName("exit_WhenThirdPlayerInOrder_GivesFood3")
    void exit_WhenThirdPlayerInOrder_GivesFood3() throws GameException {
        // Arrange
        ArrayList<PlayerInterface> players = createPlayersOrder(NUM_PLAYERS_THREE);
        stubContextForExit(NUM_PLAYERS_THREE, players);
        stubRowsNoEvents(NUM_PLAYERS_THREE);

        // Act
        waitingState.exit();

        // Assert
        verify(players.get(2)).addFood(FOOD_SECOND_THIRD);
    }

    /**
     * Verifies that the fourth player in turn order receives {@value #FOOD_FOURTH} food.
     */
    @Test
    @DisplayName("exit_WhenFourthPlayerInOrder_GivesFood4")
    void exit_WhenFourthPlayerInOrder_GivesFood4() throws GameException {
        // Arrange
        ArrayList<PlayerInterface> players = createPlayersOrder(NUM_PLAYERS_FOUR);
        stubContextForExit(NUM_PLAYERS_FOUR, players);
        stubRowsNoEvents(NUM_PLAYERS_FOUR);

        // Act
        waitingState.exit();

        // Assert
        verify(players.get(3)).addFood(FOOD_FOURTH);
    }

    // ================================================================== exit → initRows (no events)

    /**
     * Verifies that {@code drawOne()} is never called when the lower row already
     * contains the required number of character cards.
     */
    @Test
    @DisplayName("exit_WhenLowerRowAlreadyFull_DoesNotDrawFromTribeDeckForLowerRow")
    void exit_WhenLowerRowAlreadyFull_DoesNotDrawFromTribeDeckForLowerRow() throws GameException {
        // Arrange
        ArrayList<PlayerInterface> players = createPlayersOrder(NUM_PLAYERS_TWO);
        stubContextForExit(NUM_PLAYERS_TWO, players);
        stubRowsNoEvents(NUM_PLAYERS_TWO);

        // Act
        waitingState.exit();

        // Assert
        verify(tribeDeck, never()).drawOne();
    }

    /**
     * Verifies that exactly one card is drawn from the tribe deck and added to the
     * lower row when the row is one card short of its target.
     */
    @Test
    @DisplayName("exit_WhenLowerRowNeedsOneCard_DrawsOneCardFromTribeDeck")
    void exit_WhenLowerRowNeedsOneCard_DrawsOneCardFromTribeDeck() throws GameException {
        // Arrange
        ArrayList<PlayerInterface> players = createPlayersOrder(NUM_PLAYERS_TWO);
        stubContextForExit(NUM_PLAYERS_TWO, players);

        int lowerTarget = NUM_PLAYERS_TWO + 1;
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

    /**
     * Verifies that the upper row is refilled with exactly {@code numPlayers + 4}
     * tribe cards when no events are present on the lower row.
     */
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

    /**
     * Verifies that {@code exit()} reveals Era I building cards and adds them to the
     * upper row during row initialization.
     */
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

    /**
     * Verifies that {@code addEvents} is never called on the upper row when the
     * lower row contains no event or sustenance cards.
     */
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

    /**
     * Verifies that {@code exit()} always clears both events and sustenances from
     * the lower row, regardless of whether any were present.
     */
    @Test
    @DisplayName("exit_WhenNoEventsOnLowerRow_ClearsEventsAndSustenancesFromLowerRow")
    void exit_WhenNoEventsOnLowerRow_ClearsEventsAndSustenancesFromLowerRow() throws GameException {
        // Arrange
        ArrayList<PlayerInterface> players = createPlayersOrder(NUM_PLAYERS_TWO);
        stubContextForExit(NUM_PLAYERS_TWO, players);
        stubRowsNoEvents(NUM_PLAYERS_TWO);

        // Act
        waitingState.exit();

        // Assert
        verify(lowerRow).clearEvents();
        verify(lowerRow).clearSustenances();
    }

    // ================================================================== exit → initRows (with events)

    /**
     * Verifies that event cards present on the lower row are moved to the upper row
     * and cleared from the lower row during {@code exit()}.
     */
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

    /**
     * Verifies that sustenance cards present on the lower row are moved to the upper
     * row and cleared from the lower row during {@code exit()}.
     */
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

    /**
     * Verifies that the tribe-card draw count for the upper row is reduced by the
     * number of event cards moved from the lower row, since those slots are already filled.
     */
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

        // Assert
        int expectedDraw = NUM_PLAYERS_TWO + 4 - ONE_EVENT;
        verify(tribeDeck).draw(expectedDraw);
    }

    // ================================================================== entry (inherited no-op)

    /**
     * Verifies that {@code entry()} completes without throwing an exception,
     * confirming it is a deliberate no-op in this state.
     */
    @Test
    @DisplayName("entry_WhenCalled_DoesNotThrowException")
    void entry_WhenCalled_DoesNotThrowException() {
        // Act & Assert
        assertDoesNotThrow(() -> waitingState.entry());
    }
}