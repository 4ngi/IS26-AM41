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

    private RmiClient(VirtualServer server, ClientModelInterface model) throws RemoteException {
        super();
        this.server = server;
        this.model = model;
        // controlla ogni 2s (stesso intervallo del server) se sono arrivati ping
        pingWatchdog.scheduleAtFixedRate(this::checkPing, 7, 2, TimeUnit.SECONDS);
    }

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

    @Override
    public void setToken(String token) throws RemoteException {
        this.token = token;
        System.out.println("Successfully connected to online server");
    }

    private void checkPing() {
        if (pingReceived.getAndSet(false)) {
            missedPings.set(0);
        } else {
            int missed = missedPings.incrementAndGet();
            //System.out.println("[WATCHDOG] Missed ping " + missed + "/3");
            if (missed >= 3) {
                pingWatchdog.shutdown();
                //System.out.println("[DISCONNECTED] Lost connection to server.");
                model.notifyError(new GameException("[DISCONNECTED] Lost connection to server."));
            }
        }
    }

    @Override
    public void ping() throws RemoteException {
        pingReceived.set(true);
        server.pong(token);
    }

    @Override
    public void showUpdate(PlayerQuitEvent e) throws RemoteException {
        model.visit(e);
    }

    /* da aggiungere */
    @Override
    public void reportError(GameException e) throws RemoteException {
        model.notifyError(e);
    }

    @Override
    public void showUpdate(GameCreatedEvent e) throws RemoteException {
        model.visit(e);
    }

    public void showUpdate(CardPickedEvent e) throws RemoteException {
        model.visit(e);
    }
    public void showUpdate(FoodBonusPickedEvent e) throws RemoteException {
        model.visit(e);
    }

    public void showUpdate(GameStartedEvent e) throws RemoteException {
        model.visit(e);
    }
    public void showUpdate(PlayerJoinedEvent e) throws RemoteException {
        model.visit(e);
    }
    public void showUpdate(GameEndedEvent e) throws RemoteException {
        model.visit(e);
    }
    public void showUpdate(TotemPlacedEvent e) throws RemoteException {
        model.visit(e);
    }
    public void showUpdate(TurnChangedEvent e) throws RemoteException {
        model.visit(e);
    }

    @Override
    public void showUpdate(EndOfTurnEvent e) throws RemoteException {
        model.visit(e);
    }

    @Override
    public void showUpdate(RowsUpdatedEvent e) throws RemoteException {
        model.visit(e);
    }

    //events

    @Override
    public void showUpdate(HuntResolvedEvent e) throws RemoteException {
        model.visit(e);
    }

    @Override
    public void showUpdate(SustenanceResolvedEvent e) throws RemoteException {
        model.visit(e);
    }

    @Override
    public void showUpdate(CavePaintingResolvedEvent e) throws RemoteException {
        model.visit(e);
    }

    @Override
    public void showUpdate(ShamanicRitualResolvedEvent e) throws RemoteException {
        model.visit(e);
    }

    @Override
    public void showUpdate(SkippedExtraPickEvent e) throws RemoteException {
        model.visit(e);
    }

    @Override
    public void showUpdate(GameListEvent e) throws RemoteException {
        model.visit(e);
    }

    @Override
    public void showUpdate(LeaderboardEvent e) throws RemoteException {
        model.visit(e);
    }

    // ===== client actions sent to server =====

    @Override
    public void createGame(int numPlayers, String nickname, Totem totem) throws RemoteException {
        server.createGame(token, numPlayers, nickname, totem);
    }

    @Override
    public void joinGame(int gameId, String nickname, Totem totem) throws RemoteException {
        server.joinGame(token, gameId, nickname, totem);
    }

    @Override
    public void placeTotem(char tileId) throws RemoteException {
        server.placeTotem(token, tileId);
    }

    @Override
    public void pickCard(int cardId) throws RemoteException {
        server.pickCard(token, cardId);
    }

    @Override
    public void skipExtraPick() throws RemoteException {
        server.skipExtraPick(token);
    }
    @Override
    public void skipTurn() throws RemoteException {
        server.skipTurn(token);
    }

    @Override
    public void showGames() throws RemoteException{
        server.getGames(token);
    }

    @Override
    public void refreshGames() throws RemoteException {
        server.refreshGames(token);
    }

    @Override
    public void quitGame() throws RemoteException {
        server.quitGame(token);
    }

    @Override
    public void getLeaderboard(int numPlayers) throws RemoteException {
        server.getLeaderboard(token, numPlayers);
    }
}