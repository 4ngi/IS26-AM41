package it.polimi.ingsw.is26am41.Game.States;

import it.polimi.ingsw.is26am41.Board.CardRow;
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
        CardRow upperRow = context.getCardRow(true);
        CardRow lowerRow = context.getCardRow(false);
        BuildingDeck buildingDeck = context.getBuildingDeck();
        //get card lists from tribe deck
        ArrayList<TribeCard> upTribeCards = tribeDeck.draw(numPlayers + 4);
        ArrayList<TribeCard> lowTribeCards = tribeDeck.draw(numPlayers + 1);
        //fill rows
        upperRow.refill(upTribeCards);
        lowerRow.refill(lowTribeCards);
        //get card list from building deck and refill upper row
        ArrayList<BuildingCard> buildingCards = buildingDeck.revealEra(Era.FIRST);
        upperRow.refillBuildings(buildingCards);

        context.notifyObservers();
    }
}
