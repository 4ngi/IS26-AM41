//package it.polimi.ingsw.is26am41.Game.States;
//
//import it.polimi.ingsw.is26am41.Game.Game;
//import it.polimi.ingsw.is26am41.Enums.Totem;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import static org.mockito.Mockito.*;
//
//class WaitForPlayersTest {
//
//    private Game game;
//    private WaitForPlayers state;
//
//    @BeforeEach
//    void setUp() {
//        game = mock(Game.class);
//        state = new WaitForPlayers(game);
//    }
//
//    @Test
//    void addPlayer_addsPlayerToGameList() {
//        when(game.isLobbyFull()).thenReturn(false);
//
//        state.addPlayer("Bob", Totem.BLUE);
//
//        verify(game).addPlayerToList("Bob", Totem.BLUE);
//    }
//
//    @Test
//    void addPlayer_whenLobbyIsNotFull_doesNotChangeState() {
//        when(game.isLobbyFull()).thenReturn(false);
//
//        state.addPlayer("Bob", Totem.BLUE);
//
//        verify(game).addPlayerToList("Bob", Totem.BLUE);
//        verify(game, never()).changeState(any());
//    }
//
//    @Test
//    void addPlayer_whenLobbyBecomesFull_changesToPlaceTotemState() {
//        when(game.isLobbyFull()).thenReturn(true);
//
//        state.addPlayer("Bob", Totem.BLUE);
//
//        verify(game).addPlayerToList("Bob", Totem.BLUE);
//        verify(game).changeState(any(PlaceTotemState.class));
//    }
//
//    @Test
//    void exit_callsPrepStartOnContext() {
//        state.exit();
//
//        verify(game).prepStart();
//    }
//}