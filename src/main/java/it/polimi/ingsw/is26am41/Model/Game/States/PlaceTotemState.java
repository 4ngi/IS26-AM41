package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Model.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Model.Exceptions.PlaceTotemException;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

public class PlaceTotemState extends GameState {

    private int currentPlayerIndex;

    public PlaceTotemState(Game context) {
        super(context);
    }

    @Override
    public void entry() {
        //next round
        context.incRound();
        //initialize players order if it's not the first round
        if (context.getCurrentRound() > 1) {context.setPlayersOrder(context.getTurnOrderTile().getOrder());}
        currentPlayerIndex = 0;
        context.setCurrentPlayer(currentPlayerIndex);
    }

    @Override
    public void managePlaceTotem(PlayerInterface player, OfferTileInterface tile) throws PlaceTotemException{

        if (player != context.getCurrentPlayer()) {
            throw new PlaceTotemException("It is not your turn.");
        }

        if (tile.isBusy()) {
            throw new PlaceTotemException("This offer tile is already occupied.");
        }

        //remove player from slot in turn order tile
        context.getTurnOrderTile().getSlotByPlayer(player).clearOrderSlot();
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
