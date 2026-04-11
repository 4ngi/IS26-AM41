package it.polimi.ingsw.is26am41.Cards.Buildings.ConcreteBuildings;

import it.polimi.ingsw.is26am41.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCard;
import it.polimi.ingsw.is26am41.Enums.Era;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class TurnOrderTileFoodBonus extends BuildingCard {

    public TurnOrderTileFoodBonus(Era era, int id, int foodCost, int pointsPP) {
        super(era, id, foodCost, pointsPP);
    }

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
