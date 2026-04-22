package it.polimi.ingsw.is26am41.Client;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.*;

import java.rmi.RemoteException;

public interface ClientActionsInterface {

    void createGame(int numPlayers, String nickname, Totem totem) throws CreateGameException, RemoteException;
    void joinGame(int gameId, String nickname, Totem totem) throws JoinGameException, RemoteException, GameNotFoundException, PlayerNotFoundException;
    void placeTotem(char tileId) throws PlaceTotemException, RemoteException, GameNotFoundException, PlayerNotFoundException;
    void pickCard(int cardId, boolean isUpperRow) throws PickCardException, RemoteException, GameNotFoundException, PlayerNotFoundException;
}
