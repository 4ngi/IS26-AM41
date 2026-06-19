package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Pickable;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Game.Events.CardPickedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EndOfTurnEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.FoodBonusPickedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.TurnChangedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link PickCardState}.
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
 *   <li>Private methods are tested through public API only</li>
 *   <li>No I/O or network calls → tests are fast</li>
 *   <li>No magic strings or numbers: all literal values are named constants</li>
 * </ol>
 */
@ExtendWith(MockitoExtension.class)
class PickCardStateTest {

    // ================================================================== mocks

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private Game context;

    @Mock private CardRowInterface       row;
    @Mock private OfferTileInterface     offerTile;
    @Mock private TurnOrderSlotInterface slot;
    @Mock private Pickable               card;
    @Mock private BuildingInterface      buildingA;
    @Mock private BuildingInterface      buildingB;

    // ================================================================== SUT

    private PickCardState pickCardState;

    // ================================================================== named constants

    private static final String NICKNAME_ALICE = "Alice";
    private static final String NICKNAME_BOB   = "Bob";

    private static final int NUM_PLAYERS_ONE = 1;
    private static final int NUM_PLAYERS_TWO = 2;

    private static final int CARD_ID  = 10;
    private static final char TILE_ID  = 'C';
    private static final int SLOT_POS = 1;

    private static final int REMAINING_PICKS_ZERO = 0;
    private static final int REMAINING_PICKS_ONE  = 1;

    private static final int FOOD_ZERO   = 0;
    private static final int FOOD_TWO    = 2;
    private static final int FOOD_THREE  = 3;
    private static final int FOOD_FIVE   = 5;
    private static final int PP_ZERO     = 0;
    private static final int PP_TWO      = 2;
    private static final int PP_FIVE     = 5;

    private static final int HAM_POSITIVE = 2;
    private static final int HAM_NEGATIVE = -1;
    private static final int PP_NEGATIVE  = -1;

    // ================================================================== setup helpers

    @BeforeEach
    void setUp() {
        pickCardState = new PickCardState(context);
    }

    private PlayerInterface createPlayer() {
        return mock(PlayerInterface.class, Answers.RETURNS_DEEP_STUBS);
    }

