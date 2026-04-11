//package it.polimi.ingsw.is26am41.Game.States;
//
//import it.polimi.ingsw.is26am41.Board.CardRowInterface;
//import it.polimi.ingsw.is26am41.Board.OfferTileInterface;
//import it.polimi.ingsw.is26am41.Cards.Pickable;
//import it.polimi.ingsw.is26am41.Game.Game;
//import it.polimi.ingsw.is26am41.Player.PlayerInterface;
//import it.polimi.ingsw.is26am41.Enums.Totem;
//import org.junit.jupiter.api.Test;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.mock;
//
//class GameStateTest {
//
//    @Test
//    void defaultMethods_doNothing() {
//        Game game = mock(Game.class);
//        GameState state = new GameState(game) {};
//
//        assertDoesNotThrow(state::entry);
//        assertDoesNotThrow(state::exit);
//        assertDoesNotThrow(() -> state.addPlayer("Bob", Totem.BLUE));
//        assertDoesNotThrow(() -> state.managePlaceTotem(mock(PlayerInterface.class), mock(OfferTileInterface.class)));
//        assertDoesNotThrow(() -> state.managePickCard(
//                mock(PlayerInterface.class),
//                mock(Pickable.class),
//                mock(CardRowInterface.class)
//        ));
//    }
//}