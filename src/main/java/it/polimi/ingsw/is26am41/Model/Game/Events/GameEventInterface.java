package it.polimi.ingsw.is26am41.Model.Game.Events;


import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.io.Serializable;
import java.rmi.RemoteException;


/**
 * Defines an event that can be delivered to a virtual view.
 */
public interface GameEventInterface extends Serializable {
    /**
     * Delivers this event to the specified virtual view.
     *
     * @param virtualView the virtual view receiving the event
     * @throws RemoteException if the remote delivery cannot be completed
     */
    void accept (VirtualView virtualView) throws RemoteException;

}
