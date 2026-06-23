package it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents;

import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;
import java.util.Map;


/**
 * Represents the result of resolving a sustenance event.
 *
 * @param ppLosses the prestige point losses associated with each player
 * @param foodLosses the food losses associated with each player
 */
public record SustenanceResolvedEvent(
        Map<String, Integer> ppLosses,
        Map<String, Integer> foodLosses
) implements GameEventInterface {
    /**
     * Sends this event update to the specified virtual view.
     *
     * @param v the virtual view receiving the update
     * @throws RemoteException if the remote update cannot be delivered
     */
    @Override public void accept(VirtualView v) throws RemoteException { v.showUpdate(this); }
}