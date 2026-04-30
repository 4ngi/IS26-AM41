package it.polimi.ingsw.is26am41.Network.Client;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.*;

import java.rmi.RemoteException;

public interface VirtualServer {

    //metodi controller

    void createGame(String token, int numPlayers, String nickname, Totem totem) throws RemoteException, CreateGameException;
    void joinGame(String token, int gameId, String nickname, Totem totem) throws RemoteException, JoinGameException, GameNotFoundException;
    void placeTotem(String token, char tileId) throws RemoteException, PlaceTotemException, GameNotFoundException, PlayerNotFoundException;
    void pickCard(String token, int cardId) throws RemoteException, PickCardException, GameNotFoundException, PlayerNotFoundException;
}
