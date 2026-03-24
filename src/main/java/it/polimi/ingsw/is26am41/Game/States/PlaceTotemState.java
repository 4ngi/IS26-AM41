package it.polimi.ingsw.is26am41.Game.States;

import it.polimi.ingsw.is26am41.Board.OfferTile;
import it.polimi.ingsw.is26am41.Board.TurnOrderTile;
import it.polimi.ingsw.is26am41.Game.Game;
import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.Totem;

import java.util.ArrayList;

public class PlaceTotemState extends GameState {

    private int currentPlayerIndex;

    public PlaceTotemState(Game context) {
        super(context);
    }

    @Override
    public void entry() {
        context.setPlayersOrder(context.getTurnOrderTile().getOrder());
        currentPlayerIndex = 0;
        context.incRound();
        context.notifyObservers();
    }

    @Override
    public void managePlaceTotem(Player player, OfferTile tile) {

        context.getTurnOrderTile().freeSlot(player);
        tile.setTotem(player);
        currentPlayerIndex++;
        context.setCurrentPlayer(currentIndex);
        context.notifyObservers();

        if (currentPlayerIndex >= context.getNumPlayers()) {
            context.changeState(new PickCardState(context));
        }
    }
}
