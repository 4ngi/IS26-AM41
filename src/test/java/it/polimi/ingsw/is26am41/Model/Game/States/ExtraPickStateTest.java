package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Pickable;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Game.Events.CardPickedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Model.Game.Events.SkippedExtraPickEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.TurnChangedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the {@link ExtraPickState} class.
 *
 * <p>Covers all behaviors of the extra-pick phase: setting the entitled player
 * as current on {@code entry()}, the two pick guards (wrong player, lower-row
 * pick), the full happy-path card acquisition sequence (tribe assignment, row
 * removal, building callbacks, observer notification, state transition), the
 * failure path when {@code addToTribe} throws, and the skip-extra-pick flow.</p>
 *
 * <p>Follows the AAA (Arrange, Act, Assert) pattern and uses Mockito
 * strict-stub mode. All literal values are extracted as named constants.</p>
 */
@ExtendWith(MockitoExtension.class)
class ExtraPickStateTest {

    // ================================================================ mocks

    /** Mock for the {@link Game} context that {@link ExtraPickState} operates on. */
    @Mock private Game              context;

    /** Mock for the player who is entitled to the extra pick. */
    @Mock private PlayerInterface   playerWithExtraPick;

    /** Mock for a different player, used in the wrong-player guard tests. */
    @Mock private PlayerInterface   anotherPlayer;

    /** Mock for the pickable card being acquired. */
    @Mock private Pickable          card;

    /** Mock for the card row from which the extra pick is made. */
    @Mock private CardRowInterface  row;

    /** Mock for the tribe owned by the entitled player. */
    @Mock private MyTribeInterface  tribe;

    /** Mock for a building owned by the entitled player, used in callback tests. */
    @Mock private BuildingInterface building;

    // ================================================================= SUT

    /** The {@link ExtraPickState} instance under test, recreated before each test. */
    private ExtraPickState extraPickState;

    // ======================================================= constants

    /** Nickname of the player entitled to the extra pick. */
    private static final String EXTRA_PICK_PLAYER_NICKNAME = "Alice";

    /** Food amount returned by the player mock for DTO construction. */
    private static final int PLAYER_FOOD = 5;

    /** Prestige-point amount returned by the player mock for DTO construction. */
    private static final int PLAYER_PP   = 3;

    /** Card identifier returned by the card mock for DTO construction. */
    private static final int CARD_ID     = 12;

    // ================================================================= setup

    /**
     * Creates a fresh {@link ExtraPickState} before each test,
     * ensuring full isolation between test cases.
     */
    @BeforeEach
    void setUp() {
        extraPickState = new ExtraPickState(context, playerWithExtraPick);
    }

    /**
     * Stubs only the calls needed by the valid extra-pick happy path:
     * upper row, tribe with one building, player data for the DTO, and card id.
     */
    private void stubValidExtraPick() {
        when(row.isUpperRow()).thenReturn(true);
        when(playerWithExtraPick.getTribe()).thenReturn(tribe);
        when(tribe.getBuildings()).thenReturn(new ArrayList<>(List.of(building)));
        when(playerWithExtraPick.getNickname()).thenReturn(EXTRA_PICK_PLAYER_NICKNAME);
        when(playerWithExtraPick.getFood()).thenReturn(PLAYER_FOOD);
        when(playerWithExtraPick.getPP()).thenReturn(PLAYER_PP);
        when(card.getId()).thenReturn(CARD_ID);
    }

    // =============================================================== entry

    /**
     * Verifies that {@code entry()} sets the entitled player as the current player.
     */
    @Test
    @DisplayName("entry_WhenCalled_SetsExtraPickPlayerAsCurrentPlayer")
    void entry_WhenCalled_SetsExtraPickPlayerAsCurrentPlayer() {
        // Act
        extraPickState.entry();

        // Assert
        verify(context).setCurrentPlayer(playerWithExtraPick);
    }

    /**
     * Verifies that {@code entry()} notifies observers with a {@link TurnChangedEvent}
     * for the entitled player.
     */
    @Test
    @DisplayName("entry_WhenCalled_NotifiesObserversWithTurnChangedEvent")
    void entry_WhenCalled_NotifiesObserversWithTurnChangedEvent() {
        // Arrange
        when(playerWithExtraPick.getNickname()).thenReturn(EXTRA_PICK_PLAYER_NICKNAME);

        // Act
        extraPickState.entry();

        // Assert
        verify(context).notifyObservers(argThat(event -> event instanceof TurnChangedEvent));
    }

