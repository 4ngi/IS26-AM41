package it.polimi.ingsw.is26am41.Client.RMI;

import it.polimi.ingsw.is26am41.Server.RMI.RmiVirtualView;
import it.polimi.ingsw.is26am41.VirtualServer;

import java.rmi.RemoteException;

public interface RmiVirtualServer extends VirtualServer {
    void connect(RmiVirtualView client) throws RemoteException;

    //metodi controller
}
