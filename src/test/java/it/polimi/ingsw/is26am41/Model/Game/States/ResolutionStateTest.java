//package it.polimi.ingsw.is26am41.Model.Game.States;
//
//import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
//import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
//import it.polimi.ingsw.is26am41.Model.Cards.Events.EventInterface;
//import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;
//import it.polimi.ingsw.is26am41.Model.Enums.Era;
//import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
//import it.polimi.ingsw.is26am41.Model.Game.Events.RowsUpdatedEvent;
//import it.polimi.ingsw.is26am41.Model.Game.Game;
//import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
//import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
//import it.polimi.ingsw.is26am41.Model.Cards.Decks.BuildingDeckInterface;
//import it.polimi.ingsw.is26am41.Model.Cards.Decks.TribeDeckInterface;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InOrder;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import java.util.ArrayList;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.argThat;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class ResolutionStateTest {
//
//    // ================================================================ mocks
//
//    @Mock private Game context;
//
//    @Mock private CardRowInterface lowerRow;
//    @Mock private CardRowInterface upperRow;
//
//    @Mock private TribeDeckInterface tribeDeck;
//    @Mock private BuildingDeckInterface buildingDeck;
//
//    @Mock private PlayerInterface player;
//    @Mock private MyTribeInterface tribe;
//    @Mock private BuildingInterface building;
//
//    @Mock private TribeCardInterface drawnCard;
//
//    // ================================================================= SUT
//
//    private ResolutionState resolutionState;
//
//    // ======================================================= named constants
//
//    private static final int ROUND_BEFORE_LAST = 9;
//    private static final int LAST_ROUND = 10;
//
//    private static final int NUM_PLAYERS = 2;
//    private static final int DRAW_AMOUNT = NUM_PLAYERS + 4;
//
//    private static final Era FIRST_ERA = Era.values()[0];
//    private static final Era SECOND_ERA = Era.values()[1];
//
//    private final ArrayList<PlayerInterface> players = new ArrayList<>();
//
//    // ================================================================= setup
//
//    @BeforeEach
//    void setUp() {
//        resolutionState = new ResolutionState(context);
//        players.add(player);
//    }
//
//    // ======================================================== entry – last round
//
//    @Test
//    @DisplayName("entry_WhenTenthRound_TransitionsToEndGameState")
//    void entry_WhenTenthRound_TransitionsToEndGameState() {
//        // Arrange
//        stubTenthRoundWithNoEvents();
//
//        // Act
//        assertDoesNotThrow(() -> resolutionState.entry());
//
//        // Assert
//        assertDoesNotThrow(() ->
//                verify(context).changeState(any(EndGameState.class))
//        );
//    }
//
//    @Test
//    @DisplayName("entry_WhenTenthRound_DoesNotStartNewRound")
//    void entry_WhenTenthRound_DoesNotStartNewRound() {
//        // Arrange
//        stubTenthRoundWithNoEvents();
//
//        // Act
//        assertDoesNotThrow(() -> resolutionState.entry());
//
//        // Assert
//        verify(context, never()).incRound();
//        verify(context, never()).getTribeDeck();
//        verify(context, never()).getBuildingDeck();
//    }
//
//    @Test
//    @DisplayName("entry_WhenTenthRound_DoesNotTransitionToPlaceTotemState")
//    void entry_WhenTenthRound_DoesNotTransitionToPlaceTotemState() {
//        // Arrange
//        stubTenthRoundWithNoEvents();
//
//        // Act
//        assertDoesNotThrow(() -> resolutionState.entry());
//
//        // Assert
//        assertDoesNotThrow(() ->
//                verify(context, never()).changeState(any(PlaceTotemState.class))
//        );
//    }
//
//    // ========================================================= entry – normal round
//
//    @Test
//    @DisplayName("entry_WhenRoundIsBelowTen_IncrementsRound")
//    void entry_WhenRoundIsBelowTen_IncrementsRound() {
//        // Arrange
//        stubEntryForNextRound(FIRST_ERA, FIRST_ERA);
//
//        // Act
//        assertDoesNotThrow(() -> resolutionState.entry());
//
//        // Assert
//        verify(context).incRound();
//    }
//
//    @Test
//    @DisplayName("entry_WhenRoundIsBelowTen_DrawsExpectedNumberOfCards")
//    void entry_WhenRoundIsBelowTen_DrawsExpectedNumberOfCards() {
//        // Arrange
//        stubEntryForNextRound(FIRST_ERA, FIRST_ERA);
//
//        // Act
//        assertDoesNotThrow(() -> resolutionState.entry());
//
//        // Assert
//        verify(tribeDeck).draw(DRAW_AMOUNT);
//    }
//
//    @Test
//    @DisplayName("entry_WhenRoundIsBelowTen_UpdatesRows")
//    void entry_WhenRoundIsBelowTen_UpdatesRows() {
//        // Arrange
//        stubEntryForNextRound(FIRST_ERA, FIRST_ERA);
//        InOrder inOrder = inOrder(lowerRow, upperRow);
//
//        // Act
//        assertDoesNotThrow(() -> resolutionState.entry());
//
//        // Assert
//        inOrder.verify(lowerRow).clearLowerRowTribeCards();
//        inOrder.verify(upperRow).shiftRow(lowerRow);
//        inOrder.verify(upperRow).refill(any(ArrayList.class));
//    }
//
//    @Test
//    @DisplayName("entry_WhenEraDoesNotChange_DoesNotRefreshBuildings")
//    void entry_WhenEraDoesNotChange_DoesNotRefreshBuildings() {
//        // Arrange
//        stubEntryForNextRound(FIRST_ERA, FIRST_ERA);
//
//        // Act
//        assertDoesNotThrow(() -> resolutionState.entry());
//
//        // Assert
//        verify(context, never()).setCurrentEra(any(Era.class));
//        verify(context, never()).getBuildingDeck();
//    }
//
//    @Test
//    @DisplayName("entry_WhenEraChanges_RefreshesBuildingsForNewEra")
//    void entry_WhenEraChanges_RefreshesBuildingsForNewEra() {
//        // Arrange
//        stubEntryForNextRound(FIRST_ERA, SECOND_ERA);
//
//        ArrayList<BuildingInterface> newBuildings = new ArrayList<>();
//
//        when(context.getBuildingDeck()).thenReturn(buildingDeck);
//        when(buildingDeck.revealEra(SECOND_ERA)).thenReturn(newBuildings);
//
//        // Act
//        assertDoesNotThrow(() -> resolutionState.entry());
//
//        // Assert
//        verify(context).setCurrentEra(SECOND_ERA);
//        verify(lowerRow).clearLowerRowBuildings();
//        verify(upperRow).shiftBuildings(lowerRow);
//        verify(buildingDeck).revealEra(SECOND_ERA);
//        verify(upperRow).refillBuildings(newBuildings);
//    }
//
//    @Test
//    @DisplayName("entry_WhenRoundEnds_CallsOnEndRoundForEveryBuilding")
//    void entry_WhenRoundEnds_CallsOnEndRoundForEveryBuilding() {
//        // Arrange
//        stubEntryForNextRound(FIRST_ERA, FIRST_ERA);
//
//        // Act
//        assertDoesNotThrow(() -> resolutionState.entry());
//
//        // Assert
//        verify(building).onEndRound(player);
//    }
//
//    @Test
//    @DisplayName("entry_WhenRoundEnds_ReadsAllRowsDataForRowsUpdatedEvent")
//    void entry_WhenRoundEnds_ReadsAllRowsDataForRowsUpdatedEvent() {
//        // Arrange
//        stubEntryForNextRound(FIRST_ERA, FIRST_ERA);
//
//        // Act
//        assertDoesNotThrow(() -> resolutionState.entry());
//
//        // Assert – upper row
//        verify(upperRow).getCharacterCards();
//        verify(upperRow).getEventCardIds();
//        verify(upperRow).getSustenanceCardIds();
//        verify(upperRow).getBuildingCardIds();
//
//        // Assert – lower row
//        verify(lowerRow).getCharacterCards();
//        verify(lowerRow).getEventCardIds();
//        verify(lowerRow).getSustenanceCardIds();
//        verify(lowerRow).getBuildingCardIds();
//    }
//
//    @Test
//    @DisplayName("entry_WhenRoundEnds_NotifiesObserversWithRowsUpdatedEvent")
//    void entry_WhenRoundEnds_NotifiesObserversWithRowsUpdatedEvent() {
//        // Arrange
//        stubEntryForNextRound(FIRST_ERA, FIRST_ERA);
//
//        // Act
//        assertDoesNotThrow(() -> resolutionState.entry());
//
//        // Assert
//        verify(context).notifyObservers(
//                argThat(event -> event instanceof RowsUpdatedEvent)
//        );
//    }
//
//    @Test
//    @DisplayName("entry_WhenRoundEnds_TransitionsToPlaceTotemState")
//    void entry_WhenRoundEnds_TransitionsToPlaceTotemState() {
//        // Arrange
//        stubEntryForNextRound(FIRST_ERA, FIRST_ERA);
//
//        // Act
//        assertDoesNotThrow(() -> resolutionState.entry());
//
//        // Assert
//        assertDoesNotThrow(() ->
//                verify(context).changeState(any(PlaceTotemState.class))
//        );
//    }
//
//    // ========================================================= resolveEvents
//
//    @Test
//    @DisplayName("resolveEvents_WhenRegularAndSustenanceEventsExist_ResolvesRegularFirst")
//    void resolveEvents_WhenRegularAndSustenanceEventsExist_ResolvesRegularFirst() {
//        // Arrange
//        EventInterface regularEvent = mock(EventInterface.class);
//        EventInterface sustenanceEvent = mock(EventInterface.class);
//
//        GameEventInterface regularResult = mock(GameEventInterface.class);
//        GameEventInterface sustenanceResult = mock(GameEventInterface.class);
//
//        when(context.getCurrentRound()).thenReturn(ROUND_BEFORE_LAST);
//        when(context.getCardRow(false)).thenReturn(lowerRow);
//        when(context.getCardRow(true)).thenReturn(upperRow);
//        when(context.getPlayers()).thenReturn(players);
//
//        when(lowerRow.getEventRow())
//                .thenReturn(new ArrayList<>(List.of(regularEvent)));
//
//        when(lowerRow.getSustenanceRow())
//                .thenReturn(new ArrayList<>(List.of(sustenanceEvent)));
//
//        when(regularEvent.resolveEvent(players)).thenReturn(regularResult);
//        when(sustenanceEvent.resolveEvent(players)).thenReturn(sustenanceResult);
//
//        InOrder inOrder = inOrder(regularEvent, sustenanceEvent, context);
//
//        // Act
//        resolutionState.resolveEvents();
//
//        // Assert
//        inOrder.verify(regularEvent).resolveEvent(players);
//        inOrder.verify(context).notifyObservers(regularResult);
//        inOrder.verify(sustenanceEvent).resolveEvent(players);
//        inOrder.verify(context).notifyObservers(sustenanceResult);
//    }
//
//    @Test
//    @DisplayName("resolveEvents_WhenEventsHaveDifferentEras_ResolvesEarlierEraFirst")
//    void resolveEvents_WhenEventsHaveDifferentEras_ResolvesEarlierEraFirst() {
//        // Arrange
//        EventInterface laterEvent = mock(EventInterface.class);
//        EventInterface earlierEvent = mock(EventInterface.class);
//
//        GameEventInterface laterResult = mock(GameEventInterface.class);
//        GameEventInterface earlierResult = mock(GameEventInterface.class);
//
//        when(context.getCurrentRound()).thenReturn(ROUND_BEFORE_LAST);
//        when(context.getCardRow(false)).thenReturn(lowerRow);
//        when(context.getCardRow(true)).thenReturn(upperRow);
//        when(context.getPlayers()).thenReturn(players);
//
//        when(lowerRow.getEventRow())
//                .thenReturn(new ArrayList<>(List.of(laterEvent, earlierEvent)));
//
//        when(lowerRow.getSustenanceRow()).thenReturn(new ArrayList<>());
//
//        when(laterEvent.getEra()).thenReturn(SECOND_ERA);
//        when(earlierEvent.getEra()).thenReturn(FIRST_ERA);
//
//        when(laterEvent.resolveEvent(players)).thenReturn(laterResult);
//        when(earlierEvent.resolveEvent(players)).thenReturn(earlierResult);
//
//        InOrder inOrder = inOrder(earlierEvent, laterEvent);
//
//        // Act
//        resolutionState.resolveEvents();
//
//        // Assert
//        inOrder.verify(earlierEvent).resolveEvent(players);
//        inOrder.verify(laterEvent).resolveEvent(players);
//    }
//
//    @Test
//    @DisplayName("resolveEvents_WhenTenthRound_AlsoResolvesEventsFromUpperRow")
//    void resolveEvents_WhenTenthRound_AlsoResolvesEventsFromUpperRow() {
//        // Arrange
//        EventInterface lowerEvent = mock(EventInterface.class);
//        EventInterface upperEvent = mock(EventInterface.class);
//
//        GameEventInterface lowerResult = mock(GameEventInterface.class);
//        GameEventInterface upperResult = mock(GameEventInterface.class);
//
//        when(context.getCurrentRound()).thenReturn(LAST_ROUND);
//        when(context.getCardRow(false)).thenReturn(lowerRow);
//        when(context.getCardRow(true)).thenReturn(upperRow);
//        when(context.getPlayers()).thenReturn(players);
//
//        when(lowerRow.getEventRow())
//                .thenReturn(new ArrayList<>(List.of(lowerEvent)));
//        when(lowerRow.getSustenanceRow()).thenReturn(new ArrayList<>());
//
//        when(upperRow.getEventRow())
//                .thenReturn(new ArrayList<>(List.of(upperEvent)));
//        when(upperRow.getSustenanceRow()).thenReturn(new ArrayList<>());
//
//        when(lowerEvent.getEra()).thenReturn(FIRST_ERA);
//        when(upperEvent.getEra()).thenReturn(SECOND_ERA);
//
//        when(lowerEvent.resolveEvent(players)).thenReturn(lowerResult);
//        when(upperEvent.resolveEvent(players)).thenReturn(upperResult);
//
//        // Act
//        resolutionState.resolveEvents();
//
//        // Assert
//        verify(lowerEvent).resolveEvent(players);
//        verify(upperEvent).resolveEvent(players);
//
//        verify(context).notifyObservers(lowerResult);
//        verify(context).notifyObservers(upperResult);
//    }
//
//    // ============================================================ updateRows
//
//    @Test
//    @DisplayName("updateRows_WhenCalled_ClearsLowerShiftsUpperAndRefillsUpper")
//    void updateRows_WhenCalled_ClearsLowerShiftsUpperAndRefillsUpper() {
//        // Arrange
//        ArrayList<TribeCardInterface> newUpperRow = new ArrayList<>();
//
//        when(context.getCardRow(false)).thenReturn(lowerRow);
//        when(context.getCardRow(true)).thenReturn(upperRow);
//
//        InOrder inOrder = inOrder(lowerRow, upperRow);
//
//        // Act
//        resolutionState.updateRows(newUpperRow);
//
//        // Assert
//        inOrder.verify(lowerRow).clearLowerRowTribeCards();
//        inOrder.verify(upperRow).shiftRow(lowerRow);
//        inOrder.verify(upperRow).refill(newUpperRow);
//    }
//
//    // =========================================================== startNewEra
//
//    @Test
//    @DisplayName("startNewEra_WhenCalled_UpdatesEraAndRefreshesBuildings")
//    void startNewEra_WhenCalled_UpdatesEraAndRefreshesBuildings() {
//        // Arrange
//        ArrayList<BuildingInterface> newBuildings = new ArrayList<>();
//
//        when(context.getCardRow(false)).thenReturn(lowerRow);
//        when(context.getCardRow(true)).thenReturn(upperRow);
//
//        when(context.getBuildingDeck()).thenReturn(buildingDeck);
//        when(context.getCurrentEra()).thenReturn(SECOND_ERA);
//
//        when(buildingDeck.revealEra(SECOND_ERA)).thenReturn(newBuildings);
//
//        InOrder inOrder = inOrder(context, lowerRow, upperRow, buildingDeck);
//
//        // Act
//        resolutionState.startNewEra(SECOND_ERA);
//
//        // Assert
//        inOrder.verify(context).setCurrentEra(SECOND_ERA);
//        inOrder.verify(lowerRow).clearLowerRowBuildings();
//        inOrder.verify(upperRow).shiftBuildings(lowerRow);
//        inOrder.verify(context).getBuildingDeck();
//        inOrder.verify(buildingDeck).revealEra(SECOND_ERA);
//        inOrder.verify(upperRow).refillBuildings(newBuildings);
//    }
//
//    // =============================================================== exit
//
//    @Test
//    @DisplayName("exit_WhenCalled_DoesNotThrowException")
//    void exit_WhenCalled_DoesNotThrowException() {
//        assertDoesNotThrow(() -> resolutionState.exit());
//    }
//
//    // ====================================================== setup helpers
//
//    /**
//     * Round 9: resolveEvents() legge solo le liste event e sustenance
//     * della lower row, anche se ottiene entrambi gli oggetti riga dal context.
//     */
//    private void stubLowerRowWithNoEvents() {
//        when(lowerRow.getEventRow()).thenReturn(new ArrayList<>());
//        when(lowerRow.getSustenanceRow()).thenReturn(new ArrayList<>());
//    }
//
//    /**
//     * Round 10: resolveEvents() legge anche event e sustenance della upper row.
//     */
//    private void stubTenthRoundWithNoEvents() {
//        when(context.getCurrentRound()).thenReturn(LAST_ROUND);
//
//        when(context.getCardRow(false)).thenReturn(lowerRow);
//        when(context.getCardRow(true)).thenReturn(upperRow);
//
//        when(lowerRow.getEventRow()).thenReturn(new ArrayList<>());
//        when(lowerRow.getSustenanceRow()).thenReturn(new ArrayList<>());
//
//        when(upperRow.getEventRow()).thenReturn(new ArrayList<>());
//        when(upperRow.getSustenanceRow()).thenReturn(new ArrayList<>());
//    }
//
//    private void stubPlayerWithOneBuilding() {
//        when(context.getPlayers()).thenReturn(players);
//        when(player.getTribe()).thenReturn(tribe);
//
//        when(tribe.getBuildings())
//                .thenReturn(new ArrayList<>(List.of(building)));
//    }
//
//    /**
//     * Configurazione comune a tutti i test entry() con round 9.
//     * Tutti gli stub qui presenti vengono effettivamente usati.
//     */
//    private void stubEntryForNextRound(Era currentEra, Era newEra) {
//        ArrayList<TribeCardInterface> newUpperRow =
//                new ArrayList<>(List.of(drawnCard));
//
//        when(context.getCurrentRound()).thenReturn(ROUND_BEFORE_LAST);
//        when(context.getNumPlayers()).thenReturn(NUM_PLAYERS);
//
//        when(context.getCardRow(false)).thenReturn(lowerRow);
//        when(context.getCardRow(true)).thenReturn(upperRow);
//
//        stubLowerRowWithNoEvents();
//
//        /*
//         * 1a chiamata: confronto if (newEra != currentEra)
//         * 2a chiamata: startNewEra(), solo se cambia era
//         * chiamate successive: costruzione RowsUpdatedEvent
//         */
//        when(context.getCurrentEra()).thenReturn(currentEra, newEra);
//
//        when(context.getTribeDeck()).thenReturn(tribeDeck);
//        when(tribeDeck.draw(DRAW_AMOUNT)).thenReturn(newUpperRow);
//
//        when(drawnCard.getEra()).thenReturn(newEra);
//
//        stubPlayerWithOneBuilding();
//    }
//}