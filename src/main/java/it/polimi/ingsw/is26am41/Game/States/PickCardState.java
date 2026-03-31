package it.polimi.ingsw.is26am41.Game.States;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Cards.Pickable;
import it.polimi.ingsw.is26am41.Game.Game;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class PickCardState extends GameState {
    int currentPlayerIndex;

    public PickCardState(Game context) {
        super(context);
    }

    @Override
    public void entry() {
        //get players' order from offer track
        context.setPlayersOrder(context.getOfferTrack().getOrder());
        currentPlayerIndex = 0;
        context.setCurrentPlayer(currentPlayerIndex);

        //initialize remaining picks
        context.getOfferTrack().initPicks();

        //apply first tile food bonus, returns true if there was a player on the food tile
        if (context.resolveFirstTileFoodBonus()){
            //go to next player
            currentPlayerIndex++;
            context.setCurrentPlayer(currentPlayerIndex);
        }
    }


    @Override
    public void managePickCard(PlayerInterface player, Pickable card, CardRowInterface row) {
        //the controller has already validated that the card can be picked:
        // player is in turn, offer tile has remaining picks in the selected row, building isn't too expensive

        OfferTileInterface offerTile = context.getOfferTrack().getTileByPlayer(player);

        //move the card from row to tribe and decrement remaining picks in offer tile
        card.addToTribe(player);
        card.removeFromRow(row);
        offerTile.registerPick(row.isUpperRow());

        //use OnCardAdded effect of the player's buildings
        player.getTribe().getBuildings().forEach(b -> {
            b.onCardAdded(card);
        });

        //if the row is now empty, next players won't be able to pick from it
        if (row.isEmpty()) {
            context.getOfferTrack().clearRemainingPicks(row.isUpperRow());
        }

        //if the player's turn is over
        if (offerTile.isDone()) {
            //move totem back to turn order tile
            offerTile.clearOfferTile();
            context.getTurnOrderTile().setInFirstFreeSlot(player);
            //give the player the food corresponding to their slot
            player.addFood(context.getTurnOrderTile().getSlotByPlayer(player).getHam());
            //change current player
            currentPlayerIndex++;
            context.setCurrentPlayer(currentPlayerIndex);
            //change state
            if (currentPlayerIndex >= context.getNumPlayers()) {
                context.changeState(new ResolutionState(context));
            }
        }

    }

}
