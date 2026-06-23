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
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link PickCardState}.
 */
@ExtendWith(MockitoExtension.class)
class PickCardStateTest {

    // ================================================================== mocks

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private Game context;

    @Mock
    private CardRowInterface row;

    @Mock
    private OfferTileInterface offerTile;

    @Mock
    private TurnOrderSlotInterface slot;

    @Mock
    private Pickable card;

    @Mock
    private BuildingInterface buildingA;

    @Mock
    private BuildingInterface buildingB;

    // ================================================================== system under test

    private PickCardState pickCardState;

    // ================================================================== constants

    private static final String NICKNAME_ALICE = "Alice";
    private static final String NICKNAME_BOB = "Bob";

    private static final int CARD_ID = 10;
    private static final char TILE_ID = 'C';

    private static final int NUM_PLAYERS_ONE = 1;
    private static final int NUM_PLAYERS_TWO = 2;

    private static final int PICKS_AVAILABLE = 1;
    private static final int NO_PICKS = 0;

    private static final int FOOD_ZERO = 0;
    private static final int FOOD_TWO = 2;

    private static final int HAM_POSITIVE = 2;
    private static final int HAM_NEGATIVE = -1;
    private static final int PP_NEGATIVE = -1;

    private static final int SLOT_POSITION = 1;

    // ================================================================== setup

    /**
     * Creates a fresh {@link PickCardState} before each test execution.
     */
    @BeforeEach
    void setUp() {
        pickCardState = new PickCardState(context);
    }

    // ================================================================== helpers

    /**
     * Creates a player mock with deep stubbing enabled.
     *
     * @return a mocked player instance
     */
    private PlayerInterface createPlayer() {
        return mock(PlayerInterface.class, Answers.RETURNS_DEEP_STUBS);
    }

    /**
     * Configures the nickname returned by a player mock.
     *
     * @param player the player mock to configure
     * @param nickname the nickname returned by the mock
     */
    private void stubPlayerNickname(PlayerInterface player, String nickname) {
        when(player.getNickname()).thenReturn(nickname);
    }

    /**
     * Configures the current player with one available upper-row character pick.
     *
     * @param player the current player
     * @param playerTile the offer tile assigned to the player
     */
    private void stubCurrentPlayerWithAvailableUpperCharacter(PlayerInterface player,
                                                              OfferTileInterface playerTile) {
        when(context.getCurrentPlayer()).thenReturn(player);
        when(context.getOfferTrack().getTileByPlayer(player)).thenReturn(playerTile);

        when(playerTile.getRemainingPicks(true)).thenReturn(PICKS_AVAILABLE);
        when(playerTile.getRemainingPicks(false)).thenReturn(NO_PICKS);

        when(context.getCardRow(true).getCharacterRow().isEmpty()).thenReturn(false);
    }

    /**
     * Configures entry-phase dependencies when the first offer tile has no food bonus.
     *
     * @param playersOrder the order used for the picking phase
     * @param currentPlayer the player selected at phase entry
     */
    private void stubEntryWithoutFoodBonus(ArrayList<PlayerInterface> playersOrder,
                                           PlayerInterface currentPlayer) {
        OfferTileInterface firstTile = mock(OfferTileInterface.class);

        when(context.getOfferTrack().getOrder()).thenReturn(playersOrder);
        when(context.getOfferTrack().getTilesInOrder())
                .thenReturn(new LinkedList<>(List.of(firstTile)));

        when(firstTile.isBusy()).thenReturn(false);

        stubCurrentPlayerWithAvailableUpperCharacter(currentPlayer, offerTile);
        stubPlayerNickname(currentPlayer, NICKNAME_ALICE);
    }

    /**
     * Configures a valid pick from the upper row.
     *
     * @param player the player performing the pick
     * @param buildings the buildings activated after the pick
     */
    private void stubValidUpperPick(PlayerInterface player,
                                    ArrayList<BuildingInterface> buildings) {
        stubCurrentPlayerWithAvailableUpperCharacter(player, offerTile);
        stubPlayerNickname(player, NICKNAME_ALICE);

        when(row.isUpperRow()).thenReturn(true);
        when(card.getId()).thenReturn(CARD_ID);
        when(player.getTribe().getBuildings()).thenReturn(buildings);
    }

