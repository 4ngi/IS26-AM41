package it.polimi.ingsw.is26am41.Server;

import it.polimi.ingsw.is26am41.Client.RMI.RmiVirtualServer;
import it.polimi.ingsw.is26am41.Controller.Controller;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Network.VirtualView;
import it.polimi.ingsw.is26am41.Server.RMI.RmiVirtualView;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;

public class Server extends UnicastRemoteObject implements RmiVirtualServer {
    private final Controller controller;
    private final ArrayList<VirtualView> clients;

    public Server() throws RemoteException {
        super();
        this.controller = new Controller();
        this.clients = new ArrayList<>();
    }

    static void main() throws Exception {
        final String serverName = "MesosServer";
        //start rmi
        RmiVirtualServer server = new Server();
        Registry registry = LocateRegistry.createRegistry(1111);
        registry.rebind(serverName, server);

        //start socket

        System.out.println("Server bound");
    }


    //RMI only: client registers itself
    @Override
    public void connect(RmiVirtualView client) throws RemoteException {
        synchronized (clients) {
            clients.add(client);
        }
    }

    @Override
    public void createGame(String token, int numPlayers, String nickname) throws RemoteException {
        Totem totem = Totem.RED;
        controller.createGame(nickname, totem, numPlayers);
    }
}
