//package it.polimi.ingsw.is26am41.Game;
//
//import it.polimi.ingsw.is26am41.Board.CardRowInterface;
//import it.polimi.ingsw.is26am41.Board.OfferTileInterface;
//import it.polimi.ingsw.is26am41.Cards.*;
//import it.polimi.ingsw.is26am41.Board.OfferTrackInterface;
//import it.polimi.ingsw.is26am41.Board.TurnOrderTileInterface;
//import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCardInterface;
//import it.polimi.ingsw.is26am41.Cards.Decks.BuildingDeckInterface;
//import it.polimi.ingsw.is26am41.Cards.Decks.TribeDeckInterface;
//import it.polimi.ingsw.is26am41.Enums.Era;
//import it.polimi.ingsw.is26am41.Game.States.GameState;
//import it.polimi.ingsw.is26am41.Game.States.WaitForPlayers;
//import it.polimi.ingsw.is26am41.Player.PlayerInterface;
//import it.polimi.ingsw.is26am41.Enums.Totem;
//import it.polimi.ingsw.is26am41.Util.BoardFactoryInterface;
//import it.polimi.ingsw.is26am41.Util.Observer;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import java.util.ArrayList;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.anyInt;
//import static org.mockito.Mockito.*;
//
//class GameTest {
//
//    private Game game;
//    private TurnOrderTileInterface turnOrderTile;
//    private OfferTrackInterface offerTrack;
//    private BuildingDeckInterface buildingDeck;
//    private TribeDeckInterface tribeDeck;
//
//    @BeforeEach
//    void setUp() {
//        BoardFactoryInterface factory = mock(BoardFactoryInterface.class);
//
//        turnOrderTile = mock(TurnOrderTileInterface.class);
//        offerTrack = mock(OfferTrackInterface.class);
//        buildingDeck = mock(BuildingDeckInterface.class);
//        tribeDeck = mock(TribeDeckInterface.class);
//
//        when(factory.buildTurnOrderTile(anyInt())).thenReturn(turnOrderTile);
//        when(factory.buildOfferTrack(anyInt())).thenReturn(offerTrack);
//        when(factory.buildBuildingDeck(anyInt())).thenReturn(buildingDeck);
//        when(factory.buildTribeDeck(anyInt())).thenReturn(tribeDeck);
//
//        game = new Game(3, "Angelo", Totem.RED, factory);
//    }
//
//    @Test
//    void constructor_initialStateIsWaitForPlayers() {
//        assertInstanceOf(WaitForPlayers.class, game.currentState);
//    }
//
//    @Test
//    void constructor_firstPlayerIsAddedToPlayersList() {
//        assertEquals(1, game.getPlayers().size());
//        assertEquals("Angelo", game.getPlayers().getFirst().getNickname());
//    }
//
//    @Test
//    void constructor_currentRoundStartsAtZero() {
//        assertEquals(0, game.getCurrentRound());
//    }
//
//    @Test
//    void constructor_currentEraStartsAtFirst() {
//        assertEquals(Era.FIRST, game.getCurrentEra());
//    }
//
//    @Test
//    void constructor_numPlayersIsStoredCorrectly() {
//        assertEquals(3, game.getNumPlayers());
//    }
//
//    @Test
//    void constructor_boardComponentsAreStoredCorrectly() {
//        assertSame(turnOrderTile, game.getTurnOrderTile());
//        assertSame(offerTrack, game.getOfferTrack());
//        assertSame(buildingDeck, game.getBuildingDeck());
//        assertSame(tribeDeck, game.getTribeDeck());
//    }
//
//    @Test
//    void getCardRow_returnsTwoDifferentRows() {
//        assertNotSame(game.getCardRow(true), game.getCardRow(false));
//    }
//
//    @Test
//    void setCurrentEra_updatesEraCorrectly() {
//        game.setCurrentEra(Era.SECOND);
//        assertEquals(Era.SECOND, game.getCurrentEra());
//    }
//
//    @Test
//    void incRound_incrementsRound() {
//        game.incRound();
//        assertEquals(1, game.getCurrentRound());
//    }
//
//    @Test
//    void isLobbyFull_returnsFalseWhenNotFull() {
//        assertFalse(game.isLobbyFull());
//    }
//
//    @Test
//    void isLobbyFull_returnsTrueWhenFull() {
//        game.addPlayerToList("Bob", Totem.BLUE);
//        game.addPlayerToList("Carlo", Totem.PURPLE);
//
//        assertTrue(game.isLobbyFull());
//    }
//
//    @Test
//    void addPlayerToList_addsOnePlayer() {
//        int initialSize = game.getPlayers().size();
//
//        game.addPlayerToList("Bob", Totem.BLUE);
//
//        assertEquals(initialSize + 1, game.getPlayers().size());
//        assertEquals("Bob", game.getPlayers().get(initialSize).getNickname());
//    }
//
//    @Test
//    void giveInitialFood_assignsCorrectFood() {
//        PlayerInterface p1 = mock(PlayerInterface.class);
//        PlayerInterface p2 = mock(PlayerInterface.class);
//        PlayerInterface p3 = mock(PlayerInterface.class);
//        PlayerInterface p4 = mock(PlayerInterface.class);
//
//        ArrayList<PlayerInterface> order = new ArrayList<>();
//        order.add(p1);
//        order.add(p2);
//        order.add(p3);
//        order.add(p4);
//
//        game.setPlayersOrder(order);
//
//        game.giveInitialFood();
//
//        verify(p1).addFood(2);
//        verify(p2).addFood(3);
//        verify(p3).addFood(3);
//        verify(p4).addFood(4);
//    }
//
//    @Test
//    void setCurrentPlayer_setsCorrectPlayerFromOrder() {
//        PlayerInterface p1 = mock(PlayerInterface.class);
//        PlayerInterface p2 = mock(PlayerInterface.class);
//
//        ArrayList<PlayerInterface> order = new ArrayList<>();
//        order.add(p1);
//        order.add(p2);
//
//        game.setPlayersOrder(order);
//        game.setCurrentPlayer(1);
//
//        assertSame(p2, game.getCurrentPlayer());
//    }
//
//    @Test
//    void changeState_callsExitThenEntryAndUpdatesState() {
//        GameState oldState = mock(GameState.class);
//        GameState newState = mock(GameState.class);
//
//        game.currentState = oldState;
//
//        game.changeState(newState);
//
//        verify(oldState).exit();
//        verify(newState).entry();
//        assertSame(newState, game.currentState);
//    }
//
//    @Test
//    void addPlayer_delegatesToCurrentState() {
//        GameState state = mock(GameState.class);
//        game.currentState = state;
//
//        game.addPlayer("Bob", Totem.BLUE);
//
//        verify(state).addPlayer("Bob", Totem.BLUE);
//    }
//
//    @Test
//    void managePickTotem_delegatesToCurrentState() {
//        GameState state = mock(GameState.class);
//        game.currentState = state;
//
//        PlayerInterface player = mock(PlayerInterface.class);
//
//        OfferTileInterface tile = mock(OfferTileInterface.class);
//
//        game.managePickTotem(player, tile);
//
//        verify(state).managePlaceTotem(player, tile);
//    }
//
//    @Test
//    void managePickCard_delegatesToCurrentState() {
//        GameState state = mock(GameState.class);
//        game.currentState = state;
//
//        PlayerInterface player = mock(PlayerInterface.class);
//        Pickable card = mock(Pickable.class);
//        CardRowInterface row = mock(CardRowInterface.class);
//
//        game.managePickCard(player, card, row);
//
//        verify(state).managePickCard(player, card, row);
//    }
//
//    @Test
//    void notifyObservers_updatesAllObservers() {
//        Observer obs1 = mock(Observer.class);
//        Observer obs2 = mock(Observer.class);
//
//        game.addObserver(obs1);
//        game.addObserver(obs2);
//
//        game.notifyObservers();
//
//        verify(obs1).update(game.getGameView());
//        verify(obs2).update(game.getGameView());
//    }
//
//    @Test
//    void prepStart_drawsAndRevealsCardsForInitialSetup() {
//        ArrayList<TribeCardInterface> upperCards = new ArrayList<>();
//        ArrayList<TribeCardInterface> lowerCards = new ArrayList<>();
//        ArrayList<BuildingCardInterface> buildingCards = new ArrayList<>();
//
//        when(tribeDeck.draw(7)).thenReturn(upperCards);   // 3 players + 4
//        when(tribeDeck.draw(4)).thenReturn(lowerCards);   // 3 players + 1
//        when(buildingDeck.revealEra(Era.FIRST)).thenReturn(buildingCards);
//
//        game.prepStart();
//
//        verify(tribeDeck).draw(7);
//        verify(tribeDeck).draw(4);
//        verify(buildingDeck).revealEra(Era.FIRST);
//    }
//
//    @Test
//    void prepStart_createsPlayersOrderContainingAllPlayers() {
//        PlayerInterface p1 = mock(PlayerInterface.class);
//        PlayerInterface p2 = mock(PlayerInterface.class);
//        PlayerInterface p3 = mock(PlayerInterface.class);
//
//        game.getPlayers().clear();
//        game.getPlayers().add(p1);
//        game.getPlayers().add(p2);
//        game.getPlayers().add(p3);
//
//        when(tribeDeck.draw(anyInt())).thenReturn(new ArrayList<>());
//        when(buildingDeck.revealEra(Era.FIRST)).thenReturn(new ArrayList<>());
//
//        game.prepStart();
//
//        ArrayList<PlayerInterface> orderedPlayers = new ArrayList<>();
//        for (int i = 0; i < 3; i++) {
//            game.setCurrentPlayer(i);
//            orderedPlayers.add(game.getCurrentPlayer());
//        }
//
//        assertEquals(3, orderedPlayers.size());
//        assertTrue(orderedPlayers.contains(p1));
//        assertTrue(orderedPlayers.contains(p2));
//        assertTrue(orderedPlayers.contains(p3));
//    }
//    @Test
//    void resolveFirstTileFoodBonus_whenFirstTileIsHamAndBusy_resolvesBonus() {
//        OfferTileInterface firstTile = mock(OfferTileInterface.class);
//        PlayerInterface player = mock(PlayerInterface.class);
//
//        ArrayList<OfferTileInterface> orderedTiles = new ArrayList<>();
//        orderedTiles.add(firstTile);
//
//        when(offerTrack.getTilesInOrder()).thenReturn(orderedTiles);
//        when(firstTile.isHam()).thenReturn(true);
//        when(firstTile.isBusy()).thenReturn(true);
//        when(firstTile.getPlayer()).thenReturn(player);
//
//        boolean result = game.resolveFirstTileFoodBonus();
//
//        assertTrue(result);
//        verify(player).addFood(3);
//        verify(firstTile).clearOfferTile();
//        verify(turnOrderTile).setInFirstFreeSlot(player);
//    }
//    @Test
//    void resolveFirstTileFoodBonus_whenFirstTileIsNotValid_returnsFalse() {
//        OfferTileInterface firstTile = mock(OfferTileInterface.class);
//
//        ArrayList<OfferTileInterface> orderedTiles = new ArrayList<>();
//        orderedTiles.add(firstTile);
//
//        when(offerTrack.getTilesInOrder()).thenReturn(orderedTiles);
//        when(firstTile.isHam()).thenReturn(false);
//
//        boolean result = game.resolveFirstTileFoodBonus();
//
//        assertFalse(result);
//        verify(firstTile, never()).getPlayer();
//        verify(turnOrderTile, never()).setInFirstFreeSlot(any());
//    }
//    @Test
//    void resolveFirstTileFoodBonus_whenTileIsHamButNotBusy_returnsFalse() {
//        OfferTileInterface firstTile = mock(OfferTileInterface.class);
//
//        ArrayList<OfferTileInterface> orderedTiles = new ArrayList<>();
//        orderedTiles.add(firstTile);
//
//        when(offerTrack.getTilesInOrder()).thenReturn(orderedTiles);
//        when(firstTile.isHam()).thenReturn(true);
//        when(firstTile.isBusy()).thenReturn(false);
//
//        boolean result = game.resolveFirstTileFoodBonus();
//
//        assertFalse(result);
//        verify(firstTile, never()).getPlayer();
//        verify(turnOrderTile, never()).setInFirstFreeSlot(any());
//    }
//}