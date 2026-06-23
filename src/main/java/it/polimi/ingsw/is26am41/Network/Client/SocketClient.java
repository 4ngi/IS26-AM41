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

    /**
     * Creates a socket client connected to the specified socket and client-side model.
     *
     * @param socket socket used to communicate with the server
     * @param model client-side model receiving server updates
     * @throws IOException if the socket streams cannot be initialized
     */
    private SocketClient(Socket socket, ClientModelInterface model) throws IOException {
        this.socket = socket;
        this.model  = model;
        this.out = new ObjectOutputStream(socket.getOutputStream());
        this.out.flush();
        this.in  = new ObjectInputStream(socket.getInputStream());
        pingWatchdog.scheduleAtFixedRate(this::checkPing, 7, 2, TimeUnit.SECONDS);
    }

    /**
     * Connects a new client to the server running on the specified host.
     *
     * @param host server host address
     * @param model client-side model receiving server updates
     * @return connected socket client
     * @throws IOException if the connection or initial token exchange fails
     */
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

    /**
     * Checks whether a server ping was received and notifies the model after repeated misses.
     */
    private void checkPing() {
        if (pingReceived.getAndSet(false)) {
            missedPings.set(0);
        } else {
            if (missedPings.incrementAndGet() >= 3) {
                pingWatchdog.shutdown();
                model.notifyConnectionLost();
            }
        }
    }

    /**
     * Continuously receives and processes messages sent by the server.
     */
    private void listenToServer() {
        try {
            while (true) {
                Object obj = in.readObject();
                handleServerMessage(obj);
            }
        } catch (IOException | ClassNotFoundException e) {
            //System.out.println("Connection failed");
        }
    }

    /**
     * Dispatches a server message to the corresponding client model operation.
     *
     * @param obj message received from the server
     */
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

    /**
     * Sends a request to create a new game.
     *
     * @param numPlayers number of players for the game
     * @param nickname nickname of the creator
     * @param totem selected totem
     */
    @Override
    public void createGame(int numPlayers, String nickname, Totem totem) {
        send(new CreateGameRequest(token, numPlayers, nickname, totem));
    }

    /**
     * Sends a request to join an existing game.
     *
     * @param gameId identifier of the game to join
     * @param nickname nickname of the joining player
     * @param totem selected totem
     */
    @Override
    public void joinGame(int gameId, String nickname, Totem totem) {
        send(new JoinGameRequest(token, gameId, nickname, totem));
    }

    /**
     * Sends a request to place the player's totem on an offer tile.
     *
     * @param tileId identifier of the target offer tile
     */
    @Override
    public void placeTotem(char tileId) {
        send(new PlaceTotemRequest(token, tileId));
    }

    /**
     * Sends a request to select a card.
     *
     * @param cardId identifier of the selected card
     */
    @Override
    public void pickCard(int cardId) {
        send(new PickCardRequest(token, cardId));
    }

    /**
     * Sends a request to skip the current extra card selection.
     */
    @Override
    public void skipExtraPick() {
        send(new SkipExtraPickRequest(token));
    }
    /**
     * Sends a request to skip the current turn.
     */
    @Override
    public void skipTurn() {
        send(new SkipTurnRequest(token));
    }

    /**
     * Sends a request for the current list of joinable games.
     *
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void showGames() throws RemoteException {
        send(new GetGamesRequest(token));
    }

    /**
     * Sends a request to refresh the available game list.
     *
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void refreshGames() throws RemoteException {
        send(new RefreshGamesRequest(token));
    }

    /**
     * Sends a request to leave the current game.
     *
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void quitGame() throws RemoteException {
        send(new QuitGameRequest(token));
    }

    /**
     * Sends a request for leaderboard entries filtered by player count.
     *
     * @param numPlayers number of players used to filter leaderboard entries
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void getLeaderboard(int numPlayers) throws RemoteException {
        send(new GetLeaderboardRequest(token, numPlayers));
    }

    /**
     * Sends an object to the server through the socket output stream.
     *
     * @param obj object to send
     */
    private synchronized void send(Object obj) {
        try {
            out.writeObject(obj);
            out.flush();
            out.reset();
        } catch (IOException e) {
            System.out.println("Send error: " + e.getMessage());
        }
    }

    /**
     * Closes the socket connection.
     */
    public void close() {
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }
}