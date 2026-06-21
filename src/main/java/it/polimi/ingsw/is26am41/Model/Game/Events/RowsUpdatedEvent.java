package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.RowDTO;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;

public record RowsUpdatedEvent(
        RowDTO upperRow,
        RowDTO lowerRow,
        Era currentEra,
        int currentRound,
        Era nextCardEra) implements GameEventInterface {
    @Override
    public void accept(VirtualView v) throws RemoteException {
        v.showUpdate(this);
    }
}

