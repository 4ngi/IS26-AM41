package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Events.EventInterface;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Model.Game.Events.RowsUpdatedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Decks.BuildingDeckInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Decks.TribeDeckInterface;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the {@link ResolutionState} class.
 *
 * <p>Covers the full resolution sequence executed at the end of each round:
 * event resolution (ordering by era, regular before sustenance, upper-row
 * inclusion on the last round), row updates, era transitions, building
 * end-of-round callbacks, observer notification, and state transitions.</p>
 *
 * <p>Follows the AAA (Arrange, Act, Assert) pattern and uses Mockito strict-stub
 * mode to detect unnecessary stubs early. All literal values are extracted as
 * named constants to avoid magic strings and numbers.</p>
 */
@ExtendWith(MockitoExtension.class)
class ResolutionStateTest {

    // ================================================================ mocks

    /** Mock for the {@link Game} context that {@link ResolutionState} operates on. */
    @Mock private Game               context;

    /** Mock for the lower card row. */
    @Mock private CardRowInterface   lowerRow;

    /** Mock for the upper card row. */
    @Mock private CardRowInterface   upperRow;

    /** Mock for the tribe deck drawn during row updates. */
    @Mock private TribeDeckInterface tribeDeck;

    /** Mock for the building deck revealed on era transitions. */
    @Mock private BuildingDeckInterface buildingDeck;

    /** Mock for the single player used in player-related tests. */
    @Mock private PlayerInterface    player;

    /** Mock for the tribe owned by {@link #player}. */
    @Mock private MyTribeInterface   tribe;

    /** Mock for the building owned by {@link #player}'s tribe. */
    @Mock private BuildingInterface  building;

    /** Mock for a single tribe card drawn during row-refill tests. */
    @Mock private TribeCardInterface drawnCard;

    // ================================================================= SUT

    /** The {@link ResolutionState} instance under test, recreated before each test. */
    private ResolutionState resolutionState;

    // ======================================================= constants

    /** Round number immediately before the final round (round 9). */
    private static final int ROUND_BEFORE_LAST = 9;

    /** The final round number, after which the game ends (round 10). */
    private static final int LAST_ROUND        = 10;

    /** Number of players used to compute the tribe-card draw amount. */
    private static final int NUM_PLAYERS       = 2;

    /**
     * Expected number of tribe cards drawn per round:
     * {@code numPlayers + 4}.
     */
    private static final int DRAW_AMOUNT       = NUM_PLAYERS + 4;

    /** The first {@link Era} value, used as the "current era" in era-change tests. */
    private static final Era FIRST_ERA         = Era.values()[0];

    /** The second {@link Era} value, used as the "new era" in era-change tests. */
    private static final Era SECOND_ERA        = Era.values()[1];

    // ================================================================= state

    /**
     * Shared player list populated in {@link #setUp()} and reused across tests
     * that need a non-empty player collection.
     */
    private final ArrayList<PlayerInterface> players = new ArrayList<>();

    // ================================================================= setup

    /**
     * Creates a fresh {@link ResolutionState} and populates the shared player list
     * before each test, ensuring full isolation between test cases.
     */
    @BeforeEach
    void setUp() {
        resolutionState = new ResolutionState(context);
        players.add(player);
    }

    // ======================================================== entry – last round

    /**
     * Verifies that {@code entry()} transitions to {@link EndGameState} when
     * the current round is the final round (10).
     */
    @Test
    @DisplayName("entry_WhenTenthRound_TransitionsToEndGameState")
    void entry_WhenTenthRound_TransitionsToEndGameState() {
        // Arrange
        stubTenthRoundWithNoEvents();

        // Act
        assertDoesNotThrow(() -> resolutionState.entry());

        // Assert
        assertDoesNotThrow(() ->
                verify(context).changeState(any(EndGameState.class))
        );
    }

    /**
     * Verifies that {@code entry()} does not increment the round or access the
     * decks when the current round is the final round (10).
     */
    @Test
    @DisplayName("entry_WhenTenthRound_DoesNotStartNewRound")
    void entry_WhenTenthRound_DoesNotStartNewRound() {
        // Arrange
        stubTenthRoundWithNoEvents();

        // Act
        assertDoesNotThrow(() -> resolutionState.entry());

        // Assert
        verify(context, never()).incRound();
        verify(context, never()).getTribeDeck();
        verify(context, never()).getBuildingDeck();
    }

