package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.SlotClearedDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.TileBusyDTO;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.io.Serializable;
import java.rmi.RemoteException;

public record TotemPlacedEvent(
        String playerNickname,
        SlotClearedDTO clearedSlot,
        TileBusyDTO occupiedTile
) implements GameEventInterface, Serializable {
    @Override
    public void accept(VirtualView v) throws RemoteException {
        v.showUpdate(this);
    }
}
