package it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings;


import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.Building;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

/**DESCRIPTION:
 * If at the end of your round (including the last round), when you move your Totem on the
 * Turn Order Tile, you place it in one space that brings a bonus in Food, take
 * 1 Additional food. If placed in the last space, pay for the Food and Building normally
 * */

public class TurnOrderTileFoodBonus extends Building {

    public TurnOrderTileFoodBonus(Era era, int id, int foodCost, int pointsPP) {
        super(era, id, foodCost, pointsPP);
    }

    @Override
    public void onEndRound(PlayerInterface player) {
        TurnOrderSlotInterface slot = player.getTribe().getCurrentSlot();
        if (slot == null) {
            throw new IllegalStateException("Player not in a slot");
        }
        if (slot.getHam() > 0) {
            player.addFood(1);
        }
    }
}