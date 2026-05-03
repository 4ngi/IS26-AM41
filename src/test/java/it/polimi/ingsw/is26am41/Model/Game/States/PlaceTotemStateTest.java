//package it.polimi.ingsw.is26am41.Game.States;
//
//import it.polimi.ingsw.is26am41.Board.OfferTileInterface;
//import it.polimi.ingsw.is26am41.Board.TurnOrderSlotInterface;
//import it.polimi.ingsw.is26am41.Board.TurnOrderTileInterface;
//import it.polimi.ingsw.is26am41.Game.Game;
//import it.polimi.ingsw.is26am41.Player.PlayerInterface;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import java.util.ArrayList;
//
//import static org.mockito.Mockito.*;
//
//class PlaceTotemStateTest {
//
//    private Game game;
//    private PlaceTotemState state;
//
//    @BeforeEach
//    void setUp() {
//        game = mock(Game.class);
//        state = new PlaceTotemState(game);
//    }
//
//    @Test
//    void entry_incrementsRoundAndSetsFirstCurrentPlayer() {
//        when(game.getCurrentRound()).thenReturn(1);
//
//        state.entry();
//
//        verify(game).incRound();
//        verify(game).setCurrentPlayer(0);
//        verify(game, never()).setPlayersOrder(any());
//    }
//
//    @Test
//    void entry_whenRoundIsAfterFirst_setsPlayersOrderFromTurnOrderTile() {
//        TurnOrderTileInterface turnOrderTile = mock(TurnOrderTileInterface.class);
//        ArrayList<PlayerInterface> order = new ArrayList<>();
//
//        when(game.getCurrentRound()).thenReturn(2);
//        when(game.getTurnOrderTile()).thenReturn(turnOrderTile);
//        when(turnOrderTile.getOrder()).thenReturn(order);
//
//        state.entry();
//
//        verify(game).incRound();
//        verify(game).setPlayersOrder(order);
//        verify(game).setCurrentPlayer(0);
//    }
//
//    @Test
//    void managePlaceTotem_clearsOrderSlotSetsPlayerAndMovesToNextPlayer() {
//        PlayerInterface player = mock(PlayerInterface.class);
//        OfferTileInterface tile = mock(OfferTileInterface.class);
//        TurnOrderTileInterface turnOrderTile = mock(TurnOrderTileInterface.class);
//        TurnOrderSlotInterface slot = mock(TurnOrderSlotInterface.class);
//
//        when(game.getTurnOrderTile()).thenReturn(turnOrderTile);
//        when(turnOrderTile.getSlotByPlayer(player)).thenReturn(slot);
//        when(game.getNumPlayers()).thenReturn(3);
//
//        state.entry(); // currentPlayerIndex = 0
//        clearInvocations(game);
//
//        state.managePlaceTotem(player, tile);
//
//        verify(slot).clearOrderSlot();
//        verify(tile).setPlayer(player);
//        verify(game).setCurrentPlayer(1);
//        verify(game, never()).changeState(any());
//    }
//
//    @Test
//    void managePlaceTotem_whenLastPlayerPlaced_changesToPickCardState() {
//        PlayerInterface player = mock(PlayerInterface.class);
//        OfferTileInterface tile = mock(OfferTileInterface.class);
//        TurnOrderTileInterface turnOrderTile = mock(TurnOrderTileInterface.class);
//        TurnOrderSlotInterface slot = mock(TurnOrderSlotInterface.class);
//
//        when(game.getTurnOrderTile()).thenReturn(turnOrderTile);
//        when(turnOrderTile.getSlotByPlayer(player)).thenReturn(slot);
//        when(game.getNumPlayers()).thenReturn(1);
//
//        state.entry(); // currentPlayerIndex = 0
//        clearInvocations(game);
//
//        state.managePlaceTotem(player, tile);
//
//        verify(slot).clearOrderSlot();
//        verify(tile).setPlayer(player);
//        verify(game).setCurrentPlayer(1);
//        verify(game).changeState(any(PickCardState.class));
//    }
//}