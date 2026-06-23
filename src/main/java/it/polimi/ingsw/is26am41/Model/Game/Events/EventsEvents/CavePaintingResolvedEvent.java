package it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents;

import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;
import java.util.Map;


/**
 * Represents the result of resolving a cave painting event.
 *
 * @param ppChanges the prestige point changes associated with each player
 */
public record CavePaintingResolvedEvent(
        Map<String, Integer> ppChanges
) implements GameEventInterface {
    /**
     * Sends this event update to the specified virtual view.
     *
     * @param v the virtual view receiving the update
     * @throws RemoteException if the remote update cannot be delivered
     */
    @Override public void accept(VirtualView v) throws RemoteException { v.showUpdate(this); }
}