package it.polimi.ingsw.is26am41.Client;

import java.rmi.RemoteException;

public interface ClientActionsInterface {


    void createGame(int numPlayers, String nickname) throws RemoteException;
}
