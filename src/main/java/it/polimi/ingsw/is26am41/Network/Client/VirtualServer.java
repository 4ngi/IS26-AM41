package it.polimi.ingsw.is26am41.Network.Client;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface VirtualServer extends Remote {
    void connect(VirtualView client) throws RemoteException;

    //metodi controller
    void createGame(String token, int numPlayers, String nickname, Totem totem) throws RemoteException;

    void joinGame(String token, int gameId, String nickname, Totem totem) throws RemoteException;

    void placeTotem(String token, char tileId) throws RemoteException;

    void pickCard(String token, int cardId) throws RemoteException;

    void skipExtraPick(String token) throws RemoteException;

    void skipTurn(String token) throws RemoteException;

    void getGames(String token) throws RemoteException;

    void refreshGames(String token) throws RemoteException;

    void quitGame(String token) throws RemoteException;

    void getLeaderboard(String token, int numPlayers)  throws RemoteException;

    void pong(String token) throws RemoteException;
}
