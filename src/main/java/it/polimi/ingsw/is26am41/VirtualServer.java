package it.polimi.ingsw.is26am41;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.CreateGameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.JoinGameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PlaceTotemException;

import java.rmi.RemoteException;

public interface VirtualServer {

    //metodi controller

    void createGame(String token, int numPlayers, String nickname, Totem totem) throws CreateGameException;
    public void joinGame(String token,int gameId, String nickname, Totem totem) throws JoinGameException;
    public void placeTotem(String token, char tileId) throws PlaceTotemException;
    public void pickCard(String token, int cardId, boolean isUpperRow) throws PickCardException;
}
