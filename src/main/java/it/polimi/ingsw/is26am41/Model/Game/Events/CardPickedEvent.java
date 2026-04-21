package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.CardAcquiredDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.SlotSetDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.TileFreedDTO;
import it.polimi.ingsw.is26am41.Network.VirtualView;

import java.util.List;

public record CardPickedEvent(
        String playerNickname,
        List<CardAcquiredDTO> cardsAcquired,
        TileFreedDTO freedTile,
        SlotSetDTO slotSet
) implements GameEventInterface {
    @Override
    public void accept(VirtualView v) throws Exception {
        v.showUpdate(this);
    }
}
