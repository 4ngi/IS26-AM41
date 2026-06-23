package it.polimi.ingsw.is26am41.Network.Server;

import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.CavePaintingResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.HuntResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.ShamanicRitualResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.SustenanceResolvedEvent;
import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.PingPong.PingMessage;
import it.polimi.ingsw.is26am41.Network.SocketMessages.PingPong.PongMessage;
import it.polimi.ingsw.is26am41.Network.SocketMessages.ServerMessages.*;
import it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages.*;

import java.io.*;
import java.net.Socket;
import java.rmi.RemoteException;

public class SocketClientHandler implements VirtualView, Runnable {

    private final Socket socket;
    private final Server server;
    private final ObjectInputStream in;
    private final ObjectOutputStream out;
    private volatile boolean waitingForPong = false;

    /**
     * Creates a handler for a socket-connected client.
     *
     * @param socket socket used to communicate with the client
     * @param server server managing the client connection
     * @throws IOException if the socket streams cannot be initialized
     */
    public SocketClientHandler(Socket socket, Server server) throws IOException {
        this.socket = socket;
        this.server = server;
        this.out = new ObjectOutputStream(socket.getOutputStream());
        this.out.flush();
        this.in  = new ObjectInputStream(socket.getInputStream());
    }

    /**
     * Connects the client to the server and continuously dispatches received messages.
     */
    @Override
    public void run() {
        try {
            server.connect(this);
            while (true) {
                Object obj = in.readObject();
                if (obj instanceof Message msg) dispatch(msg);
            }
        } catch (IOException | ClassNotFoundException e) {
            //System.out.println("Client disconnected");
        } finally {
            close();
        }
    }

    /**
     * Sends the assigned session token to the client.
     *
     * @param token session token assigned by the server
     */
    public void setToken(String token){
        send(new TokenMessage(token));
    }

    /**
     * Sends a heartbeat request to the connected client.
     *
     * @throws RemoteException if the heartbeat cannot be sent
     */
    @Override
    public void ping() throws RemoteException {
        sendOrThrow(new PingMessage());
    }

    /**
     * Dispatches a client request to the corresponding server operation.
     *
     * @param msg message received from the client
     */
    private void dispatch(Message msg) {
        try {
            switch (msg) {
                case PongMessage m -> server.pong(m.token());

                case CreateGameRequest m ->
                        server.createGame(m.token(), m.numPlayers(), m.nickname(), m.totem());

                case JoinGameRequest m ->
                        server.joinGame(m.token(), m.gameId(), m.nickname(), m.totem());

                case PlaceTotemRequest m ->
                        server.placeTotem(m.token(), m.tileId());

                case PickCardRequest m ->
                        server.pickCard(m.token(), m.cardId());

                case SkipExtraPickRequest m ->
                        server.skipExtraPick(m.token());

                case SkipTurnRequest m ->
                        server.skipTurn(m.token());

                case GetGamesRequest m ->
                        server.getGames(m.token());

                case GetLeaderboardRequest m ->
                        server.getLeaderboard(m.token(), m.numPlayers());

                case RefreshGamesRequest m ->
                        server.refreshGames(m.token());

                case QuitGameRequest m ->
                        server.quitGame(m.token());
                default ->
                        send(new ErrorMessage("Unknown message type: " + msg.getType()));
            }
        } catch (RemoteException e) {
            send(new ErrorMessage("Server error: " + e.getMessage()));
        }
    }



    /**
     * Sends the available game list to the client.
     *
     * @param e game list event
     * @throws RemoteException if the update cannot be sent
     */
    @Override
    public void showUpdate(GameListEvent e) throws RemoteException {
        send(e);
    }

    /**
     * Sends a game creation update to the client.
     *
     * @param event game creation event
     * @throws RemoteException if the update cannot be sent
     */
    @Override
    public void showUpdate(GameCreatedEvent event) throws RemoteException {
        send(event);
    }

    /**
     * Sends a player join update to the client.
     *
     * @param event player join event
     * @throws RemoteException if the update cannot be sent
     */
    @Override
    public void showUpdate(PlayerJoinedEvent event) throws RemoteException {
        send(event);
    }

    /**
     * Sends a game start update to the client.
     *
     * @param event game start event
     * @throws RemoteException if the update cannot be sent
     */
    @Override
    public void showUpdate(GameStartedEvent event) throws RemoteException {
        send(event);
    }

