package it.polimi.ingsw.is26am41.Game.States;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Cards.Pickable;
import it.polimi.ingsw.is26am41.Game.Game;
import it.polimi.ingsw.is26am41.Player.Player;

public class PickCardState extends GameState {
    int currentPlayerIndex;

    public PickCardState(Game context) {
        super(context);
    }

    @Override
    public void entry() {
        //initialize players' order
        context.setPlayersOrder(context.getOfferTrack().getOrder());
        currentPlayerIndex = 0;
        context.setCurrentPlayer(currentPlayerIndex);

        //initialize remaining picks
        context.getOfferTrack().initPicks();

        //if the first tile is a ham tile and if there is a player on it then resolve the action
        OfferTileInterface first = context.getOfferTrack().getTilesInOrder().getFirst();
        if (first.isHam() && first.isBusy()){
            Player p = first.getPlayer();
            //first give him food
            p.addFood(3);
            //bring the totem back to turn order tile
            first.clearOfferTile();
            context.getTurnOrderTile().setInFirstFreeSlot(p); //setInFirstFreeSlot(player)
            //go to next player
            currentPlayerIndex++;
            context.setCurrentPlayer(currentPlayerIndex);
        }
    }


    @Override
    public void managePickCard(Player player, Pickable card, CardRowInterface row) {
        //the controller has already validated that the card can be picked:
        // player is in turn, offer tile has remaining picks in the selected row, building isn't too expensive

        OfferTileInterface offerTileInterface = context.getOfferTrack().getTileByPlayer(player);

        //move the card from row to tribe and decrement remaining picks in offer tile
        card.addToTribe(player);
        card.removeFromRow(row);
        offerTileInterface.registerPick(row.isUpperRow());

        //use OnCardAdded effect of the player's buildings
        player.getTribe().getBuildings().forEach(b -> {
            b.onCardAdded(card);
        });

        //if the row is now empty, next players won't be able to pick from it
        if (row.isEmpty()) {
            context.getOfferTrack().clearRemainingPicks(row.isUpperRow());
        }

        //if the player's turn is over
        if (offerTileInterface.isDone()) {
            //move totem back to turn order tile
            offerTileInterface.clearOfferTile();
            context.getTurnOrderTile().setInFirstFreeSlot(player);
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
