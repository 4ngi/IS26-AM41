package it.polimi.ingsw.is26am41.Client;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.*;

import java.rmi.RemoteException;

public interface ClientActionsInterface {

    void createGame(int numPlayers, String nickname, Totem totem) throws RemoteException;
    void joinGame(int gameId, String nickname, Totem totem) throws RemoteException;
    void placeTotem(char tileId) throws RemoteException;
    void pickCard(int cardId, boolean isUpperRow) throws RemoteException;
}
