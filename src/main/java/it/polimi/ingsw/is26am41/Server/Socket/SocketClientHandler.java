package it.polimi.ingsw.is26am41.Server.Socket;

import com.google.gson.Gson;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;
import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageSerializer;
import it.polimi.ingsw.is26am41.Network.SocketMessages.ServerMessages.*;
import it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages.*;
import it.polimi.ingsw.is26am41.Server.Server;
import it.polimi.ingsw.is26am41.Server.VirtualView;

import java.io.*;
import java.net.Socket;
import java.rmi.RemoteException;

public class SocketClientHandler implements VirtualView, Runnable {

    private final Socket socket;
    private final Server server;
    private final BufferedReader in;
    private final PrintWriter out;
    private final Gson gson = new Gson();

    public SocketClientHandler(Socket socket, Server server) throws IOException {
        this.socket = socket;
        this.server = server;

        this.out = new PrintWriter(
                new BufferedWriter(new OutputStreamWriter(socket.getOutputStream())),
                true
        );

        this.in = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
        );
    }

    @Override
    public void run() {
        try {
            //initial connection
            String token = server.connectSocket(this);
            send(new TokenMessage(token));

            //dispatch client's requests
            String line;
            while ((line = in.readLine()) != null) {
                Message msg = MessageSerializer.deserialize(line);
                if (msg == null) continue;
                dispatch(msg);
            }

        } catch (IOException e) {
            System.out.println("Client socket disconnected: " + e.getMessage());
        } finally {
            close();
        }
    }
    private void dispatch(Message msg) {
        try {
            switch (msg) {
                case CreateGameRequest m ->
                        server.createGame(m.token(), m.numPlayers(), m.nickname(), m.totem());

                case JoinGameRequest m ->
                        server.joinGame(m.token(), m.gameId(), m.nickname(), m.totem());

                case PlaceTotemRequest m ->
                        server.placeTotem(m.token(), m.tileId());

                case PickCardRequest m ->
                        server.pickCard(m.token(), m.cardId(), m.isUpperRow());

                default ->
                        send(new ErrorMessage("Unknown message type: " + msg.getType()));
            }
        } catch (RemoteException e) {
            send(new ErrorMessage("Server error: " + e.getMessage()));
        }
    }

    @Override
    public void reportError(GameException e) throws RemoteException {
        send(new ErrorMessage(e.getMessage()));
    }

    @Override
    public void showUpdate(GameCreatedEvent e) throws RemoteException {
        send(new GameCreatedMessage(e.gameId()));
    }

    @Override
    public void showUpdate(CardPickedEvent event) throws RemoteException {
        send(new UpdateMessage("CARD_PICKED", gson.toJson(event)));
    }

    @Override
    public void showUpdate(FoodBonusPickedEvent event) throws RemoteException {
        send(new UpdateMessage("FOOD_BONUS_PICKED", gson.toJson(event)));
    }

    @Override
    public void showUpdate(GameStartedEvent event) throws RemoteException {
        send(new UpdateMessage("GAME_STARTED", gson.toJson(event)));
    }

    @Override
    public void showUpdate(PlayerJoinedEvent event) throws RemoteException {
        send(new UpdateMessage("PLAYER_JOINED", gson.toJson(event)));
    }

    @Override
    public void showUpdate(ScoreUpdatedEvent event) throws RemoteException {
        send(new UpdateMessage("SCORE_UPDATED", gson.toJson(event)));
    }

    @Override
    public void showUpdate(TotemPlacedEvent event) throws RemoteException {
        send(new UpdateMessage("TOTEM_PLACED", gson.toJson(event)));
    }

    @Override
    public void showUpdate(TurnChangedEvent event) throws RemoteException {
        send(new UpdateMessage("TURN_CHANGED", gson.toJson(event)));
    }

    @Override
    public void showUpdate(EndOfTurnEvent event) throws RemoteException {
        send(new UpdateMessage("END_OF_TURN", gson.toJson(event)));
    }

    @Override
    public void showUpdate(RowsUpdatedEvent event) throws RemoteException {
        send(new UpdateMessage("ROWS_UPDATED", gson.toJson(event)));
    }

    private synchronized void send(Message msg) {
        out.println(MessageSerializer.serialize(msg));
    }

    private void close() {
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }
}