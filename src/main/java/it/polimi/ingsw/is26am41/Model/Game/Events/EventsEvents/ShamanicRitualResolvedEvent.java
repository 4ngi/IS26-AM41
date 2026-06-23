package it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents;

import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;
import java.util.Map;


/**
 * Represents the result of resolving a shamanic ritual event.
 *
 * @param winners the prestige point gains assigned to winning players
 * @param losers the prestige point changes assigned to losing players
 */
public record ShamanicRitualResolvedEvent(
        Map<String, Integer> winners,
        Map<String, Integer> losers
) implements GameEventInterface {
    /**
     * Sends this event update to the specified virtual view.
     *
     * @param v the virtual view receiving the update
     * @throws RemoteException if the remote update cannot be delivered
     */
    @Override public void accept(VirtualView v) throws RemoteException { v.showUpdate(this); }
}