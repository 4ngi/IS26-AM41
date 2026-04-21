package it.polimi.ingsw.is26am41.Server.RMI;

import it.polimi.ingsw.is26am41.Network.VirtualView;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface RmiVirtualView extends Remote, VirtualView {
    @Override
    void showUpdate() throws RemoteException;
}
