package it.polimi.ingsw.is26am41.Network.Server;

import it.polimi.ingsw.is26am41.Controller.Controller;
import it.polimi.ingsw.is26am41.Model.EndOfGameObserver;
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
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Server extends UnicastRemoteObject implements VirtualServer, EndOfGameObserver {

    private final Controller controller;
    private int nextGameId;
    record ClientInfo (String nickname, int gameID) {}
    private final Map<String, ClientInfo> clientInfoMap;
    private final Map<String, VirtualView> tokenToClientMap;
    private final Map<String, Integer> missedPingCount;
    private final Map<String, Boolean> waitingForPong;
    private final ScheduledExecutorService pinger = Executors.newSingleThreadScheduledExecutor();
    private final ExecutorService pingExecutor = Executors.newCachedThreadPool();
    private final ExecutorService executor;

    public Server() throws RemoteException {
        this(new Controller(), Executors.newSingleThreadExecutor());
    }

    Server(Controller controller, ExecutorService executor) throws RemoteException {
        super();
        this.clientInfoMap = new HashMap<>();
        this.controller = controller;
        this.tokenToClientMap = new HashMap<>();
        this.missedPingCount = new HashMap<>();
        this.waitingForPong = new HashMap<>();
        this.nextGameId = 0;
        this.executor = executor;
        pinger.scheduleAtFixedRate(this::pingAllClients, 5, 2, TimeUnit.SECONDS);
    }

    public static void main(String[] args) throws Exception {
        String hostname = args.length > 0 ? args[0] : "localhost";
        System.setProperty("java.rmi.server.hostname", hostname);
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

    private void pingAllClients() {
        List<Map.Entry<String, VirtualView>> snapshot;
        synchronized (tokenToClientMap) {
            snapshot = new ArrayList<>(tokenToClientMap.entrySet());
        }

        List<String> disconnected = new ArrayList<>();

        for (Map.Entry<String, VirtualView> entry : snapshot) {
            String token = entry.getKey();
            VirtualView client = entry.getValue();

            synchronized (tokenToClientMap) {
                if (!tokenToClientMap.containsKey(token)) continue;
                if (waitingForPong.getOrDefault(token, false)) {
                    int missed = missedPingCount.getOrDefault(token, 0) + 1;
                    missedPingCount.put(token, missed);
                    System.out.println("Missed ping " + missed + "/3 for client: " + token);
                    if (missed >= 3) {
                        disconnected.add(token);
                        continue;
                    }
                } else {
                    missedPingCount.put(token, 0);
                }
                waitingForPong.put(token, true);
            }

            pingExecutor.submit(() -> {
                try {
                    client.ping();
                } catch (RemoteException e) {
                }
            });
        }

        synchronized (tokenToClientMap) {
            for (String token : disconnected) {
                executor.submit(()-> handleDisconnection(token));
            }
        }
    }

    @Override
    public void pong(String token) throws RemoteException {
        synchronized (tokenToClientMap) {
            waitingForPong.put(token, false);
        }
    }

    private void handleDisconnection(String token) {
        System.out.println("[DISCONNECT] " + clientTag(token));
        missedPingCount.remove(token);
        waitingForPong.remove(token);

        if (clientInfoMap.containsKey(token)) {
            //terminate the game of disconnected client
            ClientInfo info = clientInfoMap.get(token);
            try {
                controller.endGame(info.gameID(), info.nickname());
            } catch (GameException e) {
                System.out.println("[DISCONNECT] FAIL " + clientTag(token) + " reason=" + e.getMessage());
            }
        }
        tokenToClientMap.remove(token);
    }

    private void handleQuitGame(String token) {
        System.out.println("[QUIT_GAME] " + clientTag(token));
        if (!clientInfoMap.containsKey(token)) {
            System.out.println("[QUIT_GAME] FAIL " + clientTag(token) + " reason=Not in a game.");
            try {
                tokenToClientMap.get(token).reportError(new GameException("Not in a game."));
            } catch (RemoteException r) { /* client disconnesso */ }
            return;
        }

        ClientInfo info = clientInfoMap.get(token);
        try {
            controller.endGame(info.gameID(), info.nickname());
        } catch (GameException e) {
            System.out.println("[QUIT_GAME] FAIL " + clientTag(token) + " reason=" + e.getMessage());
        }
    }

    @Override
    public void connect(VirtualView client) throws RemoteException {
        String token = UUID.randomUUID().toString();
        client.setToken(token);
        synchronized (tokenToClientMap) {
            tokenToClientMap.put(token, client);
            waitingForPong.put(token, false);
        }
        System.out.println("Client connected: " + token);
    }

    @Override
    public void createGame(String token, int numPlayers, String nickname, Totem totem) throws RemoteException {
        executor.submit(() -> {
            System.out.println("[CREATE_GAME] " + clientTag(token) + " nickname=" + nickname + " numPlayers=" + numPlayers + " totem=" + totem);
            if (clientInfoMap.containsKey(token)) {
                System.out.println("[CREATE_GAME] FAIL " + clientTag(token) + " reason=Already in a game.");
                try {
                    tokenToClientMap.get(token).reportError(new GameException("Already in a game."));
                } catch (RemoteException r) { /* client disconnesso */ }
                return;
            }
            try {
                int newGameId = nextGameId;
                controller.createGame(nickname, totem, numPlayers, newGameId, tokenToClientMap.get(token), this);
                clientInfoMap.put(token, new ClientInfo(nickname, newGameId));
                nextGameId++;
                System.out.println("[CREATE_GAME] OK " + clientTag(token));
            } catch (GameException e) {
                System.out.println("[CREATE_GAME] FAIL " + clientTag(token) + " reason=" + e.getMessage());
                try {
                    tokenToClientMap.get(token).reportError(e);
                } catch (RemoteException r) { /* client disconnesso */ }
            }
        });
    }

    @Override
    public void joinGame(String token, int gameId, String nickname, Totem totem) throws RemoteException {
        executor.submit(() -> {
            System.out.println("[JOIN_GAME] " + clientTag(token) + " nickname=" + nickname + " gameId=" + gameId + " totem=" + totem);
            if (clientInfoMap.containsKey(token)) {
                System.out.println("[JOIN_GAME] FAIL " + clientTag(token) + " reason=Already in a game.");
                try {
                    tokenToClientMap.get(token).reportError(new GameException("Already in a game."));
                } catch (RemoteException r) { /* client disconnesso */ }
                return;
            }
            try {
                controller.joinGame(gameId, nickname, totem, tokenToClientMap.get(token));
                clientInfoMap.put(token, new ClientInfo(nickname, gameId));
                System.out.println("[JOIN_GAME] OK " + clientTag(token));
            } catch (GameException e) {
                System.out.println("[JOIN_GAME] FAIL " + clientTag(token) + " reason=" + e.getMessage());
                try {
                    tokenToClientMap.get(token).reportError(e);
                } catch (RemoteException ex) { /* client disconnesso */ }
            }
        });
    }

    @Override
    public void placeTotem(String token, char tileId) throws RemoteException {
        executor.submit(() -> {
            System.out.println("[PLACE_TOTEM] " + clientTag(token) + " tileId=" + tileId);
            if (!clientInfoMap.containsKey(token)) {
                System.out.println("[PLACE_TOTEM] FAIL " + clientTag(token) + " reason=Join a game first.");
                try {
                    tokenToClientMap.get(token).reportError(new GameException("Join a game first."));
                } catch (RemoteException r) { /* client disconnesso */ }
                return;
            }
            try {
                controller.placeTotem(clientInfoMap.get(token).gameID(), clientInfoMap.get(token).nickname(), tileId);
            } catch (GameException e) {
                System.out.println("[PLACE_TOTEM] FAIL " + clientTag(token) + " reason=" + e.getMessage());
                try {
                    tokenToClientMap.get(token).reportError(e);
                } catch (RemoteException r) { /* client disconnesso */ }
            }
        });
    }

    @Override
    public void pickCard(String token, int cardId) throws RemoteException {
        executor.submit(() -> {
            System.out.println("[PICK_CARD] " + clientTag(token) + " cardId=" + cardId);
            if (!clientInfoMap.containsKey(token)) {
                System.out.println("[PICK_CARD] FAIL " + clientTag(token) + " reason=Join a game first.");
                try {
                    tokenToClientMap.get(token).reportError(new GameException("Join a game first."));
                } catch (RemoteException r) { /* client disconnesso */ }
                return;
            }
            try {
                controller.pickCard(clientInfoMap.get(token).gameID(), clientInfoMap.get(token).nickname(), cardId);
            } catch (GameException e) {
                System.out.println("[PICK_CARD] FAIL " + clientTag(token) + " reason=" + e.getMessage());
                try {
                    tokenToClientMap.get(token).reportError(e);
                } catch (RemoteException r) { /* client disconnesso */ }
            }
        });
    }

    @Override
    public void skipExtraPick(String token) throws RemoteException {
        executor.submit(() -> {
            System.out.println("[SKIP_EXTRA_PICK] " + clientTag(token));
            if (!clientInfoMap.containsKey(token)) {
                System.out.println("[SKIP_EXTRA_PICK] FAIL " + clientTag(token) + " reason=Join a game first.");
                try {
                    tokenToClientMap.get(token).reportError(new GameException("Join a game first."));
                } catch (RemoteException r) { /* client disconnesso */ }
                return;
            }
            try {
                controller.skipExtraPick(clientInfoMap.get(token).gameID(), clientInfoMap.get(token).nickname());
            } catch (GameException e) {
                System.out.println("[SKIP_EXTRA_PICK] FAIL " + clientTag(token) + " reason=" + e.getMessage());
                try {
                    tokenToClientMap.get(token).reportError(e);
                } catch (RemoteException r) { /* client disconnesso */ }
            }
        });
    }

    @Override
    public void onEndOfGame(int gameID) {
        List<String> tokensInGame = new ArrayList<>();
        for (Map.Entry<String, ClientInfo> entry : clientInfoMap.entrySet()) {
            if (entry.getValue().gameID == gameID) {
                tokensInGame.add(entry.getKey());
            }
        }

        System.out.println("[END_OF_GAME] gameId=" + gameID + " notifying " + tokensInGame.size() + " clients");

        for (String token : tokensInGame) {
            clientInfoMap.remove(token);
            VirtualView client = tokenToClientMap.get(token);
            try {
                client.showUpdate(new GameListEvent(controller.getGames(), false));
            } catch (RemoteException e) {
                /* client disconnected */
            }
        }
    }

    @Override
    public void getGames(String token) throws RemoteException {
        System.out.println("[GET_GAMES] " + clientTag(token));
        VirtualView client = tokenToClientMap.get(token);
        if (client != null) {
            client.showUpdate(new GameListEvent(controller.getGames(), false));
        }
    }

    @Override
    public void refreshGames(String token) throws RemoteException {
        System.out.println("[REFRESH_GAMES] " + clientTag(token));
        VirtualView client = tokenToClientMap.get(token);
        if (client != null) {
            client.showUpdate(new GameListEvent(controller.getGames(), true));
        }
    }

    @Override
    public void quitGame(String token) throws RemoteException {
        executor.submit(() -> handleQuitGame(token));
    }

    private String clientTag(String token) {
        ClientInfo info = clientInfoMap.get(token);
        if (info != null) {
            return "token=" + token + " nickname=" + info.nickname() + " gameId=" + info.gameID();
        }
        return "token=" + token;
    }
}
