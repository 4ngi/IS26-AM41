package it.polimi.ingsw.is26am41.Game.States;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Cards.*;
import it.polimi.ingsw.is26am41.Game.Game;
import it.polimi.ingsw.is26am41.Player.Totem;

import java.util.ArrayList;

public class WaitForPlayers extends GameState {

    public WaitForPlayers(Game context) {
        super(context);
    }

    @Override
    public void addPlayer(String nickname, Totem totem) {
        //add player to player list in game
        context.addPlayerToList(nickname, totem);
        context.notifyObservers();
        //if the right number of players has been reached, change state
        if (context.isLobbyFull()) {
            context.changeState(new PlaceTotemState(context));
        }

    }

    @Override
   public void exit() {
        //initialize upper and lower row from tribe deck and building deck
        //get number of players, decks and rows from context
        int numPlayers = context.getNumPlayers();
        TribeDeckInterface tribeDeck = context.getTribeDeck();
        CardRowInterface upperRow = context.getCardRow(true);
        CardRowInterface lowerRow = context.getCardRow(false);
        BuildingDeckInterface buildingDeckInterface = context.getBuildingDeck();
        //get card lists from tribe deck
        ArrayList<TribeCardInterface> upTribeCardInterfaces = tribeDeck.draw(numPlayers + 4);
        ArrayList<TribeCardInterface> lowTribeCardInterfaces = tribeDeck.draw(numPlayers + 1);
        //fill rows
        upperRow.refill(upTribeCardInterfaces);
        lowerRow.refill(lowTribeCardInterfaces);
        //get card list from building deck and refill upper row
        ArrayList<BuildingCardInterface> buildingCardInterfaces = buildingDeckInterface.revealEra(Era.FIRST);
        upperRow.refillBuildings(buildingCardInterfaces);

        context.notifyObservers();
    }
}
