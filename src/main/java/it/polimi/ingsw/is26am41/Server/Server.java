package it.polimi.ingsw.is26am41.Server;

import it.polimi.ingsw.is26am41.Client.RMI.RmiVirtualServer;
import it.polimi.ingsw.is26am41.Client.Socket.SocketVirtualServer;
import it.polimi.ingsw.is26am41.Controller.Controller;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Server.RMI.RmiVirtualView;
import it.polimi.ingsw.is26am41.VirtualView;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;

public class Server extends UnicastRemoteObject implements RmiVirtualServer, SocketVirtualServer{
    private final Controller controller;
    private final ArrayList<VirtualView> clients;

    public Server() throws RemoteException {
        super();
        this.controller = new Controller();
        this.clients = new ArrayList<>();
    }

    static void main(String[] args) throws Exception {
        Server server = new Server();
        //start RMI
        Registry registry = LocateRegistry.createRegistry(1234);
        registry.rebind("MesosServer", server);

        //start Socket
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