    private ArrayList<PlayerInterface> createPlayersOrder(int count) {
        ArrayList<PlayerInterface> players = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            players.add(createPlayer());
        }
        return players;
    }

    private void stubContextCurrentPlayer(PlayerInterface player, String nickname) {
        when(context.getCurrentPlayer()).thenReturn(player);
        when(player.getNickname()).thenReturn(nickname);
    }

    private void stubEntryWithoutFoodBonus(ArrayList<PlayerInterface> playersOrder,
                                           PlayerInterface currentPlayer) {
        OfferTileInterface firstTile = mock(OfferTileInterface.class);

        when(context.getOfferTrack().getOrder()).thenReturn(playersOrder);
        when(context.getOfferTrack().getTilesInOrder()).thenReturn(new LinkedList<>(List.of(firstTile)));
        when(firstTile.isBusy()).thenReturn(false);
        stubContextCurrentPlayer(currentPlayer, NICKNAME_ALICE);
    }

    private void stubEntryWithFirstTileFoodBonus(PlayerInterface bonusPlayer,
                                                 PlayerInterface nextPlayer) throws GameException {
        LinkedList<OfferTileInterface> tiles = new LinkedList<>(List.of(offerTile));

        when(context.getOfferTrack().getOrder()).thenReturn(new ArrayList<>(List.of(bonusPlayer, nextPlayer)));
        when(context.getOfferTrack().getTilesInOrder()).thenReturn(tiles);
        when(context.getOfferTrack().getTileByPlayer(bonusPlayer)).thenReturn(offerTile);

        when(offerTile.isBusy()).thenReturn(true);
        when(offerTile.isHam()).thenReturn(true);
        when(offerTile.getPlayer()).thenReturn(bonusPlayer);
        when(offerTile.getId()).thenReturn(TILE_ID);

        when(context.getTurnOrderTile().setInFirstFreeSlot(bonusPlayer)).thenReturn(slot);
        when(context.getTurnOrderTile().getSlotByPlayer(bonusPlayer)).thenReturn(slot);

        when(slot.getHam()).thenReturn(HAM_POSITIVE);
        when(slot.getPosition()).thenReturn(SLOT_POS);

        when(bonusPlayer.getFood()).thenReturn(FOOD_ZERO).thenReturn(FOOD_FIVE).thenReturn(FOOD_FIVE);
        when(bonusPlayer.getPP()).thenReturn(PP_ZERO).thenReturn(PP_ZERO).thenReturn(PP_ZERO);
        when(bonusPlayer.getNickname()).thenReturn(NICKNAME_ALICE);

        stubContextCurrentPlayer(nextPlayer, NICKNAME_BOB);
    }

    private void stubValidPick(PlayerInterface player, boolean upperRow) throws PickCardException {
        when(context.getOfferTrack().getTileByPlayer(player)).thenReturn(offerTile);
        when(row.isUpperRow()).thenReturn(upperRow);
        when(offerTile.getRemainingPicks(upperRow)).thenReturn(REMAINING_PICKS_ONE);
        when(offerTile.getRemainingPicks(true)).thenReturn(REMAINING_PICKS_ONE);
        when(offerTile.getRemainingPicks(false)).thenReturn(REMAINING_PICKS_ONE);
        when(card.getId()).thenReturn(CARD_ID);
        when(player.getNickname()).thenReturn(NICKNAME_ALICE);
        when(player.getTribe().getBuildings()).thenReturn(new ArrayList<>());
    }

    private void stubValidCompletedPick(PlayerInterface player, PlayerInterface nextPlayer)
            throws GameException {
        stubValidPick(player, true);

        when(offerTile.isDone()).thenReturn(true);
        when(offerTile.getId()).thenReturn(TILE_ID);

        when(context.getTurnOrderTile().setInFirstFreeSlot(player)).thenReturn(slot);
        when(context.getTurnOrderTile().getSlotByPlayer(player)).thenReturn(slot);
        when(slot.getHam()).thenReturn(HAM_POSITIVE);
        when(slot.getPosition()).thenReturn(SLOT_POS);

        when(player.getFood()).thenReturn(FOOD_TWO).thenReturn(FOOD_FIVE).thenReturn(FOOD_FIVE);
        when(player.getPP()).thenReturn(PP_TWO).thenReturn(PP_TWO).thenReturn(PP_TWO);

        when(context.getNumPlayers()).thenReturn(NUM_PLAYERS_TWO);
        when(context.getPlayerWithExtraPick()).thenReturn(Optional.empty());

        stubContextCurrentPlayer(nextPlayer, NICKNAME_BOB);
    }

    private void stubEndTurn(PlayerInterface player, int playerFood, int slotHam, int slotPP)
            throws GameException {
        when(context.getOfferTrack().getTileByPlayer(player)).thenReturn(offerTile);
        when(context.getTurnOrderTile().setInFirstFreeSlot(player)).thenReturn(slot);
        when(slot.getHam()).thenReturn(slotHam);
        when(slot.getPP()).thenReturn(slotPP);
        when(player.getFood()).thenReturn(playerFood);
    }

    // ================================================================== entry

    @Test
    @DisplayName("entry_WhenCalled_InitializesPlayersOrder")
    void entry_WhenCalled_InitializesPlayersOrder() throws GameException {
        // Arrange
        PlayerInterface currentPlayer = createPlayer();
        ArrayList<PlayerInterface> playersOrder = createPlayersOrder(NUM_PLAYERS_TWO);
        stubEntryWithoutFoodBonus(playersOrder, currentPlayer);

        // Act
        pickCardState.entry();

        // Assert
        verify(context).setPlayersOrder(playersOrder);
    }

    @Test
    @DisplayName("entry_WhenFirstTileIsBusyButNotHam_DoesNotGrantFoodBonus")
    void entry_WhenFirstTileIsBusyButNotHam_DoesNotGrantFoodBonus()
            throws GameException {

        // Arrange
        PlayerInterface currentPlayer = createPlayer();
        ArrayList<PlayerInterface> playersOrder =
                createPlayersOrder(NUM_PLAYERS_TWO);

        OfferTileInterface firstTile = mock(OfferTileInterface.class);

        when(context.getOfferTrack().getOrder()).thenReturn(playersOrder);
        when(context.getOfferTrack().getTilesInOrder())
                .thenReturn(new LinkedList<>(List.of(firstTile)));

        when(firstTile.isBusy()).thenReturn(true);
        when(firstTile.isHam()).thenReturn(false);

        stubContextCurrentPlayer(currentPlayer, NICKNAME_ALICE);

        // Act
        pickCardState.entry();

        // Assert
        verify(firstTile).isBusy();
        verify(firstTile).isHam();

        verify(firstTile, never()).getPlayer();
        verify(currentPlayer, never()).addFood(anyInt());
    }

    @Test
    @DisplayName("entry_WhenCalled_InitializesOfferTrackPicks")
    void entry_WhenCalled_InitializesOfferTrackPicks() throws GameException {
        // Arrange
        PlayerInterface currentPlayer = createPlayer();
        ArrayList<PlayerInterface> playersOrder = createPlayersOrder(NUM_PLAYERS_TWO);
        stubEntryWithoutFoodBonus(playersOrder, currentPlayer);

        // Act
        pickCardState.entry();

        // Assert
        verify(context.getOfferTrack()).initPicks();
    }

    @Test
    @DisplayName("entry_WhenFirstTileIsNotHam_DoesNotGrantFoodBonus")
    void entry_WhenFirstTileIsNotHam_DoesNotGrantFoodBonus() throws GameException {
        // Arrange
        PlayerInterface currentPlayer = createPlayer();
        ArrayList<PlayerInterface> playersOrder = createPlayersOrder(NUM_PLAYERS_TWO);
        stubEntryWithoutFoodBonus(playersOrder, currentPlayer);

        // Act
        pickCardState.entry();

        // Assert
        verify(currentPlayer, never()).addFood(anyInt());
    }

    @Test
    @DisplayName("entry_WhenFirstTileIsHamAndBusy_GrantsFoodBonus")
    void entry_WhenFirstTileIsHamAndBusy_GrantsFoodBonus() throws GameException {
        // Arrange
        PlayerInterface bonusPlayer = createPlayer();
        PlayerInterface nextPlayer = createPlayer();
        stubEntryWithFirstTileFoodBonus(bonusPlayer, nextPlayer);

        // Act
        pickCardState.entry();

        // Assert
        verify(bonusPlayer).addFood(FOOD_THREE);
    }

    @Test
    @DisplayName("entry_WhenFirstTileIsHamAndBusy_NotifiesFoodBonusPickedEvent")
    void entry_WhenFirstTileIsHamAndBusy_NotifiesFoodBonusPickedEvent() throws GameException {
        // Arrange
        PlayerInterface bonusPlayer = createPlayer();
        PlayerInterface nextPlayer = createPlayer();
        stubEntryWithFirstTileFoodBonus(bonusPlayer, nextPlayer);

        // Act
        pickCardState.entry();

        // Assert
        verify(context).notifyObservers(any(FoodBonusPickedEvent.class));
    }

    @Test
    @DisplayName("entry_WhenCalled_NotifiesCurrentPlayerToPickCard")
    void entry_WhenCalled_NotifiesCurrentPlayerToPickCard() throws GameException {
        // Arrange
        PlayerInterface currentPlayer = createPlayer();
        ArrayList<PlayerInterface> playersOrder = createPlayersOrder(NUM_PLAYERS_TWO);
        stubEntryWithoutFoodBonus(playersOrder, currentPlayer);

        ArgumentCaptor<TurnChangedEvent> eventCaptor =
                ArgumentCaptor.forClass(TurnChangedEvent.class);

        // Act
        pickCardState.entry();

        // Assert
        verify(context).notifyObservers(eventCaptor.capture());
        assertNotNull(eventCaptor.getValue());
    }

    // ================================================================== managePickCard → validation

    @Test
    @DisplayName("managePickCard_WhenNoRemainingUpperPicks_ThrowsPickCardException")
    void managePickCard_WhenNoRemainingUpperPicks_ThrowsPickCardException() {
        // Arrange
        PlayerInterface player = createPlayer();
        when(context.getOfferTrack().getTileByPlayer(player)).thenReturn(offerTile);
        when(row.isUpperRow()).thenReturn(true);
        when(offerTile.getRemainingPicks(true)).thenReturn(REMAINING_PICKS_ZERO);

        // Act & Assert
        assertThrows(PickCardException.class,
                () -> pickCardState.managePickCard(player, card, row));
    }

    @Test
    @DisplayName("managePickCard_WhenNoRemainingLowerPicks_ThrowsPickCardException")
    void managePickCard_WhenNoRemainingLowerPicks_ThrowsPickCardException() {
        // Arrange
        PlayerInterface player = createPlayer();
        when(context.getOfferTrack().getTileByPlayer(player)).thenReturn(offerTile);
        when(row.isUpperRow()).thenReturn(false);
        when(offerTile.getRemainingPicks(false)).thenReturn(REMAINING_PICKS_ZERO);

        // Act & Assert
        assertThrows(PickCardException.class,
                () -> pickCardState.managePickCard(player, card, row));
    }

    // ================================================================== managePickCard → executePick

    @Test
    @DisplayName("managePickCard_WhenValid_AddsCardToPlayersTribe")
    void managePickCard_WhenValid_AddsCardToPlayersTribe() throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();
        stubValidPick(player, true);
        when(offerTile.isDone()).thenReturn(false);

        // Act
        pickCardState.managePickCard(player, card, row);

        // Assert
        verify(card).addToTribe(player);
    }

    @Test
    @DisplayName("managePickCard_WhenValid_RemovesCardFromRow")
    void managePickCard_WhenValid_RemovesCardFromRow() throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();
        stubValidPick(player, true);
        when(offerTile.isDone()).thenReturn(false);

        // Act
        pickCardState.managePickCard(player, card, row);

        // Assert
        verify(card).removeFromRow(row);
    }

    @Test
    @DisplayName("managePickCard_WhenValid_RegistersPickOnOfferTile")
    void managePickCard_WhenValid_RegistersPickOnOfferTile() throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();
        stubValidPick(player, true);
        when(offerTile.isDone()).thenReturn(false);

        // Act
        pickCardState.managePickCard(player, card, row);

        // Assert
        verify(offerTile).registerPick(true);
    }

    @Test
    @DisplayName("managePickCard_WhenValid_ActivatesAllBuildings")
    void managePickCard_WhenValid_ActivatesAllBuildings() throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();
        stubValidPick(player, true);
        when(player.getTribe().getBuildings())
                .thenReturn(new ArrayList<>(List.of(buildingA, buildingB)));
        when(offerTile.isDone()).thenReturn(false);

        // Act
        pickCardState.managePickCard(player, card, row);

        // Assert
        verify(buildingA).onCardAdded(player);
        verify(buildingB).onCardAdded(player);
    }

    @Test
    @DisplayName("managePickCard_WhenRowBecomesEmpty_ClearsRemainingPicks")
    void managePickCard_WhenRowBecomesEmpty_ClearsRemainingPicks() throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();
        stubValidPick(player, true);
        when(row.isEmpty()).thenReturn(true);
        when(offerTile.isDone()).thenReturn(false);

        // Act
        pickCardState.managePickCard(player, card, row);

        // Assert
        verify(context.getOfferTrack()).clearRemainingPicks(true);
    }

    @Test
    @DisplayName("managePickCard_WhenRowNotEmpty_DoesNotClearRemainingPicks")
    void managePickCard_WhenRowNotEmpty_DoesNotClearRemainingPicks() throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();
        stubValidPick(player, true);
        when(row.isEmpty()).thenReturn(false);
        when(offerTile.isDone()).thenReturn(false);

        // Act
        pickCardState.managePickCard(player, card, row);

        // Assert
        verify(context.getOfferTrack(), never()).clearRemainingPicks(anyBoolean());
    }

    // ================================================================== managePickCard → notification

    @Test
    @DisplayName("managePickCard_WhenValid_NotifiesCardPickedEvent")
    void managePickCard_WhenValid_NotifiesCardPickedEvent() throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();
        stubValidPick(player, true);
        when(offerTile.isDone()).thenReturn(false);

        // Act
        pickCardState.managePickCard(player, card, row);

        // Assert
        verify(context).notifyObservers(any(CardPickedEvent.class));
    }

    // ================================================================== managePickCard → end turn

    @Test
    @DisplayName("managePickCard_WhenOfferTileNotDone_DoesNotEndTurn")
    void managePickCard_WhenOfferTileNotDone_DoesNotEndTurn() throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();
        stubValidPick(player, true);
        when(offerTile.isDone()).thenReturn(false);

        // Act
        pickCardState.managePickCard(player, card, row);

        // Assert
        verify(offerTile, never()).clearOfferTile();
    }

    @Test
    @DisplayName("managePickCard_WhenOfferTileDone_MovesTotemBackToTurnOrder")
    void managePickCard_WhenOfferTileDone_MovesTotemBackToTurnOrder() throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();
        PlayerInterface nextPlayer = createPlayer();
        stubValidCompletedPick(player, nextPlayer);

        // Act
        pickCardState.managePickCard(player, card, row);

        // Assert
        verify(offerTile).clearOfferTile();
        verify(context.getTurnOrderTile()).setInFirstFreeSlot(player);
        verify(player.getTribe()).setCurrentSlot(slot);
    }

    @Test
    @DisplayName("managePickCard_WhenOfferTileDone_NotifiesEndOfTurn")
    void managePickCard_WhenOfferTileDone_NotifiesEndOfTurn() throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();
        PlayerInterface nextPlayer = createPlayer();
        stubValidCompletedPick(player, nextPlayer);

        // Act
        pickCardState.managePickCard(player, card, row);

        // Assert
        verify(context).notifyObservers(any(EndOfTurnEvent.class));
    }

    @Test
    @DisplayName("managePickCard_WhenOfferTileDoneAndNotLastPlayer_ChangesCurrentPlayer")
    void managePickCard_WhenOfferTileDoneAndNotLastPlayer_ChangesCurrentPlayer() throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();
        PlayerInterface nextPlayer = createPlayer();
        stubValidCompletedPick(player, nextPlayer);

        // Act
        pickCardState.managePickCard(player, card, row);

        // Assert
        verify(context).setCurrentPlayer(1);
    }

    @Test
    @DisplayName("managePickCard_WhenOfferTileDoneAndNotLastPlayer_NotifiesTurnChangedEvent")
    void managePickCard_WhenOfferTileDoneAndNotLastPlayer_NotifiesTurnChangedEvent()
            throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();
        PlayerInterface nextPlayer = createPlayer();
        stubValidCompletedPick(player, nextPlayer);

        // Act
        pickCardState.managePickCard(player, card, row);

        // Assert
        verify(context).notifyObservers(any(TurnChangedEvent.class));
    }

    // ================================================================== endTurnOf

    @Test
    @DisplayName("endTurnOf_WhenSlotHasPositiveHam_AddsFood")
    void endTurnOf_WhenSlotHasPositiveHam_AddsFood() throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();

        when(context.getOfferTrack().getTileByPlayer(player)).thenReturn(offerTile);
        when(context.getTurnOrderTile().setInFirstFreeSlot(player)).thenReturn(slot);
        when(slot.getHam()).thenReturn(HAM_POSITIVE);

        // Act
        pickCardState.endTurnOf(player);

        // Assert
        verify(player).addFood(HAM_POSITIVE);
    }

    @Test
    @DisplayName("endTurnOf_WhenPlayerHasFoodAndSlotHasNegativeHam_SubtractsFood")
    void endTurnOf_WhenPlayerHasFoodAndSlotHasNegativeHam_SubtractsFood() throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();

        when(context.getOfferTrack().getTileByPlayer(player)).thenReturn(offerTile);
        when(context.getTurnOrderTile().setInFirstFreeSlot(player)).thenReturn(slot);
        when(slot.getHam()).thenReturn(HAM_NEGATIVE);
        when(player.getFood()).thenReturn(FOOD_TWO);

        // Act
        pickCardState.endTurnOf(player);

        // Assert
        verify(player).addFood(HAM_NEGATIVE);
    }

    @Test
    @DisplayName("endTurnOf_WhenPlayerHasNoFoodAndSlotHasNegativeHam_SubtractsPP")
    void endTurnOf_WhenPlayerHasNoFoodAndSlotHasNegativeHam_SubtractsPP() throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();
        stubEndTurn(player, FOOD_ZERO, HAM_NEGATIVE, PP_NEGATIVE);

        // Act
        pickCardState.endTurnOf(player);

        // Assert
        verify(player).addPP(PP_NEGATIVE);
    }

    @Test
    @DisplayName("endTurnOf_WhenCalled_ClearsOfferTile")
    void endTurnOf_WhenCalled_ClearsOfferTile() throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();

        when(context.getOfferTrack().getTileByPlayer(player)).thenReturn(offerTile);
        when(context.getTurnOrderTile().setInFirstFreeSlot(player)).thenReturn(slot);
        when(slot.getHam()).thenReturn(HAM_POSITIVE);

        // Act
        pickCardState.endTurnOf(player);

        // Assert
        verify(offerTile).clearOfferTile();
    }

    @Test
    @DisplayName("endTurnOf_WhenCalled_UpdatesPlayersCurrentSlot")
    void endTurnOf_WhenCalled_UpdatesPlayersCurrentSlot() throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();

        when(context.getOfferTrack().getTileByPlayer(player)).thenReturn(offerTile);
        when(context.getTurnOrderTile().setInFirstFreeSlot(player)).thenReturn(slot);
        when(slot.getHam()).thenReturn(HAM_POSITIVE);

        // Act
        pickCardState.endTurnOf(player);

        // Assert
        verify(player.getTribe()).setCurrentSlot(slot);
    }

    // ================================================================== state transition

    @Test
    @DisplayName("managePickCard_WhenLastPlayerWithoutExtraPick_TransitionsToResolutionState")
    void managePickCard_WhenLastPlayerWithoutExtraPick_TransitionsToResolutionState()
            throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();
        stubValidPick(player, true);

        when(offerTile.isDone()).thenReturn(true);
        when(offerTile.getId()).thenReturn(TILE_ID);

        when(context.getTurnOrderTile().setInFirstFreeSlot(player)).thenReturn(slot);
        when(context.getTurnOrderTile().getSlotByPlayer(player)).thenReturn(slot);
        when(slot.getHam()).thenReturn(HAM_POSITIVE);
        when(slot.getPosition()).thenReturn(SLOT_POS);

        when(player.getFood()).thenReturn(FOOD_TWO).thenReturn(FOOD_FIVE).thenReturn(FOOD_FIVE);
        when(player.getPP()).thenReturn(PP_TWO).thenReturn(PP_TWO).thenReturn(PP_TWO);

        when(context.getNumPlayers()).thenReturn(NUM_PLAYERS_ONE);
        when(context.getPlayerWithExtraPick()).thenReturn(Optional.empty());

        // Act
        pickCardState.managePickCard(player, card, row);

        // Assert
        verify(context).changeState(any(ResolutionState.class));
    }

    @Test
    @DisplayName("managePickCard_WhenLastPlayerWithExtraPick_TransitionsToExtraPickState")
    void managePickCard_WhenLastPlayerWithExtraPick_TransitionsToExtraPickState()
            throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();
        stubValidPick(player, true);

        when(offerTile.isDone()).thenReturn(true);
        when(offerTile.getId()).thenReturn(TILE_ID);

        when(context.getTurnOrderTile().setInFirstFreeSlot(player)).thenReturn(slot);
        when(context.getTurnOrderTile().getSlotByPlayer(player)).thenReturn(slot);
        when(slot.getHam()).thenReturn(HAM_POSITIVE);
        when(slot.getPosition()).thenReturn(SLOT_POS);

        when(player.getFood()).thenReturn(FOOD_TWO).thenReturn(FOOD_FIVE).thenReturn(FOOD_FIVE);
        when(player.getPP()).thenReturn(PP_TWO).thenReturn(PP_TWO).thenReturn(PP_TWO);

        when(context.getNumPlayers()).thenReturn(NUM_PLAYERS_ONE);
        when(context.getPlayerWithExtraPick()).thenReturn(Optional.of(player));

        // Act
        pickCardState.managePickCard(player, card, row);

        // Assert
        verify(context).changeState(any(ExtraPickState.class));
    }
}