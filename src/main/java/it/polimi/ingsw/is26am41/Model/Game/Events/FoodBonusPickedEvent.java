package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.SlotSetDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.TileFreedDTO;
import it.polimi.ingsw.is26am41.Network.VirtualView;

public record FoodBonusPickedEvent(
        String playerNickname,
        int foodGained,
        TileFreedDTO freedTile,
        SlotSetDTO slotSet
) implements GameEventInterface {
    @Override
    public void accept(VirtualView v) throws Exception {
        v.showUpdate(this);
    }
}