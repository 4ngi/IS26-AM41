package it.polimi.ingsw.is26am41.Server;

import it.polimi.ingsw.is26am41.Client.RMI.RmiVirtualServer;
import it.polimi.ingsw.is26am41.Client.Socket.SocketVirtualServer;
import it.polimi.ingsw.is26am41.Controller.Controller;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.*;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Network.VirtualView;
import it.polimi.ingsw.is26am41.Server.RMI.RmiVirtualView;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Server extends UnicastRemoteObject implements RmiVirtualServer, SocketVirtualServer{

    record ClientInfo (String nickname, int gameID) {}
    private final Map<String, ClientInfo> clientInfoMap;
    private int nextGameId;
    private final Controller controller;
    private final ArrayList<VirtualView> clients;

    public Server() throws RemoteException {
        super();
        this.clientInfoMap = new HashMap<String, ClientInfo>();
        this.controller = new Controller();
        this.clients = new ArrayList<>();
        this.nextGameId = 0;
    }

    static void main(String[] args) throws Exception {
        Server server = new Server();
        //start RMI
        Registry registry = LocateRegistry.createRegistry(1234);
        registry.rebind("MesosServer", server);
        System.out.println("Server created");

        //start Socket
    }


    //RMI only: client registers itself
    @Override
    public void connect(RmiVirtualView client) throws RemoteException {
        clients.add(client);
        String token = UUID.randomUUID().toString();
        client.setToken(token);
    }


    @Override
    public void createGame(String token, int numPlayers, String nickname, Totem totem) throws CreateGameException {
        int newGameId = nextGameId++;

        controller.createGame(nickname, totem, numPlayers, newGameId);
        clientInfoMap.put(token, new ClientInfo(nickname, newGameId));
    }

    @Override
    public void joinGame(String token, int gameId, String nickname, Totem totem) throws JoinGameException, GameNotFoundException {
        controller.joinGame(gameId, nickname, totem);
        clientInfoMap.put(token, new ClientInfo(nickname, gameId));
    }
    @Override
    public void placeTotem(String token, char tileId) throws PlaceTotemException, GameNotFoundException, PlayerNotFoundException{
        controller.placeTotem(clientInfoMap.get(token).gameID(), clientInfoMap.get(token).nickname(), tileId);
    }
    @Override
    public void pickCard(String token, int cardId, boolean isUpperRow) throws PickCardException,  GameNotFoundException, PlayerNotFoundException{
        controller.pickCard(clientInfoMap.get(token).gameID(), clientInfoMap.get(token).nickname(), cardId, isUpperRow);
    }
}
