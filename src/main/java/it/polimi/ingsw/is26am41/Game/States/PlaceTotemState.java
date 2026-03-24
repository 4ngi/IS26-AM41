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
        //initialize players order
        context.setPlayersOrder(context.getTurnOrderTile().getOrder());
        currentPlayerIndex = 0;
        context.setCurrentPlayer(currentPlayerIndex);
        //next round
        context.incRound();
    }

    @Override
    public void managePlaceTotem(Player player, OfferTile tile) {
        //remove player from slot in turn order tile
        context.getTurnOrderTile().getSlotByPlayer(player).clearOrderSlot(); //clearSlotOf(player)
        //add player to offer tile
        tile.setPlayer(player);
        //next player
        currentPlayerIndex++;
        context.setCurrentPlayer(currentPlayerIndex);

        if (currentPlayerIndex >= context.getNumPlayers()) {
            context.changeState(new PickCardState(context));
        }
    }
}
