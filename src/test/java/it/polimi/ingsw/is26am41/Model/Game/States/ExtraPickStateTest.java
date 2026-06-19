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

@ExtendWith(MockitoExtension.class)
class ExtraPickStateTest {

    // ================================================================ mocks

    @Mock private Game context;
    @Mock private PlayerInterface playerWithExtraPick;
    @Mock private PlayerInterface anotherPlayer;
    @Mock private Pickable card;
    @Mock private CardRowInterface row;
    @Mock private MyTribeInterface tribe;
    @Mock private BuildingInterface building;

    // ================================================================= SUT

    private ExtraPickState extraPickState;

    // ======================================================= named constants

    private static final String EXTRA_PICK_PLAYER_NICKNAME = "Alice";
    private static final int PLAYER_FOOD = 5;
    private static final int PLAYER_PP = 3;
    private static final int CARD_ID = 12;

    // ================================================================= setup

    @BeforeEach
    void setUp() {
        extraPickState = new ExtraPickState(context, playerWithExtraPick);
    }

    /**
     * Stubs only the calls needed by the valid extra-pick flow.
     */
    private void stubValidExtraPick() {
        when(row.isUpperRow()).thenReturn(true);

        when(playerWithExtraPick.getTribe()).thenReturn(tribe);
        when(tribe.getBuildings()).thenReturn(
                new ArrayList<>(List.of(building))
        );

        when(playerWithExtraPick.getNickname())
                .thenReturn(EXTRA_PICK_PLAYER_NICKNAME);
        when(playerWithExtraPick.getFood()).thenReturn(PLAYER_FOOD);
        when(playerWithExtraPick.getPP()).thenReturn(PLAYER_PP);

        when(card.getId()).thenReturn(CARD_ID);
    }

    // =============================================================== entry

    @Test
    @DisplayName("entry_WhenCalled_SetsExtraPickPlayerAsCurrentPlayer")
    void entry_WhenCalled_SetsExtraPickPlayerAsCurrentPlayer() {
        // Act
        extraPickState.entry();

        // Assert
        verify(context).setCurrentPlayer(playerWithExtraPick);
    }

    @Test
    @DisplayName("entry_WhenCalled_NotifiesObserversWithTurnChangedEvent")
    void entry_WhenCalled_NotifiesObserversWithTurnChangedEvent() {
        // Arrange
        when(playerWithExtraPick.getNickname())
                .thenReturn(EXTRA_PICK_PLAYER_NICKNAME);

        // Act
        extraPickState.entry();

        // Assert
        verify(context).notifyObservers(
                argThat(event -> event instanceof TurnChangedEvent)
        );
    }

    @Test
    @DisplayName("entry_WhenCalled_ReadsExtraPickPlayerNickname")
    void entry_WhenCalled_ReadsExtraPickPlayerNickname() {
        // Arrange
        when(playerWithExtraPick.getNickname())
                .thenReturn(EXTRA_PICK_PLAYER_NICKNAME);

        // Act
        extraPickState.entry();

        // Assert
        verify(playerWithExtraPick).getNickname();
    }

    // =============================================== managePickCard guards

    @Test
    @DisplayName("managePickCard_WhenPlayerIsNotEntitled_ThrowsPickCardException")
    void managePickCard_WhenPlayerIsNotEntitled_ThrowsPickCardException() {
        // Act & Assert
        assertThrows(PickCardException.class,
                () -> extraPickState.managePickCard(anotherPlayer, card, row));
    }

    @Test
    @DisplayName("managePickCard_WhenPlayerIsNotEntitled_DoesNotModifyCardOrRow")
    void managePickCard_WhenPlayerIsNotEntitled_DoesNotModifyCardOrRow() {

        // Act & Assert
        assertThrows(PickCardException.class,
                () -> extraPickState.managePickCard(anotherPlayer, card, row));

        // Assert
        verifyNoInteractions(card);
        verifyNoInteractions(row);
        verifyNoInteractions(context);
    }

