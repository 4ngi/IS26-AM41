package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Board.TurnOrderTile;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class TotemFood implements BuildingStrategy{
    // onEndRound get 1 Food if TurnOrderTile gets you food
    /*private final TurnOrderTile turnOrderTile;
    //private final int food;

    public TotemFood(TurnOrderTile tile) {
        this.turnOrderTile = tile;
        //this.food = food;
    }
    // se voglio tenere food, allora devo mettere nel json che add 1 food


    @Override
    public void onEndRound(PlayerInterface player) {
        TurnOrderSlotInterface slot = turnOrderTile.getSlotByPlayer(player);
        if (slot == null) {
            throw new IllegalStateException("Player has no slot in turn order tile");
        }
        if  (slot.getHam()>0) {
            player.addFood(1);
        }

    }*/
    @Override
    public void onEndRound(PlayerInterface player) {
        TurnOrderSlotInterface slot = player.getBContext().getCurrentSlot();
        if (slot == null) {
            throw new IllegalStateException("Player not in a slot");
        }
        if (slot.getHam() > 0) {
            player.addFood(1);
        }
    }
}