    /**
     * Verifies that {@code entry()} does not transition to {@link PlaceTotemState}
     * when the current round is the final round (10).
     */
    @Test
    @DisplayName("entry_WhenTenthRound_DoesNotTransitionToPlaceTotemState")
    void entry_WhenTenthRound_DoesNotTransitionToPlaceTotemState() {
        // Arrange
        stubTenthRoundWithNoEvents();

        // Act
        assertDoesNotThrow(() -> resolutionState.entry());

        // Assert
        assertDoesNotThrow(() ->
                verify(context, never()).changeState(any(PlaceTotemState.class))
        );
    }

    // ========================================================= entry – normal round

    /**
     * Verifies that {@code entry()} increments the round counter when the current
     * round is below the final round.
     */
    @Test
    @DisplayName("entry_WhenRoundIsBelowTen_IncrementsRound")
    void entry_WhenRoundIsBelowTen_IncrementsRound() {
        // Arrange
        stubEntryForNextRound(FIRST_ERA, FIRST_ERA);

        // Act
        assertDoesNotThrow(() -> resolutionState.entry());

        // Assert
        verify(context).incRound();
    }

    /**
     * Verifies that {@code entry()} draws exactly {@value #DRAW_AMOUNT} tribe cards
     * from the deck when the current round is below the final round.
     */
    @Test
    @DisplayName("entry_WhenRoundIsBelowTen_DrawsExpectedNumberOfCards")
    void entry_WhenRoundIsBelowTen_DrawsExpectedNumberOfCards() {
        // Arrange
        stubEntryForNextRound(FIRST_ERA, FIRST_ERA);

        // Act
        assertDoesNotThrow(() -> resolutionState.entry());

        // Assert
        verify(tribeDeck).draw(DRAW_AMOUNT);
    }

    /**
     * Verifies that {@code entry()} updates the rows in the correct order:
     * clear lower, shift upper into lower, then refill upper.
     */
    @Test
    @DisplayName("entry_WhenRoundIsBelowTen_UpdatesRows")
    void entry_WhenRoundIsBelowTen_UpdatesRows() {
        // Arrange
        stubEntryForNextRound(FIRST_ERA, FIRST_ERA);
        InOrder inOrder = inOrder(lowerRow, upperRow);

        // Act
        assertDoesNotThrow(() -> resolutionState.entry());

        // Assert
        inOrder.verify(lowerRow).clearLowerRowTribeCards();
        inOrder.verify(upperRow).shiftRow(lowerRow);
        inOrder.verify(upperRow).refill(any(ArrayList.class));
    }

    /**
     * Verifies that {@code entry()} does not update the era or access the building
     * deck when the era does not change between rounds.
     */
    @Test
    @DisplayName("entry_WhenEraDoesNotChange_DoesNotRefreshBuildings")
    void entry_WhenEraDoesNotChange_DoesNotRefreshBuildings() {
        // Arrange
        stubEntryForNextRound(FIRST_ERA, FIRST_ERA);

        // Act
        assertDoesNotThrow(() -> resolutionState.entry());

        // Assert
        verify(context, never()).setCurrentEra(any(Era.class));
        verify(context, never()).getBuildingDeck();
    }

    /**
     * Verifies that {@code entry()} sets the new era, shifts buildings between rows,
     * and refills the upper row with the new era's buildings when the era changes.
     */
    @Test
    @DisplayName("entry_WhenEraChanges_RefreshesBuildingsForNewEra")
    void entry_WhenEraChanges_RefreshesBuildingsForNewEra() {
        // Arrange
        stubEntryForNextRound(FIRST_ERA, SECOND_ERA);
        ArrayList<BuildingInterface> newBuildings = new ArrayList<>();
        when(context.getBuildingDeck()).thenReturn(buildingDeck);
        when(buildingDeck.revealEra(SECOND_ERA)).thenReturn(newBuildings);

        // Act
        assertDoesNotThrow(() -> resolutionState.entry());

        // Assert
        verify(context).setCurrentEra(SECOND_ERA);
        verify(lowerRow).clearLowerRowBuildings();
        verify(upperRow).shiftBuildings(lowerRow);
        verify(buildingDeck).revealEra(SECOND_ERA);
        verify(upperRow).refillBuildings(newBuildings);
    }

    /**
     * Verifies that {@code entry()} calls {@code onEndRound} on every building
     * owned by every player at the end of the round.
     */
    @Test
    @DisplayName("entry_WhenRoundEnds_CallsOnEndRoundForEveryBuilding")
    void entry_WhenRoundEnds_CallsOnEndRoundForEveryBuilding() {
        // Arrange
        stubEntryForNextRound(FIRST_ERA, FIRST_ERA);

        // Act
        assertDoesNotThrow(() -> resolutionState.entry());

        // Assert
        verify(building).onEndRound(player);
    }

