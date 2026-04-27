//package it.polimi.ingsw.is26am41.Game.States;
//
//import it.polimi.ingsw.is26am41.Board.*;
//import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCardInterface;
//import it.polimi.ingsw.is26am41.Cards.Pickable;
//import it.polimi.ingsw.is26am41.Game.Game;
//import it.polimi.ingsw.is26am41.Player.PlayerInterface;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import java.util.ArrayList;
//
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.*;
//
//class PickCardStateTest {
//
//    private Game game;
//    private PickCardState state;
//
//    @BeforeEach
//    void setUp() {
//        game = mock(Game.class);
//        state = new PickCardState(game);
//    }
//
//    @Test
//    void entry_setsOrderInitializesPicksAndSetsFirstPlayer() {
//        OfferTrackInterface offerTrack = mock(OfferTrackInterface.class);
//        ArrayList<PlayerInterface> order = new ArrayList<>();
//
//        when(game.getOfferTrack()).thenReturn(offerTrack);
//        when(offerTrack.getOrder()).thenReturn(order);
//        when(game.resolveFirstTileFoodBonus()).thenReturn(false);
//
//        state.entry();
//
//        verify(game).setPlayersOrder(order);
//        verify(game).setCurrentPlayer(0);
//        verify(offerTrack).initPicks();
//    }
//
//    @Test
//    void entry_whenFirstTileFoodBonusIsResolved_movesToNextPlayer() {
//        OfferTrackInterface offerTrack = mock(OfferTrackInterface.class);
//        ArrayList<PlayerInterface> order = new ArrayList<>();
//
//        when(game.getOfferTrack()).thenReturn(offerTrack);
//        when(offerTrack.getOrder()).thenReturn(order);
//        when(game.resolveFirstTileFoodBonus()).thenReturn(true);
//
//        state.entry();
//
//        verify(game).setPlayersOrder(order);
//        verify(game).setCurrentPlayer(0);
//        verify(game).setCurrentPlayer(1);
//        verify(offerTrack).initPicks();
//    }
//
//    @Test
//    void managePickCard_movesCardAndRegistersPick() {
//        PlayerInterface player = mock(PlayerInterface.class, RETURNS_DEEP_STUBS);
//        Pickable card = mock(Pickable.class);
//        CardRowInterface row = mock(CardRowInterface.class);
//        OfferTrackInterface offerTrack = mock(OfferTrackInterface.class);
//        OfferTileInterface offerTile = mock(OfferTileInterface.class);
//
//        when(player.getTribe().getBuildings()).thenReturn(new ArrayList<>());
//        when(game.getOfferTrack()).thenReturn(offerTrack);
//        when(offerTrack.getTileByPlayer(player)).thenReturn(offerTile);
//        when(row.isUpperRow()).thenReturn(true);
//        when(row.isEmpty()).thenReturn(false);
//        when(offerTile.isDone()).thenReturn(false);
//
//        state.managePickCard(player, card, row);
//
//        verify(card).addToTribe(player);
//        verify(card).removeFromRow(row);
//        verify(offerTile).registerPick(true);
//        verify(game, never()).changeState(any());
//    }
//
//    @Test
//    void managePickCard_whenRowBecomesEmpty_clearsRemainingPicksForThatRow() {
//        PlayerInterface player = mock(PlayerInterface.class, RETURNS_DEEP_STUBS);
//        Pickable card = mock(Pickable.class);
//        CardRowInterface row = mock(CardRowInterface.class);
//        OfferTrackInterface offerTrack = mock(OfferTrackInterface.class);
//        OfferTileInterface offerTile = mock(OfferTileInterface.class);
//
//        when(player.getTribe().getBuildings()).thenReturn(new ArrayList<>());
//        when(game.getOfferTrack()).thenReturn(offerTrack);
//        when(offerTrack.getTileByPlayer(player)).thenReturn(offerTile);
//        when(row.isUpperRow()).thenReturn(false);
//        when(row.isEmpty()).thenReturn(true);
//        when(offerTile.isDone()).thenReturn(false);
//
//        state.managePickCard(player, card, row);
//
//        verify(offerTile).registerPick(false);
//        verify(game.getOfferTrack()).clearRemainingPicks(false);
//    }
//
//    @Test
//    void managePickCard_appliesOnCardAddedToAllBuildings() {
//        PlayerInterface player = mock(PlayerInterface.class, RETURNS_DEEP_STUBS);
//        Pickable card = mock(Pickable.class);
//        CardRowInterface row = mock(CardRowInterface.class);
//        OfferTrackInterface offerTrack = mock(OfferTrackInterface.class);
//        OfferTileInterface offerTile = mock(OfferTileInterface.class);
//
//        var building1 = mock(BuildingCardInterface.class);
//        var building2 = mock(BuildingCardInterface.class);
//        ArrayList<BuildingCardInterface> buildings = new ArrayList<>();
//        buildings.add(building1);
//        buildings.add(building2);
//
//        when(player.getTribe().getBuildings()).thenReturn(buildings);
//        when(game.getOfferTrack()).thenReturn(offerTrack);
//        when(offerTrack.getTileByPlayer(player)).thenReturn(offerTile);
//        when(row.isUpperRow()).thenReturn(true);
//        when(row.isEmpty()).thenReturn(false);
//        when(offerTile.isDone()).thenReturn(false);
//
//        state.managePickCard(player, card, row);
//
//        verify(building1).onCardAdded(card, player);
//        verify(building2).onCardAdded(card, player);
//    }
//
//    @Test
//    void managePickCard_whenTurnEnds_movesTotemBackGivesFoodAndAdvancesPlayer() {
//        PlayerInterface player = mock(PlayerInterface.class, RETURNS_DEEP_STUBS);
//        Pickable card = mock(Pickable.class);
//        CardRowInterface row = mock(CardRowInterface.class);
//        OfferTrackInterface offerTrack = mock(OfferTrackInterface.class);
//        OfferTileInterface offerTile = mock(OfferTileInterface.class);
//        TurnOrderTileInterface turnOrderTile = mock(TurnOrderTileInterface.class);
//        TurnOrderSlotInterface slot = mock(TurnOrderSlotInterface.class);
//
//        when(player.getTribe().getBuildings()).thenReturn(new ArrayList<>());
//        when(game.getOfferTrack()).thenReturn(offerTrack);
//        when(offerTrack.getTileByPlayer(player)).thenReturn(offerTile);
//        when(game.getTurnOrderTile()).thenReturn(turnOrderTile);
//        when(turnOrderTile.getSlotByPlayer(player)).thenReturn(slot);
//        when(slot.getFood()).thenReturn(3);
//        when(row.isUpperRow()).thenReturn(true);
//        when(row.isEmpty()).thenReturn(false);
//        when(offerTile.isDone()).thenReturn(true);
//        when(game.getNumPlayers()).thenReturn(3);
//
//        state.entry();
//        clearInvocations(game, offerTrack, turnOrderTile, offerTile, slot, card, row, player);
//
//        when(player.getTribe().getBuildings()).thenReturn(new ArrayList<>());
//        when(game.getOfferTrack()).thenReturn(offerTrack);
//        when(offerTrack.getTileByPlayer(player)).thenReturn(offerTile);
//        when(game.getTurnOrderTile()).thenReturn(turnOrderTile);
//        when(turnOrderTile.getSlotByPlayer(player)).thenReturn(slot);
//        when(slot.getFood()).thenReturn(3);
//        when(row.isUpperRow()).thenReturn(true);
//        when(row.isEmpty()).thenReturn(false);
//        when(offerTile.isDone()).thenReturn(true);
//        when(game.getNumPlayers()).thenReturn(3);
//
//        state.managePickCard(player, card, row);
//
//        verify(offerTile).clearOfferTile();
//        verify(turnOrderTile).setInFirstFreeSlot(player);
//        verify(player).addFood(3);
//        verify(game).setCurrentPlayer(1);
//        verify(game, never()).changeState(any());
//    }
//
//    @Test
//    void managePickCard_whenLastPlayerFinishes_changesToResolutionState() {
//        PlayerInterface player = mock(PlayerInterface.class, RETURNS_DEEP_STUBS);
//        Pickable card = mock(Pickable.class);
//        CardRowInterface row = mock(CardRowInterface.class);
//        OfferTrackInterface offerTrack = mock(OfferTrackInterface.class);
//        OfferTileInterface offerTile = mock(OfferTileInterface.class);
//        TurnOrderTileInterface turnOrderTile = mock(TurnOrderTileInterface.class);
//        TurnOrderSlotInterface slot = mock(TurnOrderSlotInterface.class);
//
//        when(player.getTribe().getBuildings()).thenReturn(new ArrayList<>());
//        when(game.getOfferTrack()).thenReturn(offerTrack);
//        when(offerTrack.getTileByPlayer(player)).thenReturn(offerTile);
//        when(game.getTurnOrderTile()).thenReturn(turnOrderTile);
//        when(turnOrderTile.getSlotByPlayer(player)).thenReturn(slot);
//        when(slot.getFood()).thenReturn(2);
//        when(row.isUpperRow()).thenReturn(true);
//        when(row.isEmpty()).thenReturn(false);
//        when(offerTile.isDone()).thenReturn(true);
//        when(game.getNumPlayers()).thenReturn(1);
//
//        state.entry();
//        clearInvocations(game, offerTrack, turnOrderTile, offerTile, slot, card, row, player);
//
//        when(player.getTribe().getBuildings()).thenReturn(new ArrayList<>());
//        when(game.getOfferTrack()).thenReturn(offerTrack);
//        when(offerTrack.getTileByPlayer(player)).thenReturn(offerTile);
//        when(game.getTurnOrderTile()).thenReturn(turnOrderTile);
//        when(turnOrderTile.getSlotByPlayer(player)).thenReturn(slot);
//        when(slot.getFood()).thenReturn(2);
//        when(row.isUpperRow()).thenReturn(true);
//        when(row.isEmpty()).thenReturn(false);
//        when(offerTile.isDone()).thenReturn(true);
//        when(game.getNumPlayers()).thenReturn(1);
//
//        state.managePickCard(player, card, row);
//
//        verify(game).changeState(any(ResolutionState.class));
//    }
//}