    /**
     * Configures the placement of a player's totem on the turn-order tile.
     *
     * @param player the player whose totem is placed
     * @throws GameException if the turn-order tile cannot be configured
     */
    private void stubTurnOrderPlacement(PlayerInterface player) throws GameException {
        when(context.getOfferTrack().getTileByPlayer(player)).thenReturn(offerTile);
        when(context.getTurnOrderTile().setInFirstFreeSlot(player)).thenReturn(slot);
    }

    /**
     * Configures a player who has no remaining valid picks and must end the turn.
     *
     * @param player the player to skip
     * @param playerTile the offer tile occupied by the player
     * @throws GameException if the turn completion dependencies cannot be configured
     */
    private void stubAutomaticSkipCompletion(PlayerInterface player,
                                             OfferTileInterface playerTile) throws GameException {
        when(context.getCurrentPlayer()).thenReturn(player);
        when(context.getOfferTrack().getTileByPlayer(player)).thenReturn(playerTile);

        when(playerTile.getRemainingPicks(true)).thenReturn(NO_PICKS);
        when(playerTile.getRemainingPicks(false)).thenReturn(NO_PICKS);

        when(context.getTurnOrderTile().setInFirstFreeSlot(player)).thenReturn(slot);
        when(context.getTurnOrderTile().getSlotByPlayer(player)).thenReturn(slot);

        when(slot.getHam()).thenReturn(HAM_POSITIVE);
        when(slot.getPosition()).thenReturn(SLOT_POSITION);

        when(context.getPlayerWithExtraPick()).thenReturn(Optional.empty());
        when(context.getNumPlayers()).thenReturn(NUM_PLAYERS_ONE);

        stubPlayerNickname(player, NICKNAME_ALICE);
    }

    /**
     * Configures a valid upper-row pick after which the player has no further actions.
     *
     * @param player the player performing the final pick
     * @throws GameException if end-of-turn dependencies cannot be configured
     */
    private void stubPickThatExhaustsAvailableActions(PlayerInterface player) throws GameException {
        when(context.getCurrentPlayer()).thenReturn(player);
        when(context.getOfferTrack().getTileByPlayer(player)).thenReturn(offerTile);

        when(row.isUpperRow()).thenReturn(true);
        when(card.getId()).thenReturn(CARD_ID);
        when(player.getTribe().getBuildings())
                .thenReturn(new ArrayList<>());

        when(offerTile.getRemainingPicks(true))
                .thenReturn(PICKS_AVAILABLE, PICKS_AVAILABLE, NO_PICKS);
        when(offerTile.getRemainingPicks(false)).thenReturn(NO_PICKS);

        when(context.getTurnOrderTile().setInFirstFreeSlot(player)).thenReturn(slot);
        when(context.getTurnOrderTile().getSlotByPlayer(player)).thenReturn(slot);

        when(slot.getHam()).thenReturn(HAM_POSITIVE);
        when(slot.getPosition()).thenReturn(SLOT_POSITION);

        when(context.getPlayerWithExtraPick()).thenReturn(Optional.empty());
        when(context.getNumPlayers()).thenReturn(NUM_PLAYERS_ONE);

        stubPlayerNickname(player, NICKNAME_ALICE);
    }

    /**
     * Configures the first occupied offer tile to grant its food bonus.
     *
     * @param bonusPlayer the player receiving the food bonus
     * @param nextPlayer the player selected after the bonus resolution
     * @throws GameException if bonus-resolution dependencies cannot be configured
     */
    private void stubFirstTileFoodBonus(PlayerInterface bonusPlayer,
                                        PlayerInterface nextPlayer) throws GameException {
        OfferTileInterface firstTile = mock(OfferTileInterface.class);
        OfferTileInterface nextPlayerTile = mock(OfferTileInterface.class);

        when(context.getOfferTrack().getOrder())
                .thenReturn(new ArrayList<>(List.of(bonusPlayer, nextPlayer)));

        when(context.getOfferTrack().getTilesInOrder())
                .thenReturn(new LinkedList<>(List.of(firstTile)));

        when(firstTile.isBusy()).thenReturn(true);
        when(firstTile.isHam()).thenReturn(true);
        when(firstTile.getPlayer()).thenReturn(bonusPlayer);
        when(firstTile.getId()).thenReturn(TILE_ID);

        when(context.getOfferTrack().getTileByPlayer(bonusPlayer))
                .thenReturn(firstTile);

        when(context.getTurnOrderTile().setInFirstFreeSlot(bonusPlayer))
                .thenReturn(slot);

        when(context.getTurnOrderTile().getSlotByPlayer(bonusPlayer))
                .thenReturn(slot);

        when(slot.getHam()).thenReturn(HAM_POSITIVE);
        when(slot.getPosition()).thenReturn(SLOT_POSITION);

        when(bonusPlayer.getFood()).thenReturn(FOOD_ZERO);
        when(bonusPlayer.getPP()).thenReturn(FOOD_ZERO);

        stubPlayerNickname(bonusPlayer, NICKNAME_ALICE);

        stubCurrentPlayerWithAvailableUpperCharacter(nextPlayer, nextPlayerTile);
        stubPlayerNickname(nextPlayer, NICKNAME_BOB);
    }

