package it.polimi.ingsw.is26am41.Network.Client;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;

import java.rmi.RemoteException;

public interface ClientActionsInterface {

    void createGame(int numPlayers, String nickname, Totem totem) throws RemoteException;
    void joinGame(int gameId, String nickname, Totem totem) throws RemoteException;
    void placeTotem(char tileId) throws RemoteException;
    void pickCard(int cardId) throws RemoteException;
    void skipExtraPick() throws RemoteException;
    void skipTurn() throws RemoteException;

    void showGames() throws RemoteException;
    void refreshGames( ) throws RemoteException;

    void quitGame() throws RemoteException;

    void getLeaderboard(int numPlayers) throws RemoteException;
}
