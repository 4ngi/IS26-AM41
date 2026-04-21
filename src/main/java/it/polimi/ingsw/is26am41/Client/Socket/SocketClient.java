package it.polimi.ingsw.is26am41.Client.Socket;

import it.polimi.ingsw.is26am41.Client.ClientActionsInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.CreateGameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.JoinGameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PlaceTotemException;
import it.polimi.ingsw.is26am41.Server.Socket.SocketVirtualView;
import it.polimi.ingsw.is26am41.Client.ClientModel;

import java.rmi.RemoteException;

public class SocketClient implements SocketVirtualView, ClientActionsInterface {

    private SocketClient() {};

    public static SocketClient connect(String host, ClientModel model) {
        return new SocketClient();
    }

    @Override
    public void createGame(int numPlayers, String nickname, Totem totem) throws CreateGameException {
    }
    @Override
    public void joinGame(int gameId, String nickname, Totem totem) throws JoinGameException {
    }
    @Override
    public void placeTotem(char tileId) throws PlaceTotemException {
    }
    @Override
    public void pickCard(int cardId, boolean isUpperRow) throws PickCardException {
    }
}