    /**
     * Verifies that {@code entry()} reads the entitled player's nickname to build
     * the {@code TurnChangedEvent}.
     */
    @Test
    @DisplayName("entry_WhenCalled_ReadsExtraPickPlayerNickname")
    void entry_WhenCalled_ReadsExtraPickPlayerNickname() {
        // Arrange
        when(playerWithExtraPick.getNickname()).thenReturn(EXTRA_PICK_PLAYER_NICKNAME);

        // Act
        extraPickState.entry();

        // Assert
        verify(playerWithExtraPick).getNickname();
    }

    // =============================================== managePickCard – guards

    /**
     * Verifies that {@code managePickCard()} throws {@link PickCardException}
     * when the requesting player is not the one entitled to the extra pick.
     */
    @Test
    @DisplayName("managePickCard_WhenPlayerIsNotEntitled_ThrowsPickCardException")
    void managePickCard_WhenPlayerIsNotEntitled_ThrowsPickCardException() {
        // Act & Assert
        assertThrows(PickCardException.class,
                () -> extraPickState.managePickCard(anotherPlayer, card, row));
    }

    /**
     * Verifies that {@code managePickCard()} does not interact with the card, the
     * row, or the context when the requesting player is not entitled.
     */
    @Test
    @DisplayName("managePickCard_WhenPlayerIsNotEntitled_DoesNotModifyCardOrRow")
    void managePickCard_WhenPlayerIsNotEntitled_DoesNotModifyCardOrRow() {
        // Act
        assertThrows(PickCardException.class,
                () -> extraPickState.managePickCard(anotherPlayer, card, row));

        // Assert
        verifyNoInteractions(card);
        verifyNoInteractions(row);
        verifyNoInteractions(context);
    }

    /**
     * Verifies that {@code managePickCard()} throws {@link PickCardException}
     * when the entitled player attempts to pick from the lower row, since the
     * extra pick is restricted to the upper row.
     */
    @Test
    @DisplayName("managePickCard_WhenRowIsLower_ThrowsPickCardException")
    void managePickCard_WhenRowIsLower_ThrowsPickCardException() {
        // Arrange
        when(row.isUpperRow()).thenReturn(false);

        // Act & Assert
        assertThrows(PickCardException.class,
                () -> extraPickState.managePickCard(playerWithExtraPick, card, row));
    }

    /**
     * Verifies that {@code managePickCard()} does not add the card to the tribe,
     * interact with the context, or interact further with the row when the pick
     * is from the lower row.
     */
    @Test
    @DisplayName("managePickCard_WhenRowIsLower_DoesNotAddCardToTribe")
    void managePickCard_WhenRowIsLower_DoesNotAddCardToTribe() {
        // Arrange
        when(row.isUpperRow()).thenReturn(false);

        // Act
        assertThrows(PickCardException.class,
                () -> extraPickState.managePickCard(playerWithExtraPick, card, row));

        // Assert
        verify(row).isUpperRow();
        verifyNoMoreInteractions(row);
        verifyNoInteractions(card, context);
    }

    // ============================================== managePickCard – happy path

    /**
     * Verifies that {@code managePickCard()} adds the picked card to the
     * entitled player's tribe.
     */
    @Test
    @DisplayName("managePickCard_WhenValid_AddsCardToPlayersTribe")
    void managePickCard_WhenValid_AddsCardToPlayersTribe() throws GameException {
        // Arrange
        stubValidExtraPick();

        // Act
        extraPickState.managePickCard(playerWithExtraPick, card, row);

        // Assert
        verify(card).addToTribe(playerWithExtraPick);
    }

    /**
     * Verifies that {@code managePickCard()} removes the picked card from the
     * selected row.
     */
    @Test
    @DisplayName("managePickCard_WhenValid_RemovesCardFromSelectedRow")
    void managePickCard_WhenValid_RemovesCardFromSelectedRow() throws GameException {
        // Arrange
        stubValidExtraPick();

        // Act
        extraPickState.managePickCard(playerWithExtraPick, card, row);

        // Assert
        verify(card).removeFromRow(row);
    }

    /**
     * Verifies that {@code managePickCard()} adds the card to the tribe before
     * removing it from the row.
     */
    @Test
    @DisplayName("managePickCard_WhenValid_AddsCardBeforeRemovingItFromRow")
    void managePickCard_WhenValid_AddsCardBeforeRemovingItFromRow() throws GameException {
        // Arrange
        stubValidExtraPick();
        InOrder inOrder = inOrder(card);

        // Act
        extraPickState.managePickCard(playerWithExtraPick, card, row);

        // Assert
        inOrder.verify(card).addToTribe(playerWithExtraPick);
        inOrder.verify(card).removeFromRow(row);
    }

