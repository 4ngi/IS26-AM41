package it.polimi.ingsw.is26am41.Network.Client.Socket;

import com.google.gson.Gson;
import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientModel;
import it.polimi.ingsw.is26am41.Network.Client.ClientActionsInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;
import it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages.*;
import it.polimi.ingsw.is26am41.Network.SocketMessages.ServerMessages.*;
import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageSerializer;

import java.io.*;
import java.net.Socket;
import java.rmi.RemoteException;

public class SocketClient implements ClientActionsInterface {

    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;
    private final ClientModel model;
    private String token;
    private final Gson gson = new Gson();



    private SocketClient(Socket socket, ClientModel model) throws IOException {
        this.socket = socket;
        this.model  = model;

        this.in = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
        );

        this.out = new PrintWriter(
                new BufferedWriter(
                        new OutputStreamWriter(socket.getOutputStream())
                ),
                true
        );
    }

    public static SocketClient connect(String host, ClientModel model) throws IOException {
        Socket socket = new Socket(host, 1235);
        SocketClient client = new SocketClient(socket, model);

        //TODO: controlla che sia effettivamente un token message
        TokenMessage tokenMessage = (TokenMessage) MessageSerializer.deserialize(client.in.readLine());
        client.token = tokenMessage.token();
        System.out.println("Connected to socket server");

        //listener
        new Thread(client::listenToServer).start();

        return client;
    }

    private void listenToServer() {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                Message msg = MessageSerializer.deserialize(line);
                if (msg == null) continue;
                handleServerMessage(msg);
            }
        } catch (IOException e) {
            System.out.println("Disconnected from server: " + e.getMessage());
        } finally {
            close();
        }
    }


    private void handleServerMessage(Message msg) {
        switch (msg) {
            case ErrorMessage m -> {
                System.out.println("Server error: " + m.error());
            }

            case UpdateMessage m -> {
                handleUpdate(m);
            }

            case GameCreatedMessage m -> {
                System.out.println("Game created: " + m.gameId());
            }

            default -> {
                System.out.println("Unexpected message from server: " + msg.getType());
            }
        }
    }

    private void handleUpdate(UpdateMessage m) {
        switch (m.eventType()) {
            case "GAME_CREATED" -> {
                GameCreatedEvent event = gson.fromJson(m.eventJson(), GameCreatedEvent.class);
                model.visit(event);
            }

            case "CARD_PICKED" -> {
                CardPickedEvent event = gson.fromJson(m.eventJson(), CardPickedEvent.class);
                model.visit(event);
            }

            case "FOOD_BONUS_PICKED" -> {
                FoodBonusPickedEvent event = gson.fromJson(m.eventJson(), FoodBonusPickedEvent.class);
                model.visit(event);
            }

            case "GAME_STARTED" -> {
                GameStartedEvent event = gson.fromJson(m.eventJson(), GameStartedEvent.class);
                model.visit(event);
            }

            case "PLAYER_JOINED" -> {
                PlayerJoinedEvent event = gson.fromJson(m.eventJson(), PlayerJoinedEvent.class);
                model.visit(event);
            }

            case "GAME_ENDED" -> {
                GameEndedEvent event = gson.fromJson(m.eventJson(), GameEndedEvent.class);
                model.visit(event);
            }

            case "TOTEM_PLACED" -> {
                TotemPlacedEvent event = gson.fromJson(m.eventJson(), TotemPlacedEvent.class);
                model.visit(event);
            }

            case "TURN_CHANGED" -> {
                TurnChangedEvent event = gson.fromJson(m.eventJson(), TurnChangedEvent.class);
                model.visit(event);
            }

            case "END_OF_TURN" -> {
                EndOfTurnEvent event = gson.fromJson(m.eventJson(), EndOfTurnEvent.class);
                model.visit(event);
            }

            case "ROWS_UPDATED" -> {
                RowsUpdatedEvent event = gson.fromJson(m.eventJson(), RowsUpdatedEvent.class);
                model.visit(event);
            }

            default -> System.out.println("Unknown update type: " + m.eventType());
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
    public void skipExtraPick() throws RemoteException {
        //TODO implement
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
