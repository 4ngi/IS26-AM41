//package it.polimi.ingsw.is26am41.Game.States;
//
//import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCardInterface;
//import it.polimi.ingsw.is26am41.Game.Game;
//import it.polimi.ingsw.is26am41.Player.MyTribeInterface;
//import it.polimi.ingsw.is26am41.Player.PlayerInterface;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import java.util.ArrayList;
//import java.util.List;
//
//import static org.mockito.Mockito.*;
//
//class EndTest {
//
//    private Game game;
//    private End state;
//
//    @BeforeEach
//    void setUp() {
//        game = mock(Game.class);
//        state = new End(game);
//    }
//
//    @Test
//    void entry_callsOnEndGameOnAllBuildingsOfAllPlayers() {
//        BuildingCardInterface building1 = mock(BuildingCardInterface.class);
//        BuildingCardInterface building2 = mock(BuildingCardInterface.class);
//        BuildingCardInterface building3 = mock(BuildingCardInterface.class);
//
//        ArrayList<BuildingCardInterface> buildingsPlayer1 = new ArrayList<>(List.of(building1, building2));
//        ArrayList<BuildingCardInterface> buildingsPlayer2 = new ArrayList<>(List.of(building3));
//
//        MyTribeInterface tribe1 = mock(MyTribeInterface.class);
//        MyTribeInterface tribe2 = mock(MyTribeInterface.class);
//
//        when(tribe1.getBuildings()).thenReturn(buildingsPlayer1);
//        when(tribe2.getBuildings()).thenReturn(buildingsPlayer2);
//
//        PlayerInterface player1 = mock(PlayerInterface.class);
//        PlayerInterface player2 = mock(PlayerInterface.class);
//
//        when(player1.getTribe()).thenReturn(tribe1);
//        when(player2.getTribe()).thenReturn(tribe2);
//
//        ArrayList<PlayerInterface> players = new ArrayList<>(List.of(player1, player2));
//        when(game.getPlayers()).thenReturn(players);
//
//        state.entry();
//
//        verify(building1).onEndGame();
//        verify(building2).onEndGame();
//        verify(building3).onEndGame();
//    }
//}