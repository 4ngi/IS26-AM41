package it.polimi.ingsw.is26am41.Network.Server;

import it.polimi.ingsw.is26am41.Controller.Controller;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameListEvent;
import it.polimi.ingsw.is26am41.Network.Client.VirtualServer;

import java.net.ServerSocket;
import java.net.Socket;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server extends UnicastRemoteObject implements VirtualServer {

    private final Controller controller;
    private int nextGameId;
    record ClientInfo (String nickname, int gameID) {}
    private final Map<String, ClientInfo> clientInfoMap;
    private final Map<String, VirtualView> tokenToClientMap;

    private final ExecutorService executor;


    public Server() throws RemoteException {
        this(new Controller(), Executors.newSingleThreadExecutor());
    }

    Server(Controller controller, ExecutorService executor) throws RemoteException {
        super();
        this.clientInfoMap = new HashMap<>();
        this.controller = controller;
        this.tokenToClientMap = new HashMap<>();
        this.nextGameId = 0;
        this.executor = executor;
    }

    static void main(String[] args) throws Exception {
        /*String hostname = args.length > 0 ? args[0] : "localhost";
        */
        System.setProperty("java.rmi.server.hostname", "172.20.10.5");

        Server server = new Server();
        //start RMI
        Registry registry = LocateRegistry.createRegistry(1234);
        registry.rebind("MesosServer", server);
        System.out.println("Server created");

        //start Socket
        ServerSocket listenerSocket = new ServerSocket(1235);

        new Thread(() -> {
            while (true) {
                try {
                    Socket socket = listenerSocket.accept(); //waiting for a client socket
                    SocketClientHandler handler = new SocketClientHandler(socket, server);
                    new Thread(handler).start();
                } catch (Exception e) {
                    System.out.println("Socket error: " + e.getMessage());
                }
            }
        }).start();
    }


    //RMI only: client registers itself
    @Override
    public void connect(VirtualView client) throws RemoteException {
        String token = UUID.randomUUID().toString();
        client.setToken(token);
        synchronized (tokenToClientMap) {
            tokenToClientMap.put(token, client);
        }
        System.out.println("Client connected: " + token);
    }

//    //Socket
//    public String connectSocket(VirtualView client) {
//        String token = UUID.randomUUID().toString();
//
//        synchronized (tokenToClientMap) {
//            tokenToClientMap.put(token, client);
//        }
//        return token;
//    }
    @Override
    public void createGame(String token, int numPlayers, String nickname, Totem totem) throws RemoteException {
        executor.submit(() -> {
            if (clientInfoMap.containsKey(token)) {
                try {
                    tokenToClientMap.get(token).reportError(new GameException("Already in a game."));
                } catch (RemoteException r) { /* client disconnesso */ }
                return;
            }
            try {
                int newGameId = nextGameId;
                controller.createGame(nickname, totem, numPlayers, newGameId, tokenToClientMap.get(token));
                clientInfoMap.put(token, new ClientInfo(nickname, newGameId));
                nextGameId++;
            } catch (GameException e) {
                try {
                    VirtualView client = tokenToClientMap.get(token);
                    client.reportError(e);
                } catch (RemoteException r) { /* client disconnesso */ }
            }
        });
    }

    @Override
    public void joinGame(String token, int gameId, String nickname, Totem totem) throws RemoteException {
        executor.submit(() -> {
            if (clientInfoMap.containsKey(token)) {
                try {
                    tokenToClientMap.get(token).reportError(new GameException("Already in a game."));
                } catch (RemoteException r) { /* client disconnesso */ }
                return;
            }
            try {
                controller.joinGame(gameId, nickname, totem, tokenToClientMap.get(token));
                clientInfoMap.put(token, new ClientInfo(nickname, gameId));
            } catch (GameException e) {
                System.out.println(e.getMessage());
                try {
                    tokenToClientMap.get(token).reportError(e);
                    System.out.println("exception sent to client");
                } catch (RemoteException ex) {
                    System.out.println(ex.getMessage());
                }
            }
        });
    }

    @Override
    public void placeTotem(String token, char tileId) throws RemoteException {
        executor.submit(() -> {
            if (!clientInfoMap.containsKey(token)) {
                try {
                    tokenToClientMap.get(token).reportError(new GameException("Join a game first."));
                } catch (RemoteException r) { /* client disconnesso */ }
                return;
            }
            try {
                controller.placeTotem(clientInfoMap.get(token).gameID(), clientInfoMap.get(token).nickname(), tileId);
            } catch (GameException e) {
                try {
                    tokenToClientMap.get(token).reportError(e);
                } catch (RemoteException r) { /* client disconnesso */ }
            }
        });
    }
    @Override
    public void pickCard(String token, int cardId) throws RemoteException {
        executor.submit(() -> {
            if (!clientInfoMap.containsKey(token)) {
                try {
                    tokenToClientMap.get(token).reportError(new GameException("Join a game first."));
                } catch (RemoteException r) { /* client disconnesso */ }
                return;
            }
            try {
                controller.pickCard(clientInfoMap.get(token).gameID(),
                        clientInfoMap.get(token).nickname(), cardId);
            } catch (GameException e) {
                try {
                    tokenToClientMap.get(token).reportError(e);
                } catch (RemoteException r) { /* client disconnesso */ }
            }
        });
    }

    @Override
    public void skipExtraPick(String token) throws RemoteException {
        executor.submit(() -> {
            if (!clientInfoMap.containsKey(token)) {
                try {
                    tokenToClientMap.get(token).reportError(new GameException("Join a game first."));
                } catch (RemoteException r) { /* client disconnesso */ }
                return;
            }
            try {
                controller.skipExtraPick(clientInfoMap.get(token).gameID(), clientInfoMap.get(token).nickname());
            } catch (GameException e) {
                try {
                    tokenToClientMap.get(token).reportError(e);
                } catch (RemoteException r) { /* client disconnesso */ }
            }
        });
    }

    @Override
    public void getGames(String token) throws RemoteException {
        VirtualView client = tokenToClientMap.get(token);
        client.showUpdate(new GameListEvent(controller.getGames(), false));
    }

    @Override
    public void refreshGames(String token) throws RemoteException {
        VirtualView client = tokenToClientMap.get(token);
        client.showUpdate(new GameListEvent(controller.getGames(), true));
    }
}
