package it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents;

import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;
import java.util.Map;


/**
 * Represents the result of resolving a hunt event.
 *
 * @param ppGains the prestige point gains associated with each player
 * @param foodGains the food gains associated with each player
 */
public record HuntResolvedEvent(
        Map<String, Integer> ppGains,
        Map<String, Integer> foodGains
) implements GameEventInterface {
    /**
     * Sends this event update to the specified virtual view.
     *
     * @param v the virtual view receiving the update
     * @throws RemoteException if the remote update cannot be delivered
     */
    @Override public void accept(VirtualView v) throws RemoteException { v.showUpdate(this); }
}