    /**
     * Verifies that {@code entry()} reads card data from both rows to construct
     * the {@link RowsUpdatedEvent} sent to observers.
     */
    @Test
    @DisplayName("entry_WhenRoundEnds_ReadsAllRowsDataForRowsUpdatedEvent")
    void entry_WhenRoundEnds_ReadsAllRowsDataForRowsUpdatedEvent() {
        // Arrange
        stubEntryForNextRound(FIRST_ERA, FIRST_ERA);

        // Act
        assertDoesNotThrow(() -> resolutionState.entry());

        // Assert – upper row
        verify(upperRow).getCharacterCards();
        verify(upperRow).getEventCardIds();
        verify(upperRow).getSustenanceCardIds();
        verify(upperRow).getBuildingCardIds();

        // Assert – lower row
        verify(lowerRow).getCharacterCards();
        verify(lowerRow).getEventCardIds();
        verify(lowerRow).getSustenanceCardIds();
        verify(lowerRow).getBuildingCardIds();
    }

    /**
     * Verifies that {@code entry()} notifies observers with a {@link RowsUpdatedEvent}
     * after updating the rows.
     */
    @Test
    @DisplayName("entry_WhenRoundEnds_NotifiesObserversWithRowsUpdatedEvent")
    void entry_WhenRoundEnds_NotifiesObserversWithRowsUpdatedEvent() {
        // Arrange
        stubEntryForNextRound(FIRST_ERA, FIRST_ERA);

        // Act
        assertDoesNotThrow(() -> resolutionState.entry());

        // Assert
        verify(context).notifyObservers(
                argThat(event -> event instanceof RowsUpdatedEvent)
        );
    }

    /**
     * Verifies that {@code entry()} transitions to {@link PlaceTotemState} after
     * completing a normal (non-final) round.
     */
    @Test
    @DisplayName("entry_WhenRoundEnds_TransitionsToPlaceTotemState")
    void entry_WhenRoundEnds_TransitionsToPlaceTotemState() {
        // Arrange
        stubEntryForNextRound(FIRST_ERA, FIRST_ERA);

        // Act
        assertDoesNotThrow(() -> resolutionState.entry());

        // Assert
        assertDoesNotThrow(() ->
                verify(context).changeState(any(PlaceTotemState.class))
        );
    }

    // ========================================================= resolveEvents

    /**
     * Verifies that {@code resolveEvents()} resolves regular event cards before
     * sustenance event cards and notifies observers with their results in that order.
     */
    @Test
    @DisplayName("resolveEvents_WhenRegularAndSustenanceEventsExist_ResolvesRegularFirst")
    void resolveEvents_WhenRegularAndSustenanceEventsExist_ResolvesRegularFirst() {
        // Arrange
        EventInterface regularEvent    = mock(EventInterface.class);
        EventInterface sustenanceEvent = mock(EventInterface.class);
        GameEventInterface regularResult    = mock(GameEventInterface.class);
        GameEventInterface sustenanceResult = mock(GameEventInterface.class);

        when(context.getCurrentRound()).thenReturn(ROUND_BEFORE_LAST);
        when(context.getCardRow(false)).thenReturn(lowerRow);
        when(context.getCardRow(true)).thenReturn(upperRow);
        when(context.getPlayers()).thenReturn(players);
        when(lowerRow.getEventRow()).thenReturn(new ArrayList<>(List.of(regularEvent)));
        when(lowerRow.getSustenanceRow()).thenReturn(new ArrayList<>(List.of(sustenanceEvent)));
        when(regularEvent.resolveEvent(players)).thenReturn(regularResult);
        when(sustenanceEvent.resolveEvent(players)).thenReturn(sustenanceResult);

        InOrder inOrder = inOrder(regularEvent, sustenanceEvent, context);

        // Act
        resolutionState.resolveEvents();

        // Assert
        inOrder.verify(regularEvent).resolveEvent(players);
        inOrder.verify(context).notifyObservers(regularResult);
        inOrder.verify(sustenanceEvent).resolveEvent(players);
        inOrder.verify(context).notifyObservers(sustenanceResult);
    }