    @Test
    @DisplayName("managePickCard_WhenRowIsLower_ThrowsPickCardException")
    void managePickCard_WhenRowIsLower_ThrowsPickCardException() {
        // Arrange
        when(row.isUpperRow()).thenReturn(false);

        // Act & Assert
        assertThrows(PickCardException.class,
                () -> extraPickState.managePickCard(playerWithExtraPick, card, row));
    }

    @Test
    @DisplayName("managePickCard_WhenRowIsLower_DoesNotAddCardToTribe")
    void managePickCard_WhenRowIsLower_DoesNotAddCardToTribe() {
        // Arrange
        when(row.isUpperRow()).thenReturn(false);

        // Act & Assert
        assertThrows(PickCardException.class,
                () -> extraPickState.managePickCard(playerWithExtraPick, card, row));

        // Assert
        verify(row).isUpperRow();
        verifyNoMoreInteractions(row);
        verifyNoInteractions(card, context);
    }

    // ============================================== managePickCard happy path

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

    @Test
    @DisplayName("managePickCard_WhenValid_NotifiesObserversWithCardPickedEvent")
    void managePickCard_WhenValid_NotifiesObserversWithCardPickedEvent()
            throws GameException {
        // Arrange
        stubValidExtraPick();

        // Act
        extraPickState.managePickCard(playerWithExtraPick, card, row);

        // Assert
        verify(context).notifyObservers(
                argThat(event -> event instanceof CardPickedEvent)
        );
    }

    @Test
    @DisplayName("managePickCard_WhenValid_ReadsCardIdForCardAcquiredDTO")
    void managePickCard_WhenValid_ReadsCardIdForCardAcquiredDTO()
            throws GameException {
        // Arrange
        stubValidExtraPick();

        // Act
        extraPickState.managePickCard(playerWithExtraPick, card, row);

        // Assert
        verify(card).getId();
    }

    @Test
    @DisplayName("managePickCard_WhenValid_TransitionsToResolutionState")
    void managePickCard_WhenValid_TransitionsToResolutionState()
            throws GameException {
        // Arrange
        stubValidExtraPick();

        // Act
        extraPickState.managePickCard(playerWithExtraPick, card, row);

        // Assert
        verify(context).changeState(any(ResolutionState.class));
    }

    @Test
    @DisplayName("managePickCard_WhenAddToTribeFails_DoesNotRemoveCardOrChangeState")
    void managePickCard_WhenAddToTribeFails_DoesNotRemoveCardOrChangeState()
            throws GameException {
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

    @Test
    @DisplayName("manageSkipExtraPick_WhenCalled_NotifiesObserversWithSkippedExtraPickEvent")
    void manageSkipExtraPick_WhenCalled_NotifiesObserversWithSkippedExtraPickEvent()
            throws GameException {
        // Arrange
        when(playerWithExtraPick.getNickname())
                .thenReturn(EXTRA_PICK_PLAYER_NICKNAME);

        // Act
        extraPickState.manageSkipExtraPick();

        // Assert
        verify(context).notifyObservers(
                argThat(event -> event instanceof SkippedExtraPickEvent)
        );
    }

    @Test
    @DisplayName("manageSkipExtraPick_WhenCalled_TransitionsToResolutionState")
    void manageSkipExtraPick_WhenCalled_TransitionsToResolutionState()
            throws GameException {
        // Arrange
        when(playerWithExtraPick.getNickname())
                .thenReturn(EXTRA_PICK_PLAYER_NICKNAME);

        // Act
        extraPickState.manageSkipExtraPick();

        // Assert
        verify(context).changeState(any(ResolutionState.class));
    }

    // =============================================================== exit

    @Test
    @DisplayName("exit_WhenCalled_DoesNotThrowException")
    void exit_WhenCalled_DoesNotThrowException() {
        assertDoesNotThrow(() -> extraPickState.exit());
    }
}