    /**
     * Verifies that {@code managePickCard()} calls {@code onCardAdded} on every
     * building owned by the entitled player after the card is added to the tribe.
     */
    @Test
    @DisplayName("managePickCard_WhenValid_NotifiesEveryBuildingOfAddedCard")
    void managePickCard_WhenValid_NotifiesEveryBuildingOfAddedCard() throws GameException {
        // Arrange
        stubValidExtraPick();

        // Act
        extraPickState.managePickCard(playerWithExtraPick, card, row);

        // Assert
        verify(building).onCardAdded(playerWithExtraPick);
    }

    /**
     * Verifies that {@code managePickCard()} notifies observers with a
     * {@link CardPickedEvent} after a successful extra pick.
     */
    @Test
    @DisplayName("managePickCard_WhenValid_NotifiesObserversWithCardPickedEvent")
    void managePickCard_WhenValid_NotifiesObserversWithCardPickedEvent() throws GameException {
        // Arrange
        stubValidExtraPick();

        // Act
        extraPickState.managePickCard(playerWithExtraPick, card, row);

        // Assert
        verify(context).notifyObservers(argThat(event -> event instanceof CardPickedEvent));
    }

    /**
     * Verifies that {@code managePickCard()} reads the card's identifier to build
     * the {@code CardAcquiredDTO} included in the notification event.
     */
    @Test
    @DisplayName("managePickCard_WhenValid_ReadsCardIdForCardAcquiredDTO")
    void managePickCard_WhenValid_ReadsCardIdForCardAcquiredDTO() throws GameException {
        // Arrange
        stubValidExtraPick();

        // Act
        extraPickState.managePickCard(playerWithExtraPick, card, row);

        // Assert
        verify(card).getId();
    }

    /**
     * Verifies that {@code managePickCard()} transitions to {@link ResolutionState}
     * after a successful extra pick.
     */
    @Test
    @DisplayName("managePickCard_WhenValid_TransitionsToResolutionState")
    void managePickCard_WhenValid_TransitionsToResolutionState() throws GameException {
        // Arrange
        stubValidExtraPick();

        // Act
        extraPickState.managePickCard(playerWithExtraPick, card, row);

        // Assert
        verify(context).changeState(any(ResolutionState.class));
    }

    /**
     * Verifies that when {@code addToTribe} throws a {@link PickCardException},
     * {@code managePickCard()} does not remove the card from the row, does not
     * notify observers, and does not change state — leaving the game consistent.
     */
    @Test
    @DisplayName("managePickCard_WhenAddToTribeFails_DoesNotRemoveCardOrChangeState")
    void managePickCard_WhenAddToTribeFails_DoesNotRemoveCardOrChangeState() throws GameException {
        // Arrange
        when(row.isUpperRow()).thenReturn(true);
        doThrow(new PickCardException("Cannot add card"))
                .when(card).addToTribe(playerWithExtraPick);

        // Act
        assertThrows(PickCardException.class,
                () -> extraPickState.managePickCard(playerWithExtraPick, card, row));

        // Assert
        verify(card, never()).removeFromRow(any());
        verify(context, never()).notifyObservers(any(GameEventInterface.class));
        verify(context, never()).changeState(any());
    }

    // =============================================== manageSkipExtraPick

    /**
     * Verifies that {@code manageSkipExtraPick()} notifies observers with a
     * {@link SkippedExtraPickEvent} containing the entitled player's nickname.
     */
    @Test
    @DisplayName("manageSkipExtraPick_WhenCalled_NotifiesObserversWithSkippedExtraPickEvent")
    void manageSkipExtraPick_WhenCalled_NotifiesObserversWithSkippedExtraPickEvent()
            throws GameException {
        // Arrange
        when(playerWithExtraPick.getNickname()).thenReturn(EXTRA_PICK_PLAYER_NICKNAME);

        // Act
        extraPickState.manageSkipExtraPick();

        // Assert
        verify(context).notifyObservers(
                argThat(event -> event instanceof SkippedExtraPickEvent));
    }

    /**
     * Verifies that {@code manageSkipExtraPick()} transitions to
     * {@link ResolutionState} after the skip.
     */
    @Test
    @DisplayName("manageSkipExtraPick_WhenCalled_TransitionsToResolutionState")
    void manageSkipExtraPick_WhenCalled_TransitionsToResolutionState() throws GameException {
        // Arrange
        when(playerWithExtraPick.getNickname()).thenReturn(EXTRA_PICK_PLAYER_NICKNAME);

        // Act
        extraPickState.manageSkipExtraPick();

        // Assert
        verify(context).changeState(any(ResolutionState.class));
    }

    // =============================================================== exit

    /**
     * Verifies that {@code exit()} completes without throwing an exception,
     * confirming it is a deliberate no-op in this state.
     */
    @Test
    @DisplayName("exit_WhenCalled_DoesNotThrowException")
    void exit_WhenCalled_DoesNotThrowException() {
        assertDoesNotThrow(() -> extraPickState.exit());
    }
}