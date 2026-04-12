//package it.polimi.ingsw.is26am41.Game.States;
//
//import it.polimi.ingsw.is26am41.Board.CardRowInterface;
//import it.polimi.ingsw.is26am41.Cards.*;
//import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCardInterface;
//import it.polimi.ingsw.is26am41.Cards.Decks.BuildingDeckInterface;
//import it.polimi.ingsw.is26am41.Cards.Decks.TribeDeckInterface;
//import it.polimi.ingsw.is26am41.Cards.Events.EventCardInterface;
//import it.polimi.ingsw.is26am41.Enums.Era;
//import it.polimi.ingsw.is26am41.Game.Game;
//import it.polimi.ingsw.is26am41.Player.PlayerInterface;
//import it.polimi.ingsw.is26am41.Player.MyTribeInterface;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import java.util.ArrayList;
//import java.util.List;
//
//import static org.mockito.Mockito.*;
//
//class ResolutionStateTest {
//
//    private Game game;
//    private ResolutionState state;
//
//    private CardRowInterface lowerRow;
//    private CardRowInterface upperRow;
//    private TribeDeckInterface tribeDeck;
//    private BuildingDeckInterface buildingDeck;
//
//    @BeforeEach
//    void setUp() {
//        game = mock(Game.class);
//        state = new ResolutionState(game);
//
//        lowerRow = mock(CardRowInterface.class);
//        upperRow = mock(CardRowInterface.class);
//        tribeDeck = mock(TribeDeckInterface.class);
//        buildingDeck = mock(BuildingDeckInterface.class);
//
//        when(game.getCardRow(false)).thenReturn(lowerRow);
//        when(game.getCardRow(true)).thenReturn(upperRow);
//        when(game.getTribeDeck()).thenReturn(tribeDeck);
//        when(game.getBuildingDeck()).thenReturn(buildingDeck);
//    }
//
//    @Test
//    void entry_whenEraChanges_updatesEraAndBuildings() {
//        when(lowerRow.getEventRow()).thenReturn(new ArrayList<>());
//        when(game.getPlayers()).thenReturn(new ArrayList<>());
//
//        TribeCardInterface tribeCard1 = mock(TribeCardInterface.class);
//        TribeCardInterface tribeCard2 = mock(TribeCardInterface.class);
//        ArrayList<TribeCardInterface> newRow = new ArrayList<>(List.of(tribeCard1, tribeCard2));
//
//        when(game.getNumPlayers()).thenReturn(2);
//        when(tribeDeck.draw(6)).thenReturn(newRow);
//
//        // 1st and 2nd calls are for anyMatch; 3rd call is for revealEra(...)
//        when(game.getCurrentEra()).thenReturn(Era.FIRST, Era.FIRST, Era.SECOND);
//
//        when(tribeCard1.getEra()).thenReturn(Era.FIRST);
//        when(tribeCard2.getEra()).thenReturn(Era.SECOND);
//
//        ArrayList<BuildingCardInterface> revealedBuildings = new ArrayList<>();
//        when(buildingDeck.revealEra(Era.SECOND)).thenReturn(revealedBuildings);
//
//        when(game.getCurrentRound()).thenReturn(4);
//
//        state.entry();
//
//        verify(game).setCurrentEra(Era.SECOND);
//        verify(lowerRow).clearLowerRowBuildings();
//        verify(upperRow).shiftBuildings(lowerRow);
//        verify(buildingDeck).revealEra(Era.SECOND);
//        verify(upperRow).refillBuildings(revealedBuildings);
//
//        verify(game).changeState(any(PlaceTotemState.class));
//    }
//
//    @Test
//    void entry_resolvesAllEventsAndUpdatesRowsWithoutEraChange() {
//        EventCardInterface event1 = mock(EventCardInterface.class);
//        EventCardInterface event2 = mock(EventCardInterface.class);
//
//        ArrayList<EventCardInterface> events = new ArrayList<>(List.of(event1, event2));
//        when(lowerRow.getEventRow()).thenReturn(events);
//
//        ArrayList<PlayerInterface> players = new ArrayList<>();
//        when(game.getPlayers()).thenReturn(players);
//
//        TribeCardInterface tribeCard1 = mock(TribeCardInterface.class);
//        TribeCardInterface tribeCard2 = mock(TribeCardInterface.class);
//        ArrayList<TribeCardInterface> newRow = new ArrayList<>(List.of(tribeCard1, tribeCard2));
//
//        when(game.getNumPlayers()).thenReturn(3);
//        when(tribeDeck.draw(7)).thenReturn(newRow);
//        when(game.getCurrentEra()).thenReturn(Era.FIRST);
//        when(tribeCard1.getEra()).thenReturn(Era.FIRST);
//        when(tribeCard2.getEra()).thenReturn(Era.FIRST);
//
//        when(game.getCurrentRound()).thenReturn(5);
//        when(game.getPlayers()).thenReturn(new ArrayList<>());
//
//        state.entry();
//
//        verify(event1).resolveEvent(players);
//        verify(event2).resolveEvent(players);
//
//        verify(lowerRow).clearLowerRowTribeCards();
//        verify(upperRow).shiftRow(lowerRow);
//        verify(upperRow).refill(newRow);
//
//        verify(game, never()).setCurrentEra(any());
//        verify(lowerRow, never()).clearLowerRowBuildings();
//        verify(upperRow, never()).shiftBuildings(any());
//        verify(buildingDeck, never()).revealEra(any());
//
//        verify(game).changeState(any(PlaceTotemState.class));
//    }
//
//    @Test
//    void entry_appliesOnEndRoundToAllBuildingsOfAllPlayers() {
//        when(lowerRow.getEventRow()).thenReturn(new ArrayList<>());
//
//        TribeCardInterface tribeCard = mock(TribeCardInterface.class);
//        ArrayList<TribeCardInterface> newRow = new ArrayList<>(List.of(tribeCard));
//
//        when(game.getNumPlayers()).thenReturn(1);
//        when(tribeDeck.draw(5)).thenReturn(newRow);
//        when(game.getCurrentEra()).thenReturn(Era.FIRST);
//        when(tribeCard.getEra()).thenReturn(Era.FIRST);
//
//        BuildingCardInterface building1 = mock(BuildingCardInterface.class);
//        BuildingCardInterface building2 = mock(BuildingCardInterface.class);
//
//        ArrayList<BuildingCardInterface> buildings = new ArrayList<>(List.of(building1, building2));
//
//        MyTribeInterface tribe = mock(MyTribeInterface.class);
//        when(tribe.getBuildings()).thenReturn(buildings);
//
//        PlayerInterface player = mock(PlayerInterface.class);
//        when(player.getTribe()).thenReturn(tribe);
//
//        ArrayList<PlayerInterface> players = new ArrayList<>(List.of(player));
//        when(game.getPlayers()).thenReturn(players);
//
//        when(game.getCurrentRound()).thenReturn(3);
//
//        state.entry();
//
//        //verify(building1).onEndRound();
//        //verify(building2).onEndRound();
//    }
//
//    @Test
//    void entry_whenCurrentRoundIsLessThan10_changesToPlaceTotemState() {
//        when(lowerRow.getEventRow()).thenReturn(new ArrayList<>());
//        when(game.getPlayers()).thenReturn(new ArrayList<>());
//
//        TribeCardInterface tribeCard = mock(TribeCardInterface.class);
//        ArrayList<TribeCardInterface> newRow = new ArrayList<>(List.of(tribeCard));
//
//        when(game.getNumPlayers()).thenReturn(1);
//        when(tribeDeck.draw(5)).thenReturn(newRow);
//        when(game.getCurrentEra()).thenReturn(Era.FIRST);
//        when(tribeCard.getEra()).thenReturn(Era.FIRST);
//
//        when(game.getCurrentRound()).thenReturn(9);
//
//        state.entry();
//
//        verify(game).changeState(any(PlaceTotemState.class));
//    }
//
//    @Test
//    void entry_whenCurrentRoundIs10_changesToEndState() {
//        when(lowerRow.getEventRow()).thenReturn(new ArrayList<>());
//        when(game.getPlayers()).thenReturn(new ArrayList<>());
//
//        TribeCardInterface tribeCard = mock(TribeCardInterface.class);
//        ArrayList<TribeCardInterface> newRow = new ArrayList<>(List.of(tribeCard));
//
//        when(game.getNumPlayers()).thenReturn(1);
//        when(tribeDeck.draw(5)).thenReturn(newRow);
//        when(game.getCurrentEra()).thenReturn(Era.FIRST);
//        when(tribeCard.getEra()).thenReturn(Era.FIRST);
//
//        when(game.getCurrentRound()).thenReturn(10);
//
//        state.entry();
//
//        verify(game).changeState(any(End.class));
//    }
//}