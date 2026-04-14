package it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings;

import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.Building;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

public class TurnOrderTileFoodBonus extends Building {

    public TurnOrderTileFoodBonus(Era era, int id, int foodCost, int PP) {
        super(era, id, foodCost, PP);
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
