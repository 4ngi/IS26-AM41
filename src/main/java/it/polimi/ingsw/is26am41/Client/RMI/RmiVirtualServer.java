package it.polimi.ingsw.is26am41.Client.RMI;

import it.polimi.ingsw.is26am41.Server.RMI.RmiVirtualView;
import it.polimi.ingsw.is26am41.Network.VirtualServer;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface RmiVirtualServer extends Remote, VirtualServer {

    void connect(RmiVirtualView client) throws RemoteException;

    //metodi controller
}