    /**
     * Verifies that {@code resolveEvents()} resolves events from earlier eras
     * before events from later eras when multiple events are present.
     */
    @Test
    @DisplayName("resolveEvents_WhenEventsHaveDifferentEras_ResolvesEarlierEraFirst")
    void resolveEvents_WhenEventsHaveDifferentEras_ResolvesEarlierEraFirst() {
        // Arrange
        EventInterface laterEvent   = mock(EventInterface.class);
        EventInterface earlierEvent = mock(EventInterface.class);
        GameEventInterface laterResult   = mock(GameEventInterface.class);
        GameEventInterface earlierResult = mock(GameEventInterface.class);

        when(context.getCurrentRound()).thenReturn(ROUND_BEFORE_LAST);
        when(context.getCardRow(false)).thenReturn(lowerRow);
        when(context.getCardRow(true)).thenReturn(upperRow);
        when(context.getPlayers()).thenReturn(players);
        when(lowerRow.getEventRow())
                .thenReturn(new ArrayList<>(List.of(laterEvent, earlierEvent)));
        when(lowerRow.getSustenanceRow()).thenReturn(new ArrayList<>());
        when(laterEvent.getEra()).thenReturn(SECOND_ERA);
        when(earlierEvent.getEra()).thenReturn(FIRST_ERA);
        when(laterEvent.resolveEvent(players)).thenReturn(laterResult);
        when(earlierEvent.resolveEvent(players)).thenReturn(earlierResult);

        InOrder inOrder = inOrder(earlierEvent, laterEvent);

        // Act
        resolutionState.resolveEvents();

        // Assert
        inOrder.verify(earlierEvent).resolveEvent(players);
        inOrder.verify(laterEvent).resolveEvent(players);
    }

    /**
     * Verifies that {@code resolveEvents()} also resolves event and sustenance cards
     * from the upper row when the current round is the final round (10).
     */
    @Test
    @DisplayName("resolveEvents_WhenTenthRound_AlsoResolvesEventsFromUpperRow")
    void resolveEvents_WhenTenthRound_AlsoResolvesEventsFromUpperRow() {
        // Arrange
        EventInterface lowerEvent = mock(EventInterface.class);
        EventInterface upperEvent = mock(EventInterface.class);
        GameEventInterface lowerResult = mock(GameEventInterface.class);
        GameEventInterface upperResult = mock(GameEventInterface.class);

        when(context.getCurrentRound()).thenReturn(LAST_ROUND);
        when(context.getCardRow(false)).thenReturn(lowerRow);
        when(context.getCardRow(true)).thenReturn(upperRow);
        when(context.getPlayers()).thenReturn(players);
        when(lowerRow.getEventRow()).thenReturn(new ArrayList<>(List.of(lowerEvent)));
        when(lowerRow.getSustenanceRow()).thenReturn(new ArrayList<>());
        when(upperRow.getEventRow()).thenReturn(new ArrayList<>(List.of(upperEvent)));
        when(upperRow.getSustenanceRow()).thenReturn(new ArrayList<>());
        when(lowerEvent.getEra()).thenReturn(FIRST_ERA);
        when(upperEvent.getEra()).thenReturn(SECOND_ERA);
        when(lowerEvent.resolveEvent(players)).thenReturn(lowerResult);
        when(upperEvent.resolveEvent(players)).thenReturn(upperResult);

        // Act
        resolutionState.resolveEvents();

        // Assert
        verify(lowerEvent).resolveEvent(players);
        verify(upperEvent).resolveEvent(players);
        verify(context).notifyObservers(lowerResult);
        verify(context).notifyObservers(upperResult);
    }

    // ============================================================ updateRows

    /**
     * Verifies that {@code updateRows()} clears the lower row, shifts the upper row
     * into the lower row, and refills the upper row — in that exact order.
     */
    @Test
    @DisplayName("updateRows_WhenCalled_ClearsLowerShiftsUpperAndRefillsUpper")
    void updateRows_WhenCalled_ClearsLowerShiftsUpperAndRefillsUpper() {
        // Arrange
        ArrayList<TribeCardInterface> newUpperRow = new ArrayList<>();
        when(context.getCardRow(false)).thenReturn(lowerRow);
        when(context.getCardRow(true)).thenReturn(upperRow);
        InOrder inOrder = inOrder(lowerRow, upperRow);

        // Act
        resolutionState.updateRows(newUpperRow);

        // Assert
        inOrder.verify(lowerRow).clearLowerRowTribeCards();
        inOrder.verify(upperRow).shiftRow(lowerRow);
        inOrder.verify(upperRow).refill(newUpperRow);
    }

    // =========================================================== startNewEra

