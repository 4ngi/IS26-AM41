package it.polimi.ingsw.is26am41.Model.Game.Events;


import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.io.Serializable;
import java.rmi.RemoteException;

public interface GameEventInterface extends Serializable {
    void accept (VirtualView virtualView) throws RemoteException;

}