    // ================================================================== entry

    /** Verifies that entering the state initializes the player order from the offer track. */
    @Test
    @DisplayName("entry_WhenCalled_InitializesPlayersOrder")
    void entry_WhenCalled_InitializesPlayersOrder() throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();
        ArrayList<PlayerInterface> playersOrder =
                new ArrayList<>(List.of(player));

        stubEntryWithoutFoodBonus(playersOrder, player);

        // Act
        pickCardState.entry();

        // Assert
        verify(context).setPlayersOrder(playersOrder);
    }

    /** Verifies that entering the state initializes the available picks on the offer track. */
    @Test
    @DisplayName("entry_WhenCalled_InitializesOfferTrackPicks")
    void entry_WhenCalled_InitializesOfferTrackPicks() throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();
        ArrayList<PlayerInterface> playersOrder =
                new ArrayList<>(List.of(player));

        stubEntryWithoutFoodBonus(playersOrder, player);

        // Act
        pickCardState.entry();

        // Assert
        verify(context.getOfferTrack()).initPicks();
    }

    /** Verifies that entry notifies the current player when a valid pick is available. */
    @Test
    @DisplayName("entry_WhenCurrentPlayerCanPick_NotifiesTurnChangedEvent")
    void entry_WhenCurrentPlayerCanPick_NotifiesTurnChangedEvent()
            throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();
        ArrayList<PlayerInterface> playersOrder =
                new ArrayList<>(List.of(player));

        stubEntryWithoutFoodBonus(playersOrder, player);

        // Act
        pickCardState.entry();

        // Assert
        verify(context).notifyObservers(any(TurnChangedEvent.class));
    }

    /** Verifies that the first-tile food bonus is added to its occupying player. */
    @Test
    @DisplayName("entry_WhenFirstTileHasFoodBonus_AddsFoodToBonusPlayer")
    void entry_WhenFirstTileHasFoodBonus_AddsFoodToBonusPlayer()
            throws GameException {
        // Arrange
        PlayerInterface bonusPlayer = createPlayer();
        PlayerInterface nextPlayer = createPlayer();

        stubFirstTileFoodBonus(bonusPlayer, nextPlayer);

        // Act
        pickCardState.entry();

        // Assert
        verify(bonusPlayer).addFood(3);
    }

    /** Verifies that resolving the first-tile food bonus notifies observers. */
    @Test
    @DisplayName("entry_WhenFirstTileHasFoodBonus_NotifiesFoodBonusPickedEvent")
    void entry_WhenFirstTileHasFoodBonus_NotifiesFoodBonusPickedEvent()
            throws GameException {
        // Arrange
        PlayerInterface bonusPlayer = createPlayer();
        PlayerInterface nextPlayer = createPlayer();

        stubFirstTileFoodBonus(bonusPlayer, nextPlayer);

        // Act
        pickCardState.entry();

        // Assert
        verify(context).notifyObservers(any(FoodBonusPickedEvent.class));
    }

    // ================================================================== managePickCard validation

    /** Verifies that picking from an upper row without remaining picks is rejected. */
    @Test
    @DisplayName("managePickCard_WhenUpperRowHasNoPicks_ThrowsPickCardException")
    void managePickCard_WhenUpperRowHasNoPicks_ThrowsPickCardException() {
        // Arrange
        PlayerInterface player = createPlayer();

        when(context.getOfferTrack().getTileByPlayer(player)).thenReturn(offerTile);
        when(row.isUpperRow()).thenReturn(true);
        when(offerTile.getRemainingPicks(true)).thenReturn(NO_PICKS);

        // Act and Assert
        assertThrows(PickCardException.class,
                () -> pickCardState.managePickCard(player, card, row));
    }

    /** Verifies that picking from a lower row without remaining picks is rejected. */
    @Test
    @DisplayName("managePickCard_WhenLowerRowHasNoPicks_ThrowsPickCardException")
    void managePickCard_WhenLowerRowHasNoPicks_ThrowsPickCardException() {
        // Arrange
        PlayerInterface player = createPlayer();

        when(context.getOfferTrack().getTileByPlayer(player)).thenReturn(offerTile);
        when(row.isUpperRow()).thenReturn(false);
        when(offerTile.getRemainingPicks(false)).thenReturn(NO_PICKS);

        // Act and Assert
        assertThrows(PickCardException.class,
                () -> pickCardState.managePickCard(player, card, row));
    }

    // ================================================================== managePickCard execution

    /** Verifies that a valid pick adds the selected card to the player's tribe. */
    @Test
    @DisplayName("managePickCard_WhenValid_AddsCardToPlayersTribe")
    void managePickCard_WhenValid_AddsCardToPlayersTribe()
            throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();

        stubValidUpperPick(player, new ArrayList<>());
        // Act
        pickCardState.managePickCard(player, card, row);

        // Assert
        verify(card).addToTribe(player);
    }

    /** Verifies that a valid pick removes the selected card from its source row. */
    @Test
    @DisplayName("managePickCard_WhenValid_RemovesCardFromSourceRow")
    void managePickCard_WhenValid_RemovesCardFromSourceRow()
            throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();

        stubValidUpperPick(player, new ArrayList<>());
        // Act
        pickCardState.managePickCard(player, card, row);

        // Assert
        verify(card).removeFromRow(row);
    }

    /** Verifies that a valid pick is registered on the player's offer tile. */
    @Test
    @DisplayName("managePickCard_WhenValid_RegistersPickOnOfferTile")
    void managePickCard_WhenValid_RegistersPickOnOfferTile()
            throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();

        stubValidUpperPick(player, new ArrayList<>());
        // Act
        pickCardState.managePickCard(player, card, row);

        // Assert
        verify(offerTile).registerPick(true);
    }

    /** Verifies that a valid pick activates every building owned by the player. */
    @Test
    @DisplayName("managePickCard_WhenValid_ActivatesAllPlayerBuildings")
    void managePickCard_WhenValid_ActivatesAllPlayerBuildings()
            throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();

        stubValidUpperPick(
                player,
                new ArrayList<>(List.of(buildingA, buildingB))
        );

        // Act
        pickCardState.managePickCard(player, card, row);

        // Assert
        verify(buildingA).onCardAdded(player);
        verify(buildingB).onCardAdded(player);
    }

    /** Verifies that an emptied row becomes unavailable for subsequent picks. */
    @Test
    @DisplayName("managePickCard_WhenRowBecomesEmpty_ClearsRemainingRowPicks")
    void managePickCard_WhenRowBecomesEmpty_ClearsRemainingRowPicks()
            throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();

        stubValidUpperPick(player, new ArrayList<>());
        when(row.isEmpty()).thenReturn(true);

        // Act
        pickCardState.managePickCard(player, card, row);

        // Assert
        verify(context.getOfferTrack()).clearRemainingPicks(true);
    }

    /** Verifies that a valid pick notifies observers with a card-picked event. */
    @Test
    @DisplayName("managePickCard_WhenValid_NotifiesCardPickedEvent")
    void managePickCard_WhenValid_NotifiesCardPickedEvent()
            throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();

        stubValidUpperPick(player, new ArrayList<>());
        // Act
        pickCardState.managePickCard(player, card, row);

        // Assert
        verify(context).notifyObservers(any(CardPickedEvent.class));
    }

    /** Verifies that the turn ends when a pick leaves the player without valid actions. */
    @Test
    @DisplayName("managePickCard_WhenNoFurtherActionIsAvailable_EndsTurn")
    void managePickCard_WhenNoFurtherActionIsAvailable_EndsTurn()
            throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();

        stubPickThatExhaustsAvailableActions(player);

        // Act
        pickCardState.managePickCard(player, card, row);

        // Assert
        verify(offerTile).clearOfferTile();
    }

    // ================================================================== endTurnOf

    /** Verifies that a positive slot food value is added to the player. */
    @Test
    @DisplayName("endTurnOf_WhenSlotHasPositiveFood_AddsFood")
    void endTurnOf_WhenSlotHasPositiveFood_AddsFood()
            throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();

        stubTurnOrderPlacement(player);
        when(slot.getHam()).thenReturn(HAM_POSITIVE);

        // Act
        pickCardState.endTurnOf(player);

        // Assert
        verify(player).addFood(HAM_POSITIVE);
    }

    /** Verifies that negative slot food is subtracted when the player has food available. */
    @Test
    @DisplayName("endTurnOf_WhenSlotHasNegativeFoodAndPlayerHasFood_SubtractsFood")
    void endTurnOf_WhenSlotHasNegativeFoodAndPlayerHasFood_SubtractsFood()
            throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();

        stubTurnOrderPlacement(player);
        when(slot.getHam()).thenReturn(HAM_NEGATIVE);
        when(player.getFood()).thenReturn(FOOD_TWO);

        // Act
        pickCardState.endTurnOf(player);

        // Assert
        verify(player).addFood(HAM_NEGATIVE);
    }

    /** Verifies that negative slot food subtracts population points when food is unavailable. */
    @Test
    @DisplayName("endTurnOf_WhenSlotHasNegativeFoodAndPlayerHasNoFood_SubtractsPP")
    void endTurnOf_WhenSlotHasNegativeFoodAndPlayerHasNoFood_SubtractsPP()
            throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();

        stubTurnOrderPlacement(player);
        when(slot.getHam()).thenReturn(HAM_NEGATIVE);
        when(slot.getPP()).thenReturn(PP_NEGATIVE);
        when(player.getFood()).thenReturn(FOOD_ZERO);

        // Act
        pickCardState.endTurnOf(player);

        // Assert
        verify(player).addPP(PP_NEGATIVE);
    }

    /** Verifies that ending a turn updates the tribe's current turn-order slot. */
    @Test
    @DisplayName("endTurnOf_WhenCalled_UpdatesPlayersCurrentSlot")
    void endTurnOf_WhenCalled_UpdatesPlayersCurrentSlot()
            throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();

        stubTurnOrderPlacement(player);
        when(slot.getHam()).thenReturn(HAM_POSITIVE);

        // Act
        pickCardState.endTurnOf(player);

        // Assert
        verify(player.getTribe()).setCurrentSlot(slot);
    }

    // ================================================================== manageSkipTurn

    /** Verifies that a player cannot skip while at least one valid pick remains. */
    @Test
    @DisplayName("manageSkipTurn_WhenPlayerCanPick_ThrowsPickCardException")
    void manageSkipTurn_WhenPlayerCanPick_ThrowsPickCardException() {
        // Arrange
        PlayerInterface player = createPlayer();

        stubCurrentPlayerWithAvailableUpperCharacter(player, offerTile);

        // Act and Assert
        assertThrows(PickCardException.class,
                () -> pickCardState.manageSkipTurn(player));
    }

    /** Verifies that a player without valid picks is automatically removed from the offer tile. */
    @Test
    @DisplayName("manageSkipTurn_WhenPlayerCannotPick_EndsTurn")
    void manageSkipTurn_WhenPlayerCannotPick_EndsTurn()
            throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();

        stubAutomaticSkipCompletion(player, offerTile);

        // Act
        pickCardState.manageSkipTurn(player);

        // Assert
        verify(offerTile).clearOfferTile();
    }

    // ================================================================== advanceOrTransition

    /** Verifies that completion by all players transitions to the supplied next state. */
    @Test
    @DisplayName("advanceOrTransition_WhenAllPlayersCompleted_ChangesState")
    void advanceOrTransition_WhenAllPlayersCompleted_ChangesState()
            throws GameException {
        // Arrange
        GameState nextState = mock(GameState.class);

        when(context.getNumPlayers()).thenReturn(NUM_PLAYERS_ONE);

        // Act
        pickCardState.advanceOrTransition("pick card", nextState);

        // Assert
        verify(context).changeState(nextState);
    }

    /** Verifies that advancing to a player with valid actions emits a turn-changed event. */
    @Test
    @DisplayName("advanceOrTransition_WhenNextPlayerCanPick_NotifiesTurnChangedEvent")
    void advanceOrTransition_WhenNextPlayerCanPick_NotifiesTurnChangedEvent()
            throws GameException {
        // Arrange
        PlayerInterface nextPlayer = createPlayer();
        GameState nextState = mock(GameState.class);

        when(context.getNumPlayers()).thenReturn(NUM_PLAYERS_TWO);

        stubCurrentPlayerWithAvailableUpperCharacter(nextPlayer, offerTile);
        stubPlayerNickname(nextPlayer, NICKNAME_BOB);

        // Act
        pickCardState.advanceOrTransition("pick card", nextState);

        // Assert
        verify(context).notifyObservers(any(TurnChangedEvent.class));
    }

    /** Verifies that advancing updates the current-player index in the game context. */
    @Test
    @DisplayName("advanceOrTransition_WhenNextPlayerCanPick_UpdatesCurrentPlayer")
    void advanceOrTransition_WhenNextPlayerCanPick_UpdatesCurrentPlayer()
            throws GameException {
        // Arrange
        PlayerInterface nextPlayer = createPlayer();
        GameState nextState = mock(GameState.class);

        when(context.getNumPlayers()).thenReturn(NUM_PLAYERS_TWO);

        stubCurrentPlayerWithAvailableUpperCharacter(nextPlayer, offerTile);
        stubPlayerNickname(nextPlayer, NICKNAME_BOB);

        // Act
        pickCardState.advanceOrTransition("pick card", nextState);

        // Assert
        verify(context).setCurrentPlayer(1);
    }

    /** Verifies that a busy first tile without a ham bonus does not grant food. */
    @Test
    @DisplayName("entry_WhenFirstTileIsBusyButNotHam_DoesNotGrantFoodBonus")
    void entry_WhenFirstTileIsBusyButNotHam_DoesNotGrantFoodBonus()
            throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();
        OfferTileInterface firstTile = mock(OfferTileInterface.class);

        when(context.getOfferTrack().getOrder())
                .thenReturn(new ArrayList<>(List.of(player)));
        when(context.getOfferTrack().getTilesInOrder())
                .thenReturn(new LinkedList<>(List.of(firstTile)));

        when(firstTile.isBusy()).thenReturn(true);
        when(firstTile.isHam()).thenReturn(false);

        stubCurrentPlayerWithAvailableUpperCharacter(player, offerTile);
        stubPlayerNickname(player, NICKNAME_ALICE);

        // Act
        pickCardState.entry();

        // Assert
        verify(player, never()).addFood(anyInt());
    }

    /** Verifies that available lower-row characters prevent the player from skipping. */
    @Test
    @DisplayName("manageSkipTurn_WhenOnlyLowerRowHasCharacters_ThrowsPickCardException")
    void manageSkipTurn_WhenOnlyLowerRowHasCharacters_ThrowsPickCardException() {
        // Arrange
        PlayerInterface player = createPlayer();

        when(context.getCurrentPlayer()).thenReturn(player);
        when(context.getOfferTrack().getTileByPlayer(player)).thenReturn(offerTile);

        when(offerTile.getRemainingPicks(true)).thenReturn(NO_PICKS);
        when(offerTile.getRemainingPicks(false)).thenReturn(PICKS_AVAILABLE);

        when(context.getCardRow(false).getCharacterRow().isEmpty()).thenReturn(false);

        // Act and Assert
        assertThrows(PickCardException.class,
                () -> pickCardState.manageSkipTurn(player));
    }

    /** Verifies that an affordable building prevents the player from skipping. */
    @Test
    @DisplayName("manageSkipTurn_WhenAffordableBuildingExists_ThrowsPickCardException")
    void manageSkipTurn_WhenAffordableBuildingExists_ThrowsPickCardException() {
        // Arrange
        PlayerInterface player = createPlayer();

        when(context.getCurrentPlayer()).thenReturn(player);
        when(context.getOfferTrack().getTileByPlayer(player)).thenReturn(offerTile);

        when(offerTile.getRemainingPicks(true)).thenReturn(PICKS_AVAILABLE);
        when(offerTile.getRemainingPicks(false)).thenReturn(NO_PICKS);

        when(context.getCardRow(true).getCharacterRow())
                .thenReturn(new ArrayList<>());
        when(context.getCardRow(true).getBuildingRow())
                .thenReturn(new ArrayList<>(List.of(buildingA)));

        when(player.getTribe().getBuildersDiscount()).thenReturn(1);
        when(buildingA.getFoodCost()).thenReturn(2);
        when(player.getFood()).thenReturn(1);

        // Act and Assert
        assertThrows(PickCardException.class,
                () -> pickCardState.manageSkipTurn(player));
    }

    /** Verifies that advancing to a player without valid actions automatically ends that turn. */
    @Test
    @DisplayName("advanceOrTransition_WhenNextPlayerCannotPick_AutomaticallyEndsTurn")
    void advanceOrTransition_WhenNextPlayerCannotPick_AutomaticallyEndsTurn()
            throws GameException {
        // Arrange
        PlayerInterface nextPlayer = createPlayer();
        GameState nextState = mock(GameState.class);

        when(context.getNumPlayers()).thenReturn(NUM_PLAYERS_TWO);
        when(context.getCurrentPlayer()).thenReturn(nextPlayer);
        when(context.getOfferTrack().getTileByPlayer(nextPlayer))
                .thenReturn(offerTile);

        when(offerTile.getRemainingPicks(true)).thenReturn(NO_PICKS);
        when(offerTile.getRemainingPicks(false)).thenReturn(NO_PICKS);

        when(context.getTurnOrderTile().setInFirstFreeSlot(nextPlayer))
                .thenReturn(slot);
        when(context.getTurnOrderTile().getSlotByPlayer(nextPlayer))
                .thenReturn(slot);

        when(slot.getHam()).thenReturn(HAM_POSITIVE);
        when(slot.getPosition()).thenReturn(SLOT_POSITION);

        when(nextPlayer.getFood()).thenReturn(FOOD_ZERO);
        when(nextPlayer.getPP()).thenReturn(FOOD_ZERO);
        when(nextPlayer.getNickname()).thenReturn(NICKNAME_BOB);

        when(context.getPlayerWithExtraPick()).thenReturn(Optional.empty());

        // Act
        pickCardState.advanceOrTransition("pick card", nextState);

        // Assert
        verify(offerTile).clearOfferTile();
    }

    /** Verifies that a player may skip when only unaffordable buildings remain. */
    @Test
    @DisplayName("manageSkipTurn_WhenOnlyUnaffordableBuildingsRemain_EndsTurn")
    void manageSkipTurn_WhenOnlyUnaffordableBuildingsRemain_EndsTurn()
            throws GameException {
        // Arrange
        PlayerInterface player = createPlayer();

        when(context.getCurrentPlayer()).thenReturn(player);
        when(context.getOfferTrack().getTileByPlayer(player)).thenReturn(offerTile);

        when(offerTile.getRemainingPicks(true)).thenReturn(PICKS_AVAILABLE);
        when(offerTile.getRemainingPicks(false)).thenReturn(NO_PICKS);

        when(context.getCardRow(true).getCharacterRow())
                .thenReturn(new ArrayList<>());
        when(context.getCardRow(true).getBuildingRow())
                .thenReturn(new ArrayList<>(List.of(buildingA)));

        when(player.getTribe().getBuildersDiscount()).thenReturn(0);
        when(buildingA.getFoodCost()).thenReturn(FOOD_TWO);
        when(player.getFood()).thenReturn(FOOD_ZERO);

        when(context.getTurnOrderTile().setInFirstFreeSlot(player))
                .thenReturn(slot);
        when(context.getTurnOrderTile().getSlotByPlayer(player))
                .thenReturn(slot);
        when(slot.getHam()).thenReturn(HAM_POSITIVE);
        when(slot.getPosition()).thenReturn(SLOT_POSITION);

        when(player.getPP()).thenReturn(FOOD_ZERO);
        when(player.getNickname()).thenReturn(NICKNAME_ALICE);

        when(context.getPlayerWithExtraPick()).thenReturn(Optional.empty());
        when(context.getNumPlayers()).thenReturn(NUM_PLAYERS_ONE);

        // Act
        pickCardState.manageSkipTurn(player);

        // Assert
        verify(offerTile).clearOfferTile();
    }
}