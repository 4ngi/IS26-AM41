package it.polimi.ingsw.is26am41.Network;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.*;

import java.rmi.RemoteException;

public interface VirtualServer {

    //metodi controller

    void createGame(String token, int numPlayers, String nickname, Totem totem) throws RemoteException, CreateGameException;
    public void joinGame(String token,int gameId, String nickname, Totem totem) throws RemoteException, JoinGameException, GameNotFoundException;
    public void placeTotem(String token, char tileId) throws RemoteException, PlaceTotemException, GameNotFoundException, PlayerNotFoundException;
    public void pickCard(String token, int cardId, boolean isUpperRow) throws RemoteException, PickCardException, GameNotFoundException, PlayerNotFoundException;
}
