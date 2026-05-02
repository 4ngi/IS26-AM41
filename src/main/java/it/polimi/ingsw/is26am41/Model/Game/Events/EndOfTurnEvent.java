package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.SlotSetDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.TileFreedDTO;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;

public record EndOfTurnEvent (SlotSetDTO slot,
                              TileFreedDTO tile,
                              boolean isLastOfRound // if it's last of the round and before an event
) implements GameEventInterface {

    @Override
    public void accept(VirtualView v) throws RemoteException {
        v.showUpdate(this);
    }
}
