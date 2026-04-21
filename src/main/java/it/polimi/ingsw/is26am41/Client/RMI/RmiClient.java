package it.polimi.ingsw.is26am41.Client.RMI;

import it.polimi.ingsw.is26am41.Client.ClientActionsInterface;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Server.RMI.RmiVirtualView;
import it.polimi.ingsw.is26am41.Client.ClientModel;
import it.polimi.ingsw.is26am41.VirtualServer;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

public class RmiClient extends UnicastRemoteObject implements RmiVirtualView, ClientActionsInterface {

    private final RmiVirtualServer server;
    private final ClientModel model;
    private String token;

    private RmiClient(RmiVirtualServer server, ClientModel model) throws RemoteException {
        super();
        this.server = server;
        this.model = model;
    }

    public static RmiClient connect(String host, ClientModel model)
            throws RemoteException, NotBoundException {
        final String serverName = "MesosServer";
        Registry registry = LocateRegistry.getRegistry(host, 1234);
        RmiVirtualServer server = (RmiVirtualServer) registry.lookup(serverName);
        RmiClient client = new RmiClient(server, model);
        server.connect(client);
        return client;
    }

    @Override
    public void showUpdate(GameEventInterface event) throws RemoteException {
        model.update();
    }


    //metodi controller

    @Override
    public void createGame(int numPlayers, String nickname) throws RemoteException {
        server.createGame(token, numPlayers, nickname);
    }
}