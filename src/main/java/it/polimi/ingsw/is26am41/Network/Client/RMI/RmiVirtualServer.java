package it.polimi.ingsw.is26am41.Network.Client.RMI;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Network.Client.VirtualServer;
import it.polimi.ingsw.is26am41.Network.Server.RMI.RmiVirtualView;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface RmiVirtualServer extends VirtualServer, Remote {
    void connect(RmiVirtualView client) throws RemoteException;

    //metodi controller
    void createGame(String token, int numPlayers, String nickname, Totem totem) throws RemoteException;

    void joinGame(String token, int gameId, String nickname, Totem totem) throws RemoteException;

    void placeTotem(String token, char tileId) throws RemoteException;

    void pickCard(String token, int cardId) throws RemoteException;

    void skipExtraPick(String token) throws RemoteException;
}
