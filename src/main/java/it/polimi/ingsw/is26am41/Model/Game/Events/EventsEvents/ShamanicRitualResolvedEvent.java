package it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents;

import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Server.VirtualView;

import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;

public record ShamanicRitualResolvedEvent(
        Map<String, Integer> winners,
        Map<String, Integer> losers
) implements GameEventInterface {
    @Override public void accept(VirtualView v) throws RemoteException { v.showUpdate(this); }
}