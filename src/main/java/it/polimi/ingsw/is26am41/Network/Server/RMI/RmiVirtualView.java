package it.polimi.ingsw.is26am41.Network.Server.RMI;

import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface RmiVirtualView extends Remote, VirtualView {

    void setToken(String token) throws RemoteException;
}
