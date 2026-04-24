package it.polimi.ingsw.is26am41.Server.RMI;

import it.polimi.ingsw.is26am41.Server.VirtualView;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface RmiVirtualView extends Remote, VirtualView {

    void setToken(String token) throws RemoteException;
}