    /**
     * Sends a totem placement update to the client.
     *
     * @param event totem placement event
     * @throws RemoteException if the update cannot be sent
     */
    @Override
    public void showUpdate(TotemPlacedEvent event) throws RemoteException {
        send(event);
    }

    /**
     * Sends a card selection update to the client.
     *
     * @param event card selection event
     * @throws RemoteException if the update cannot be sent
     */
    @Override
    public void showUpdate(CardPickedEvent event) throws RemoteException {
        send(event);
    }

    /**
     * Sends a food bonus update to the client.
     *
     * @param event food bonus event
     * @throws RemoteException if the update cannot be sent
     */
    @Override
    public void showUpdate(FoodBonusPickedEvent event) throws RemoteException {
        send(event);
    }

    /**
     * Sends a turn change update to the client.
     *
     * @param event turn change event
     * @throws RemoteException if the update cannot be sent
     */
    @Override
    public void showUpdate(TurnChangedEvent event) throws RemoteException {
        send(event);
    }

    /**
     * Sends an end-of-turn update to the client.
     *
     * @param event end-of-turn event
     * @throws RemoteException if the update cannot be sent
     */
    @Override
    public void showUpdate(EndOfTurnEvent event) throws RemoteException {
        send(event);
    }

    /**
     * Sends a visible card row update to the client.
     *
     * @param event row update event
     * @throws RemoteException if the update cannot be sent
     */
    @Override
    public void showUpdate(RowsUpdatedEvent event) throws RemoteException {
        send(event);
    }

    /**
     * Sends a resolved hunt update to the client.
     *
     * @param event resolved hunt event
     * @throws RemoteException if the update cannot be sent
     */
    @Override
    public void showUpdate(HuntResolvedEvent event) throws RemoteException {
        send(event);
    }

    /**
     * Sends a resolved sustenance update to the client.
     *
     * @param event resolved sustenance event
     * @throws RemoteException if the update cannot be sent
     */
    @Override
    public void showUpdate(SustenanceResolvedEvent event) throws RemoteException {
        send(event);
    }

    /**
     * Sends a resolved cave painting update to the client.
     *
     * @param event resolved cave painting event
     * @throws RemoteException if the update cannot be sent
     */
    @Override
    public void showUpdate(CavePaintingResolvedEvent event) throws RemoteException {
        send(event);
    }

    /**
     * Sends a resolved shamanic ritual update to the client.
     *
     * @param event resolved shamanic ritual event
     * @throws RemoteException if the update cannot be sent
     */
    @Override
    public void showUpdate(ShamanicRitualResolvedEvent event) throws RemoteException {
        send(event);
    }

    /**
     * Sends a game end update to the client.
     *
     * @param event game end event
     * @throws RemoteException if the update cannot be sent
     */
    @Override
    public void showUpdate(GameEndedEvent event) throws RemoteException {
        send(event);
    }

    /**
     * Sends a skipped extra pick update to the client.
     *
     * @param event skipped extra pick event
     */
    @Override
    public void showUpdate(SkippedExtraPickEvent event) {
        send(event);
    }

    /**
     * Sends a player quit update to the client.
     *
     * @param event player quit event
     * @throws RemoteException if the update cannot be sent
     */
    @Override
    public void showUpdate(PlayerQuitEvent event) throws RemoteException {
        send(event);
    }
    /**
     * Sends a leaderboard update to the client.
     *
     * @param event leaderboard event
     * @throws RemoteException if the update cannot be sent
     */
    @Override
    public void showUpdate(LeaderboardEvent event) throws RemoteException {
        send(event);
    }

    /**
     * Sends a game error message to the client.
     *
     * @param e game error to report
     * @throws RemoteException if the error cannot be sent
     */
    @Override
    public void reportError(GameException e) throws RemoteException {
        send(new ErrorMessage(e.getMessage()));
    }

    /**
     * Sends an object to the client through the socket output stream.
     *
     * @param obj object to send
     */
    private synchronized void send(Object obj) {
        try {
            out.writeObject(obj);
            out.flush();
        } catch (IOException e) {
            System.out.println("Send error: " + e.getMessage());
        }
    }

    /**
     * Sends an object to the client and propagates transmission failures.
     *
     * @param message object to send
     * @throws RemoteException if the object cannot be sent
     */
    private synchronized void sendOrThrow(Object message) throws RemoteException {
        try {
            out.writeObject(message);
            out.flush();
            out.reset();
        } catch (IOException e) {
            throw new RemoteException();
        }
    }

    /**
     * Closes the client socket connection.
     */
    public void close() {
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }
}