    /**
     * Verifies that {@code startNewEra()} updates the era on the context, shifts
     * buildings from the upper to the lower row, reveals the new era's buildings,
     * and refills the upper row — all in the correct order.
     */
    @Test
    @DisplayName("startNewEra_WhenCalled_UpdatesEraAndRefreshesBuildings")
    void startNewEra_WhenCalled_UpdatesEraAndRefreshesBuildings() {
        // Arrange
        ArrayList<BuildingInterface> newBuildings = new ArrayList<>();
        when(context.getCardRow(false)).thenReturn(lowerRow);
        when(context.getCardRow(true)).thenReturn(upperRow);
        when(context.getBuildingDeck()).thenReturn(buildingDeck);
        when(context.getCurrentEra()).thenReturn(SECOND_ERA);
        when(buildingDeck.revealEra(SECOND_ERA)).thenReturn(newBuildings);
        InOrder inOrder = inOrder(context, lowerRow, upperRow, buildingDeck);

        // Act
        resolutionState.startNewEra(SECOND_ERA);

        // Assert
        inOrder.verify(context).setCurrentEra(SECOND_ERA);
        inOrder.verify(lowerRow).clearLowerRowBuildings();
        inOrder.verify(upperRow).shiftBuildings(lowerRow);
        inOrder.verify(context).getBuildingDeck();
        inOrder.verify(buildingDeck).revealEra(SECOND_ERA);
        inOrder.verify(upperRow).refillBuildings(newBuildings);
    }

    // =============================================================== exit

    /**
     * Verifies that {@code exit()} completes without throwing an exception,
     * confirming it is a deliberate no-op in this state.
     */
    @Test
    @DisplayName("exit_WhenCalled_DoesNotThrowException")
    void exit_WhenCalled_DoesNotThrowException() {
        assertDoesNotThrow(() -> resolutionState.exit());
    }

    // ====================================================== setup helpers

    /**
     * Stubs the lower row to return empty event and sustenance lists.
     * Used in round-9 scenarios where no events need to be resolved.
     */
    private void stubLowerRowWithNoEvents() {
        when(lowerRow.getEventRow()).thenReturn(new ArrayList<>());
        when(lowerRow.getSustenanceRow()).thenReturn(new ArrayList<>());
    }

    /**
     * Stubs all context and row calls required for a round-10 (final round) scenario
     * with no event or sustenance cards on either row.
     */
    private void stubTenthRoundWithNoEvents() {
        when(context.getCurrentRound()).thenReturn(LAST_ROUND);
        when(context.getCardRow(false)).thenReturn(lowerRow);
        when(context.getCardRow(true)).thenReturn(upperRow);
        when(lowerRow.getEventRow()).thenReturn(new ArrayList<>());
        when(lowerRow.getSustenanceRow()).thenReturn(new ArrayList<>());
        when(upperRow.getEventRow()).thenReturn(new ArrayList<>());
        when(upperRow.getSustenanceRow()).thenReturn(new ArrayList<>());
    }

    /**
     * Stubs the player mock to own a single {@link BuildingInterface} mock,
     * satisfying the {@code onEndRound} loop in {@code entry()}.
     */
    private void stubPlayerWithOneBuilding() {
        when(context.getPlayers()).thenReturn(players);
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getBuildings()).thenReturn(new ArrayList<>(List.of(building)));
    }

    /**
     * Stubs all context, row, and deck calls required by {@code entry()} for a
     * normal (non-final) round. The era sequence is provided by the caller so
     * the same helper can cover both same-era and era-change scenarios.
     *
     * <p>The context returns {@code currentEra} on the first call to
     * {@code getCurrentEra()} (used for the era-change check) and {@code newEra}
     * on the second call (used inside {@code startNewEra()} when the era changes).</p>
     *
     * @param currentEra the era active at the start of the round
     * @param newEra     the era that will be active after the round resolves
     */
    private void stubEntryForNextRound(Era currentEra, Era newEra) {
        ArrayList<TribeCardInterface> newUpperRow = new ArrayList<>(List.of(drawnCard));

        when(context.getCurrentRound()).thenReturn(ROUND_BEFORE_LAST);
        when(context.getNumPlayers()).thenReturn(NUM_PLAYERS);
        when(context.getCardRow(false)).thenReturn(lowerRow);
        when(context.getCardRow(true)).thenReturn(upperRow);

        stubLowerRowWithNoEvents();

        when(context.getCurrentEra()).thenReturn(currentEra, newEra);
        when(context.getTribeDeck()).thenReturn(tribeDeck);
        when(tribeDeck.draw(DRAW_AMOUNT)).thenReturn(newUpperRow);
        when(drawnCard.getEra()).thenReturn(newEra);

        stubPlayerWithOneBuilding();
    }
}