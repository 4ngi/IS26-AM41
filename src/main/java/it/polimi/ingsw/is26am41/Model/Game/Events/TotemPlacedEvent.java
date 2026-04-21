package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.SlotClearedDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.TileBusyDTO;
import it.polimi.ingsw.is26am41.Network.VirtualView;

public record TotemPlacedEvent(
        String playerNickname,
        SlotClearedDTO clearedSlot,
        TileBusyDTO occupiedTile
) implements GameEventInterface {
    @Override
    public void accept(VirtualView v) throws Exception {
        v.showUpdate(this);
    }
}
