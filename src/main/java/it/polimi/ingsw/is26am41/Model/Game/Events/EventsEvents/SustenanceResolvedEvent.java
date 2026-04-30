package it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents;

import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;
import java.util.Map;

public record SustenanceResolvedEvent(
        Map<String, Integer> ppLosses,
        Map<String, Integer> foodLosses
) implements GameEventInterface {
    @Override public void accept(VirtualView v) throws RemoteException { v.showUpdate(this); }
}