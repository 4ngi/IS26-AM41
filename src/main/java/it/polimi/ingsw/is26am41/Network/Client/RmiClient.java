package it.polimi.ingsw.is26am41.Network.Client;

import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientModelInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.CavePaintingResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.HuntResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.ShamanicRitualResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.SustenanceResolvedEvent;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.NotBoundException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class RmiClient extends UnicastRemoteObject implements ClientActionsInterface, Remote, VirtualView {

    private final VirtualServer server;
    private final ClientModelInterface model;
    private String token;

    private final AtomicInteger missedPings = new AtomicInteger(0);
    private final AtomicBoolean pingReceived = new AtomicBoolean(false);
    private final ScheduledExecutorService pingWatchdog = Executors.newSingleThreadScheduledExecutor();

    /**
     * Creates an RMI client bound to the specified server and client-side model.
     *
     * @param server remote server interface
     * @param model client-side model receiving server updates
     * @throws RemoteException if the remote object cannot be exported
     */
    private RmiClient(VirtualServer server, ClientModelInterface model) throws RemoteException {
        super();
        this.server = server;
        this.model = model;
        // controlla ogni 2s (stesso intervallo del server) se sono arrivati ping
        pingWatchdog.scheduleAtFixedRate(this::checkPing, 7, 2, TimeUnit.SECONDS);
    }

    /**
     * Connects a new client to the remote Mesos server.
     *
     * @param serverIP address of the RMI server
     * @param clientIP address exposed by this client for RMI callbacks
     * @param model client-side model receiving server updates
     * @return connected RMI client
     * @throws RemoteException if a remote communication error occurs
     * @throws NotBoundException if the server is not registered
     */
    public static RmiClient connect(String serverIP, String clientIP, ClientModelInterface model)
            throws RemoteException, NotBoundException {

        final String serverName = "MesosServer";
        System.setProperty("java.rmi.server.hostname", clientIP);
        Registry registry = LocateRegistry.getRegistry(serverIP, 1234);
        VirtualServer server = (VirtualServer) registry.lookup(serverName);
        RmiClient client = new RmiClient(server, model);
        server.connect(client);
        return client;
    }

    /**
     * Stores the session token assigned by the server.
     *
     * @param token client session token
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void setToken(String token) throws RemoteException {
        this.token = token;
        System.out.println("Successfully connected to online server");
    }

    /**
     * Checks whether a server ping was received and notifies the model after repeated misses.
     */
    private void checkPing() {
        if (pingReceived.getAndSet(false)) {
            missedPings.set(0);
        } else {
            int missed = missedPings.incrementAndGet();
            //System.out.println("[WATCHDOG] Missed ping " + missed + "/3");
            if (missed >= 3) {
                pingWatchdog.shutdown();
                //System.out.println("[DISCONNECTED] Lost connection to server.");
                model.notifyConnectionLost();
            }
        }
    }

    /**
     * Handles a server ping and sends the corresponding pong response.
     *
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void ping() throws RemoteException {
        pingReceived.set(true);
        server.pong(token);
    }

    /**
     * Forwards a player quit update to the client model.
     *
     * @param e player quit event
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void showUpdate(PlayerQuitEvent e) throws RemoteException {
        model.visit(e);
    }

    /* da aggiungere */
    /**
     * Forwards a game error to the client model.
     *
     * @param e game error to report
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void reportError(GameException e) throws RemoteException {
        model.notifyError(e);
    }

    /**
     * Forwards a game creation update to the client model.
     *
     * @param e game creation event
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void showUpdate(GameCreatedEvent e) throws RemoteException {
        model.visit(e);
    }

    /**
     * Forwards a card selection update to the client model.
     *
     * @param e card selection event
     * @throws RemoteException if a remote communication error occurs
     */
    public void showUpdate(CardPickedEvent e) throws RemoteException {
        model.visit(e);
    }
    /**
     * Forwards a food bonus update to the client model.
     *
     * @param e food bonus event
     * @throws RemoteException if a remote communication error occurs
     */
    public void showUpdate(FoodBonusPickedEvent e) throws RemoteException {
        model.visit(e);
    }

    /**
     * Forwards a game start update to the client model.
     *
     * @param e game start event
     * @throws RemoteException if a remote communication error occurs
     */
    public void showUpdate(GameStartedEvent e) throws RemoteException {
        model.visit(e);
    }
    /**
     * Forwards a player join update to the client model.
     *
     * @param e player join event
     * @throws RemoteException if a remote communication error occurs
     */
    public void showUpdate(PlayerJoinedEvent e) throws RemoteException {
        model.visit(e);
    }
    /**
     * Forwards a game end update to the client model.
     *
     * @param e game end event
     * @throws RemoteException if a remote communication error occurs
     */
    public void showUpdate(GameEndedEvent e) throws RemoteException {
        model.visit(e);
    }
    /**
     * Forwards a totem placement update to the client model.
     *
     * @param e totem placement event
     * @throws RemoteException if a remote communication error occurs
     */
    public void showUpdate(TotemPlacedEvent e) throws RemoteException {
        model.visit(e);
    }
    /**
     * Forwards a turn change update to the client model.
     *
     * @param e turn change event
     * @throws RemoteException if a remote communication error occurs
     */
    public void showUpdate(TurnChangedEvent e) throws RemoteException {
        model.visit(e);
    }

    /**
     * Forwards an end-of-turn update to the client model.
     *
     * @param e end-of-turn event
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void showUpdate(EndOfTurnEvent e) throws RemoteException {
        model.visit(e);
    }

    /**
     * Forwards a visible card row update to the client model.
     *
     * @param e row update event
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void showUpdate(RowsUpdatedEvent e) throws RemoteException {
        model.visit(e);
    }

    //events

    /**
     * Forwards a resolved hunt update to the client model.
     *
     * @param e resolved hunt event
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void showUpdate(HuntResolvedEvent e) throws RemoteException {
        model.visit(e);
    }

    /**
     * Forwards a resolved sustenance update to the client model.
     *
     * @param e resolved sustenance event
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void showUpdate(SustenanceResolvedEvent e) throws RemoteException {
        model.visit(e);
    }

    /**
     * Forwards a resolved cave painting update to the client model.
     *
     * @param e resolved cave painting event
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void showUpdate(CavePaintingResolvedEvent e) throws RemoteException {
        model.visit(e);
    }

    /**
     * Forwards a resolved shamanic ritual update to the client model.
     *
     * @param e resolved shamanic ritual event
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void showUpdate(ShamanicRitualResolvedEvent e) throws RemoteException {
        model.visit(e);
    }

    /**
     * Forwards a skipped extra pick update to the client model.
     *
     * @param e skipped extra pick event
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void showUpdate(SkippedExtraPickEvent e) throws RemoteException {
        model.visit(e);
    }

    /**
     * Forwards an available game list update to the client model.
     *
     * @param e game list event
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void showUpdate(GameListEvent e) throws RemoteException {
        model.visit(e);
    }

    /**
     * Forwards a leaderboard update to the client model.
     *
     * @param e leaderboard event
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void showUpdate(LeaderboardEvent e) throws RemoteException {
        model.visit(e);
    }

    // ===== client actions sent to server =====

    /**
     * Requests creation of a new game on the server.
     *
     * @param numPlayers number of players for the game
     * @param nickname nickname of the creator
     * @param totem selected totem
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void createGame(int numPlayers, String nickname, Totem totem) throws RemoteException {
        server.createGame(token, numPlayers, nickname, totem);
    }

    /**
     * Requests to join an existing game on the server.
     *
     * @param gameId identifier of the game to join
     * @param nickname nickname of the joining player
     * @param totem selected totem
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void joinGame(int gameId, String nickname, Totem totem) throws RemoteException {
        server.joinGame(token, gameId, nickname, totem);
    }

    /**
     * Requests placement of the player's totem on an offer tile.
     *
     * @param tileId identifier of the target offer tile
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void placeTotem(char tileId) throws RemoteException {
        server.placeTotem(token, tileId);
    }

    /**
     * Requests selection of a card.
     *
     * @param cardId identifier of the selected card
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void pickCard(int cardId) throws RemoteException {
        server.pickCard(token, cardId);
    }

    /**
     * Requests to skip the current extra card selection.
     *
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void skipExtraPick() throws RemoteException {
        server.skipExtraPick(token);
    }
    /**
     * Requests to skip the current turn.
     *
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void skipTurn() throws RemoteException {
        server.skipTurn(token);
    }

    /**
     * Requests the current list of joinable games.
     *
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void showGames() throws RemoteException{
        server.getGames(token);
    }

    /**
     * Requests a refresh of the available game list.
     *
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void refreshGames() throws RemoteException {
        server.refreshGames(token);
    }

    /**
     * Requests to leave the current game.
     *
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void quitGame() throws RemoteException {
        server.quitGame(token);
    }

    /**
     * Requests leaderboard entries for the specified player count.
     *
     * @param numPlayers number of players used to filter leaderboard entries
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void getLeaderboard(int numPlayers) throws RemoteException {
        server.getLeaderboard(token, numPlayers);
    }
}