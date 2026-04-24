package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.RowDTO;
import it.polimi.ingsw.is26am41.Network.VirtualView;

import java.rmi.RemoteException;
import java.util.ArrayList;

public record RowsUpdatedEvent(
        RowDTO upperRow,
        RowDTO lowerRow
) implements GameEventInterface {
    @Override
    public void accept(VirtualView v) throws RemoteException {
        v.showUpdate(this);
    }
}

