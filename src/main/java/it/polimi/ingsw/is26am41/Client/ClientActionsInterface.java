package it.polimi.ingsw.is26am41.Client;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.CreateGameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.JoinGameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PlaceTotemException;

import java.rmi.RemoteException;

public interface ClientActionsInterface {

    void createGame(int numPlayers, String nickname, Totem totem) throws CreateGameException, RemoteException;
    void joinGame(int gameId, String nickname, Totem totem) throws JoinGameException, RemoteException;
    void placeTotem(char tileId) throws PlaceTotemException, RemoteException;
    void pickCard(int cardId, boolean isUpperRow) throws PickCardException, RemoteException;
}
