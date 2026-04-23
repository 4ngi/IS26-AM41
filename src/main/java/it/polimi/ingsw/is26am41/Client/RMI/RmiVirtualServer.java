package it.polimi.ingsw.is26am41.Client.RMI;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.*;
import it.polimi.ingsw.is26am41.Network.VirtualServer;
import it.polimi.ingsw.is26am41.Server.RMI.RmiVirtualView;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface RmiVirtualServer extends VirtualServer, Remote {
    void connect(RmiVirtualView client) throws RemoteException;

    //metodi controller
    void createGame(String token, int numPlayers, String nickname, Totem totem) throws RemoteException, CreateGameException;

    void joinGame(String token, int gameId, String nickname, Totem totem) throws RemoteException, JoinGameException, GameNotFoundException;

    void placeTotem(String token, char tileId) throws RemoteException, PlaceTotemException, GameNotFoundException, PlayerNotFoundException;

    void pickCard(String token, int cardId, boolean isUpperRow) throws RemoteException, PickCardException, GameNotFoundException, PlayerNotFoundException;
}
