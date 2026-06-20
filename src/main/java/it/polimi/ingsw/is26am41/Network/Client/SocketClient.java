package it.polimi.ingsw.is26am41.Network.Client;

import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.CavePaintingResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.HuntResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.ShamanicRitualResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.SustenanceResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;
import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientModelInterface;
import it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages.*;
import it.polimi.ingsw.is26am41.Network.SocketMessages.PingPong.PingMessage;
import it.polimi.ingsw.is26am41.Network.SocketMessages.PingPong.PongMessage;
import it.polimi.ingsw.is26am41.Network.SocketMessages.ServerMessages.*;

import java.io.*;
import java.net.Socket;
import java.rmi.RemoteException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class SocketClient implements ClientActionsInterface {

    private final Socket socket;
    private final ClientModelInterface model;
    private String token;

    private final ObjectOutputStream out;
    private final ObjectInputStream in;

    private final AtomicInteger missedPings = new AtomicInteger(0);
    private final AtomicBoolean pingReceived = new AtomicBoolean(false);
    private final ScheduledExecutorService pingWatchdog = Executors.newSingleThreadScheduledExecutor();

    private SocketClient(Socket socket, ClientModelInterface model) throws IOException {
        this.socket = socket;
        this.model  = model;
        this.out = new ObjectOutputStream(socket.getOutputStream());
        this.out.flush();
        this.in  = new ObjectInputStream(socket.getInputStream());
        pingWatchdog.scheduleAtFixedRate(this::checkPing, 7, 2, TimeUnit.SECONDS);
    }

    public static SocketClient connect(String host, ClientModelInterface model) throws IOException {
        Socket socket = new Socket(host, 1235);
        SocketClient client = new SocketClient(socket, model);

        try {
            TokenMessage tokenMessage = (TokenMessage) client.in.readObject();
            client.token = tokenMessage.token();
            System.out.println("Successfully connected to online server");
        } catch (ClassNotFoundException e) {
            throw new IOException("Failed to receive token", e);
        }

        new Thread(client::listenToServer).start();

        return client;
    }

    private void checkPing() {
        if (pingReceived.getAndSet(false)) {
            missedPings.set(0);
        } else {
            if (missedPings.incrementAndGet() >= 3) {
                pingWatchdog.shutdown();
                model.notifyError(new GameException("[DISCONNECTED] Lost connection to server."));
            }
        }
    }

    private void listenToServer() {
        try {
            while (true) {
                Object obj = in.readObject();
                handleServerMessage(obj);
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Connection failed");
        }
    }

    private void handleServerMessage(Object obj) {
        switch (obj) {
            case PingMessage ignored -> {
                pingReceived.set(true);
                send(new PongMessage(token));
            }
            case ErrorMessage m           -> model.notifyError(new GameException(m.error()) {});
            case GameCreatedEvent e       -> model.visit(e);
            case PlayerJoinedEvent e      -> model.visit(e);
            case GameStartedEvent e       -> model.visit(e);
            case TotemPlacedEvent e       -> model.visit(e);
            case CardPickedEvent e        -> model.visit(e);
            case FoodBonusPickedEvent e   -> model.visit(e);
            case TurnChangedEvent e       -> model.visit(e);
            case EndOfTurnEvent e         -> model.visit(e);
            case RowsUpdatedEvent e       -> model.visit(e);
            case GameEndedEvent e         -> model.visit(e);
            case SkippedExtraPickEvent e  -> model.visit(e);
            case GameListEvent e          -> model.visit(e);
            case LeaderboardEvent e       -> model.visit(e);
            case PlayerQuitEvent e        -> model.visit(e);

            case HuntResolvedEvent e            -> model.visit(e);
            case SustenanceResolvedEvent e      -> model.visit(e);
            case CavePaintingResolvedEvent e    -> model.visit(e);
            case ShamanicRitualResolvedEvent e  -> model.visit(e);
            default -> System.out.println("Unexpected object from server: " + obj.getClass().getSimpleName());
        }
    }

    @Override
    public void createGame(int numPlayers, String nickname, Totem totem) {
        send(new CreateGameRequest(token, numPlayers, nickname, totem));
    }

    @Override
    public void joinGame(int gameId, String nickname, Totem totem) {
        send(new JoinGameRequest(token, gameId, nickname, totem));
    }

    @Override
    public void placeTotem(char tileId) {
        send(new PlaceTotemRequest(token, tileId));
    }

    @Override
    public void pickCard(int cardId) {
        send(new PickCardRequest(token, cardId));
    }

    @Override
    public void skipExtraPick() {
        send(new SkipExtraPickRequest(token));
    }
    @Override
    public void skipTurn() {
        send(new SkipTurnRequest(token));
    }

    @Override
    public void showGames() throws RemoteException {
        send(new GetGamesRequest(token));
    }

    @Override
    public void refreshGames() throws RemoteException {
        send(new RefreshGamesRequest(token));
    }

    @Override
    public void quitGame() throws RemoteException {
        send(new QuitGameRequest(token));
    }

    @Override
    public void getLeaderboard(int numPlayers) throws RemoteException {
        send(new GetLeaderboardRequest(token, numPlayers));
    }

    private synchronized void send(Object obj) {
        try {
            out.writeObject(obj);
            out.flush();
            out.reset();
        } catch (IOException e) {
            System.out.println("Send error: " + e.getMessage());
        }
    }

    public void close() {
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }
}