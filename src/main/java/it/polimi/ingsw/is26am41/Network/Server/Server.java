package it.polimi.ingsw.is26am41.Network.Server;

import it.polimi.ingsw.is26am41.Controller.Controller;
import it.polimi.ingsw.is26am41.Database.LeaderboardEntry;
import it.polimi.ingsw.is26am41.Model.EndOfGameObserver;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEndedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameListEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.LeaderboardEvent;
import it.polimi.ingsw.is26am41.Network.Client.VirtualServer;

import java.net.ServerSocket;
import java.net.Socket;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class Server extends UnicastRemoteObject implements VirtualServer, EndOfGameObserver {

    private final Controller controller;
    private final AtomicInteger nextGameId = new AtomicInteger(0);

    record ClientInfo(String nickname, int gameID) {}

    enum PongState { WAITING, RECEIVED }

    record PingState(AtomicInteger missedCount, AtomicReference<PongState> pongState) {
        static PingState fresh() {
            return new PingState(new AtomicInteger(0), new AtomicReference<>(PongState.RECEIVED));
        }
    }

    private final ConcurrentHashMap<String, ClientInfo> clientInfoMap    = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, VirtualView> tokenToClientMap = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, PingState>  pingStateMap     = new ConcurrentHashMap<>();

    private final ExecutorService          controllerExecutor = Executors.newSingleThreadExecutor();
    private final ExecutorService          networkExecutor    = Executors.newCachedThreadPool();
    private final ScheduledExecutorService pinger             = Executors.newSingleThreadScheduledExecutor();

    /**
     * Creates a server with a new game controller.
     *
     * @throws RemoteException if the remote server object cannot be exported
     */
    public Server() throws RemoteException {
        this(new Controller());
    }

    /**
     * Creates a server using the specified game controller.
     *
     * @param controller controller used to manage game sessions
     * @throws RemoteException if the remote server object cannot be exported
     */
    Server(Controller controller) throws RemoteException {
        super();
        this.controller = controller;
        pinger.scheduleAtFixedRate(this::pingAllClients, 5, 2, TimeUnit.SECONDS);
    }

    /**
     * Starts the RMI registry, binds the server, and accepts socket client connections.
     *
     * @param args optional first argument specifying the server hostname
     * @throws Exception if the server cannot be initialized
     */
    public static void main(String[] args) throws Exception {
        String hostname = args.length > 0 ? args[0] : "localhost";
        System.setProperty("java.rmi.server.hostname", hostname);
        Server server = new Server();
        Registry registry = LocateRegistry.createRegistry(1234);
        registry.rebind("MesosServer", server);
        System.out.println("Server created");

        ServerSocket listenerSocket = new ServerSocket(1235);
        new Thread(() -> {
            while (true) {
                try {
                    Socket socket = listenerSocket.accept();
                    new Thread(new SocketClientHandler(socket, server)).start();
                } catch (Exception e) {
                    System.out.println("Socket error: " + e.getMessage());
                }
            }
        }).start();
    }

    // -------------------------------------------------------------------
    // PING
    // -------------------------------------------------------------------

    /**
     * Sends heartbeat requests to connected clients and disconnects clients that miss too many replies.
     */
    private void pingAllClients() {
        List<String> disconnected = new ArrayList<>();

        for (Map.Entry<String, PingState> entry : pingStateMap.entrySet()) {
            String token = entry.getKey();
            PingState ps = entry.getValue();

            if (ps.pongState().get() == PongState.WAITING) {
                int missed = ps.missedCount().incrementAndGet();
                System.out.println("Missed ping " + missed + "/3 for: " + token);
                if (missed >= 3) { disconnected.add(token); continue; }
            } else {
                ps.missedCount().set(0);
            }

            ps.pongState().set(PongState.WAITING);
            VirtualView client = tokenToClientMap.get(token);
            if (client != null) {
                networkExecutor.submit(() -> {
                    try { client.ping(); } catch (RemoteException ignored) {}
                });
            }
        }

        disconnected.forEach(token -> controllerExecutor.submit(() -> handleDisconnection(token)));
    }

    /**
     * Records receipt of a heartbeat reply from a client.
     *
     * @param token session token of the responding client
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void pong(String token) throws RemoteException {
        PingState ps = pingStateMap.get(token);
        if (ps != null) ps.pongState().set(PongState.RECEIVED);
    }

    // -------------------------------------------------------------------
    // CONNESSIONE / DISCONNESSIONE
    // -------------------------------------------------------------------

    /**
     * Registers a new remote client and assigns it a session token.
     *
     * @param client remote view used to notify the client
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void connect(VirtualView client) throws RemoteException {
        String token = UUID.randomUUID().toString();
        client.setToken(token);
        tokenToClientMap.put(token, client);
        pingStateMap.put(token, PingState.fresh());
        System.out.println("Client connected: " + token);
    }

    /**
     * Removes a disconnected client and ends its active game when necessary.
     *
     * @param token session token of the disconnected client
     */
    private void handleDisconnection(String token) {
        VirtualView view = tokenToClientMap.remove(token);
        if (view == null) return;
        pingStateMap.remove(token);
        System.out.println("[DISCONNECT] " + clientTag(token));

        ClientInfo info = clientInfoMap.get(token);
        if (info != null) {
            controller.removeView(info.gameID(), view);
        }

        handleQuitGame(token);
    }

    // -------------------------------------------------------------------
    // AZIONI DI GIOCO
    // -------------------------------------------------------------------

    /**
     * Schedules the creation of a new game for a connected client.
     *
     * @param token session token of the requesting client
     * @param numPlayers number of players required for the game
     * @param nickname nickname of the game creator
     * @param totem selected totem
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void createGame(String token, int numPlayers, String nickname, Totem totem) throws RemoteException {
        controllerExecutor.submit(() -> {
            System.out.println("[CREATE_GAME] " + clientTag(token) + " nickname=" + nickname + " numPlayers=" + numPlayers);
            if (!assertNotInGame(token)) return;
            try {
                int id = nextGameId.getAndIncrement();
                controller.createGame(nickname, totem, numPlayers, id, tokenToClientMap.get(token), this);
                clientInfoMap.put(token, new ClientInfo(nickname, id));
                System.out.println("[CREATE_GAME] OK " + clientTag(token));
            } catch (GameException e) {
                System.out.println("[CREATE_GAME] FAIL reason=" + e.getMessage());
                sendError(token, e);
            }
        });
    }

    /**
     * Schedules a request for a client to join an existing game.
     *
     * @param token session token of the requesting client
     * @param gameId identifier of the game to join
     * @param nickname nickname of the joining player
     * @param totem selected totem
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void joinGame(String token, int gameId, String nickname, Totem totem) throws RemoteException {
        controllerExecutor.submit(() -> {
            System.out.println("[JOIN_GAME] " + clientTag(token) + " nickname=" + nickname + " gameId=" + gameId);
            if (!assertNotInGame(token)) return;
            try {
                controller.joinGame(gameId, nickname, totem, tokenToClientMap.get(token));
                clientInfoMap.put(token, new ClientInfo(nickname, gameId));
                System.out.println("[JOIN_GAME] OK " + clientTag(token));
            } catch (GameException e) {
                System.out.println("[JOIN_GAME] FAIL reason=" + e.getMessage());
                sendError(token, e);
            }
        });
    }

    /**
     * Schedules placement of a player's totem on an offer tile.
     *
     * @param token session token of the requesting client
     * @param tileId identifier of the target offer tile
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void placeTotem(String token, char tileId) throws RemoteException {
        controllerExecutor.submit(() -> {
            if (!assertInGame(token)) return;
            try {
                controller.placeTotem(clientInfoMap.get(token).gameID(), clientInfoMap.get(token).nickname(), tileId);
            } catch (GameException e) { sendError(token, e); }
        });
    }

    /**
     * Schedules selection of a card by a player.
     *
     * @param token session token of the requesting client
     * @param cardId identifier of the selected card
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void pickCard(String token, int cardId) throws RemoteException {
        controllerExecutor.submit(() -> {
            if (!assertInGame(token)) return;
            try {
                controller.pickCard(clientInfoMap.get(token).gameID(), clientInfoMap.get(token).nickname(), cardId);
            } catch (GameException e) { sendError(token, e); }
        });
    }

    /**
     * Schedules a request to skip the current extra card selection.
     *
     * @param token session token of the requesting client
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void skipExtraPick(String token) throws RemoteException {
        controllerExecutor.submit(() -> {
            if (!assertInGame(token)) return;
            try {
                controller.skipExtraPick(clientInfoMap.get(token).gameID(), clientInfoMap.get(token).nickname());
            } catch (GameException e) { sendError(token, e); }
        });
    }

    /**
     * Schedules a request to skip the current turn.
     *
     * @param token session token of the requesting client
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void skipTurn(String token) throws RemoteException {
        controllerExecutor.submit(() -> {
            if (!assertInGame(token)) return;
            try {
                controller.skipTurn(clientInfoMap.get(token).gameID(),
                        clientInfoMap.get(token).nickname());
            } catch (GameException e) { sendError(token, e); }
        });
    }

    /**
     * Schedules a request for a client to leave its current game.
     *
     * @param token session token of the requesting client
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void quitGame(String token) throws RemoteException {
        controllerExecutor.submit(() -> handleQuitGame(token));
    }

    /**
     * Ends the game participation associated with the specified client token.
     *
     * @param token session token of the quitting client
     */
    private void handleQuitGame(String token) {
        System.out.println("[QUIT_GAME] " + clientTag(token));
        if (!assertInGame(token)) {
            System.out.println("[QUIT_GAME] FAIL reason=Not in game" );
            return;
        }
        ClientInfo info = clientInfoMap.get(token);
        try {
            controller.endGame(info.gameID(), info.nickname());
        } catch (GameException e) {
            System.out.println("[QUIT_GAME] FAIL reason=" + e.getMessage());
        }
    }

    // -------------------------------------------------------------------
    // FINE PARTITA
    // -------------------------------------------------------------------

    /**
     * Removes all client-to-game associations for a completed game.
     *
     * @param gameID identifier of the completed game
     */
    @Override
    public void onEndOfGame(int gameID) {
        List<String> tokensInGame = clientInfoMap.entrySet().stream()
                .filter(e -> e.getValue().gameID() == gameID)
                .map(Map.Entry::getKey)
                .toList();

        System.out.println("[END_OF_GAME] gameId=" + gameID + " clients=" + tokensInGame.size());
        tokensInGame.forEach(clientInfoMap::remove);

//        networkExecutor.submit(() -> {
//            GameListEvent event = new GameListEvent(controller.getGames(), false);
//            for (String token : tokensInGame) {
//                VirtualView client = tokenToClientMap.get(token);
//                if (client != null) {
//                    try { client.showUpdate(event); } catch (RemoteException ignored) {}
//                }
//            }
//        });
    }

    /**
     * Sends the current list of available games to a client.
     *
     * @param token session token of the requesting client
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void getGames(String token) throws RemoteException {
        System.out.println("[GET_GAMES] " + clientTag(token));
        VirtualView client = tokenToClientMap.get(token);
        if (client != null) {
            networkExecutor.submit(() -> {
                try { client.showUpdate(new GameListEvent(controller.getGames(), false)); }
                catch (RemoteException ignored) {}
            });
        }
    }

    /**
     * Sends a refreshed list of available games to a client.
     *
     * @param token session token of the requesting client
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void refreshGames(String token) throws RemoteException {
        System.out.println("[REFRESH_GAMES] " + clientTag(token));
        VirtualView client = tokenToClientMap.get(token);
        if (client != null) {
            networkExecutor.submit(() -> {
                try { client.showUpdate(new GameListEvent(controller.getGames(), true)); }
                catch (RemoteException ignored) {}
            });
        }
    }

    /**
     * Retrieves and sends leaderboard entries for the selected player count.
     *
     * @param token session token of the requesting client
     * @param numPlayers player count used to filter leaderboard entries
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void getLeaderboard(String token, int numPlayers)
            throws RemoteException {

        System.out.println("[GET_LEADERBOARD] " + clientTag(token));

        VirtualView client = tokenToClientMap.get(token);
        if (client == null) {
            return;
        }

        controllerExecutor.submit(() -> {
            try {
                List<LeaderboardEntry> leaderboard =
                        controller.getLeaderboard(numPlayers);

                networkExecutor.submit(() -> {
                    try {
                        client.showUpdate(
                                new LeaderboardEvent(numPlayers, leaderboard)
                        );
                    } catch (RemoteException e) {
                        System.err.println("Failed to send leaderboard to client:");
                        e.printStackTrace();
                    }
                });
            } catch (GameException e) {
                try {
                    client.reportError(e);
                } catch (RemoteException ignored) {}
            } {}
        });
    }

    // -------------------------------------------------------------------
    // UTILITY
    // -------------------------------------------------------------------

    /**
     * Sends a game error to the client associated with the specified token.
     *
     * @param token session token of the target client
     * @param e error to report
     */
    private void sendError(String token, GameException e) {
        VirtualView client = tokenToClientMap.get(token);
        if (client == null) return; // client già rimosso (es. durante disconnessione)
        networkExecutor.submit(() -> {
            try { client.reportError(e); } catch (RemoteException ignored) {}
        });
    }

    /**
     * Verifies that the specified client is currently associated with a game.
     *
     * @param token session token to verify
     * @return {@code true} if the client is in a game, otherwise {@code false}
     */
    private boolean assertInGame(String token) {
        if (clientInfoMap.containsKey(token)) return true;
        sendError(token, new GameException("Join a game first."));
        return false;
    }

    /**
     * Verifies that the specified client is not currently associated with a game.
     *
     * @param token session token to verify
     * @return {@code true} if the client is not in a game, otherwise {@code false}
     */
    private boolean assertNotInGame(String token) {
        if (!clientInfoMap.containsKey(token)) return true;
        sendError(token, new GameException("Already in a game."));
        return false;
    }

    /**
     * Builds a diagnostic string describing the client associated with a token.
     *
     * @param token session token of the client
     * @return formatted client diagnostic tag
     */
    private String clientTag(String token) {
        ClientInfo info = clientInfoMap.get(token);
        return info != null
                ? "token=" + token + " nickname=" + info.nickname() + " gameId=" + info.gameID()
                : "token=" + token;
    }
}
