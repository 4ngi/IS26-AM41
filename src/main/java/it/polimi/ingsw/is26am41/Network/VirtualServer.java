package it.polimi.ingsw.is26am41.Network;

import java.rmi.RemoteException;

public interface VirtualServer {

    //metodi controller
    void createGame(String token, int numPlayers, String nickname) throws RemoteException;
}
