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

    public SocketClientHandler(Socket socket, Server server) throws IOException {
        this.socket = socket;
        this.server = server;
        this.out = new ObjectOutputStream(socket.getOutputStream());
        this.out.flush();
        this.in  = new ObjectInputStream(socket.getInputStream());
    }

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

    public void setToken(String token){
        send(new TokenMessage(token));
    }

    @Override
    public void ping() throws RemoteException {
        sendOrThrow(new PingMessage());
    }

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



    @Override
    public void showUpdate(GameListEvent e) throws RemoteException {
        send(e);
    }

    @Override
    public void showUpdate(GameCreatedEvent event) throws RemoteException {
        send(event);
    }

    @Override
    public void showUpdate(PlayerJoinedEvent event) throws RemoteException {
        send(event);
    }

    @Override
    public void showUpdate(GameStartedEvent event) throws RemoteException {
        send(event);
    }

    @Override
    public void showUpdate(TotemPlacedEvent event) throws RemoteException {
        send(event);
    }

    @Override
    public void showUpdate(CardPickedEvent event) throws RemoteException {
        send(event);
    }

    @Override
    public void showUpdate(FoodBonusPickedEvent event) throws RemoteException {
        send(event);
    }

    @Override
    public void showUpdate(TurnChangedEvent event) throws RemoteException {
        send(event);
    }

    @Override
    public void showUpdate(EndOfTurnEvent event) throws RemoteException {
        send(event);
    }

    @Override
    public void showUpdate(RowsUpdatedEvent event) throws RemoteException {
        send(event);
    }

    @Override
    public void showUpdate(HuntResolvedEvent event) throws RemoteException {
        send(event);
    }

    @Override
    public void showUpdate(SustenanceResolvedEvent event) throws RemoteException {
        send(event);
    }

    @Override
    public void showUpdate(CavePaintingResolvedEvent event) throws RemoteException {
        send(event);
    }

    @Override
    public void showUpdate(ShamanicRitualResolvedEvent event) throws RemoteException {
        send(event);
    }

    @Override
    public void showUpdate(GameEndedEvent event) throws RemoteException {
        send(event);
    }

    @Override
    public void showUpdate(SkippedExtraPickEvent event) {
        send(event);
    }

    @Override
    public void showUpdate(PlayerQuitEvent event) throws RemoteException {
        send(event);
    }
    @Override
    public void showUpdate(LeaderboardEvent event) throws RemoteException {
        send(event);
    }

    @Override
    public void reportError(GameException e) throws RemoteException {
        send(new ErrorMessage(e.getMessage()));
    }

    private synchronized void send(Object obj) {
        try {
            out.writeObject(obj);
            out.flush();
        } catch (IOException e) {
            System.out.println("Send error: " + e.getMessage());
        }
    }

    private synchronized void sendOrThrow(Object message) throws RemoteException {
        try {
            out.writeObject(message);
            out.flush();
            out.reset();
        } catch (IOException e) {
            throw new RemoteException();
        }
    }

    public void close() {
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }
}