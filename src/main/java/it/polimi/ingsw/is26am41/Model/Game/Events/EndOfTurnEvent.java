package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.SlotClearedDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.SlotSetDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.TileBusyDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.TileFreedDTO;
import it.polimi.ingsw.is26am41.Network.VirtualView;

import java.rmi.RemoteException;
import java.util.Map;

public record EndOfTurnEvent (SlotSetDTO slot,
                              TileFreedDTO tile
) implements GameEventInterface {

    @Override
    public void accept(VirtualView v) throws RemoteException {
        v.showUpdate(this);
    }
}
