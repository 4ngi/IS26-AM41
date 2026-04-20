package it.polimi.ingsw.is26am41.Client.Socket;

import it.polimi.ingsw.is26am41.Client.ClientActionsInterface;
import it.polimi.ingsw.is26am41.Server.Socket.SocketVirtualView;
import it.polimi.ingsw.is26am41.Client.ClientModel;

import java.rmi.RemoteException;

public class SocketClient implements SocketVirtualView, ClientActionsInterface {

    private SocketClient() {};

    public static SocketClient connect(String host, ClientModel model) {
        return new SocketClient();
    }

    @Override
    public void createGame(int numPlayers, String nickname) throws RemoteException {

    }
}
