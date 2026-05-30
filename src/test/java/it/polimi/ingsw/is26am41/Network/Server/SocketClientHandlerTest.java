/*package it.polimi.ingsw.is26am41.Network.Server;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.*;
import it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages.*;
import it.polimi.ingsw.is26am41.Network.SocketMessages.Message;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;
import it.polimi.ingsw.is26am41.Network.SocketMessages.ServerMessages.ErrorMessage;
import it.polimi.ingsw.is26am41.Network.SocketMessages.ServerMessages.TokenMessage;
import org.junit.jupiter.api.Test;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SocketClientHandlerTest {

    @Test
    void run_whenCreateGameRequestReceived_callsServerCreateGame() throws Exception {
        TestConnection c = newConnection();
        Server server = mock(Server.class);
        SocketClientHandler handler = new SocketClientHandler(c.serverSideSocket, server);

        new Thread(handler).start();

        Totem totem = Totem.values()[0];
        c.clientOut.writeObject(new CreateGameRequest("token123", 2, "Alice", totem));
        c.clientOut.flush();

        verify(server, timeout(1000)).connect(handler);
        verify(server, timeout(1000)).createGame("token123", 2, "Alice", totem);

        c.close(handler);
    }

    @Test
    void run_whenJoinGameRequestReceived_callsServerJoinGame() throws Exception {
        TestConnection c = newConnection();
        Server server = mock(Server.class);
        SocketClientHandler handler = new SocketClientHandler(c.serverSideSocket, server);

        new Thread(handler).start();

        Totem totem = Totem.values()[0];
        c.clientOut.writeObject(new JoinGameRequest("token123", 7, "Bob", totem));
        c.clientOut.flush();

        verify(server, timeout(1000)).joinGame("token123", 7, "Bob", totem);

        c.close(handler);
    }

    @Test
    void run_whenPlaceTotemRequestReceived_callsServerPlaceTotem() throws Exception {
        TestConnection c = newConnection();
        Server server = mock(Server.class);
        SocketClientHandler handler = new SocketClientHandler(c.serverSideSocket, server);

        new Thread(handler).start();

        c.clientOut.writeObject(new PlaceTotemRequest("token123", 'B'));
        c.clientOut.flush();

        verify(server, timeout(1000)).placeTotem("token123", 'B');

        c.close(handler);
    }

    @Test
    void run_whenPickCardRequestReceived_callsServerPickCard() throws Exception {
        TestConnection c = newConnection();
        Server server = mock(Server.class);
        SocketClientHandler handler = new SocketClientHandler(c.serverSideSocket, server);

        new Thread(handler).start();

        c.clientOut.writeObject(new PickCardRequest("token123", 42));
        c.clientOut.flush();

        verify(server, timeout(1000)).pickCard("token123", 42);

        c.close(handler);
    }

    @Test
    void run_whenSkipExtraPickRequestReceived_callsServerSkipExtraPick() throws Exception {
        TestConnection c = newConnection();
        Server server = mock(Server.class);
        SocketClientHandler handler = new SocketClientHandler(c.serverSideSocket, server);

        new Thread(handler).start();

        c.clientOut.writeObject(new SkipExtraPickRequest("token123"));
        c.clientOut.flush();

        verify(server, timeout(1000)).skipExtraPick("token123");

        c.close(handler);
    }

    @Test
    void run_whenGetGamesRequestReceived_callsServerGetGames() throws Exception {
        TestConnection c = newConnection();
        Server server = mock(Server.class);
        SocketClientHandler handler = new SocketClientHandler(c.serverSideSocket, server);

        new Thread(handler).start();

        c.clientOut.writeObject(new GetGamesRequest("token123"));
        c.clientOut.flush();

        verify(server, timeout(1000)).getGames("token123");

        c.close(handler);
    }

    @Test
    void run_whenRefreshGamesRequestReceived_callsServerRefreshGames() throws Exception {
        TestConnection c = newConnection();
        Server server = mock(Server.class);
        SocketClientHandler handler = new SocketClientHandler(c.serverSideSocket, server);

        new Thread(handler).start();

        c.clientOut.writeObject(new RefreshGamesRequest("token123"));
        c.clientOut.flush();

        verify(server, timeout(1000)).refreshGames("token123");

        c.close(handler);
    }

    @Test
    void setToken_sendsTokenMessageToClient() throws Exception {
        TestConnection c = newConnection();
        Server server = mock(Server.class);
        SocketClientHandler handler = new SocketClientHandler(c.serverSideSocket, server);
        ObjectInputStream clientIn = new ObjectInputStream(c.clientSocket.getInputStream());

        handler.setToken("abc123");

        Object received = clientIn.readObject();

        assertInstanceOf(TokenMessage.class, received);
        assertEquals("abc123", ((TokenMessage) received).token());

        c.close(handler);
    }

    @Test
    void reportError_sendsErrorMessageToClient() throws Exception {
        TestConnection c = newConnection();
        Server server = mock(Server.class);
        SocketClientHandler handler = new SocketClientHandler(c.serverSideSocket, server);
        ObjectInputStream clientIn = new ObjectInputStream(c.clientSocket.getInputStream());

        GameException exception = mock(GameException.class);
        when(exception.getMessage()).thenReturn("errore di gioco");

        handler.reportError(exception);

        Object received = clientIn.readObject();

        assertInstanceOf(ErrorMessage.class, received);
        assertEquals("errore di gioco", ((ErrorMessage) received).error());

        c.close(handler);
    }

    @Test
    void run_whenServerThrowsRemoteException_sendsErrorMessage() throws Exception {
        TestConnection c = newConnection();
        Server server = mock(Server.class);
        SocketClientHandler handler = new SocketClientHandler(c.serverSideSocket, server);
        ObjectInputStream clientIn = new ObjectInputStream(c.clientSocket.getInputStream());

        Totem totem = Totem.values()[0];

        doThrow(new RemoteException("boom"))
                .when(server)
                .createGame("token123", 2, "Alice", totem);

        new Thread(handler).start();

        c.clientOut.writeObject(new CreateGameRequest("token123", 2, "Alice", totem));
        c.clientOut.flush();

        Object received = clientIn.readObject();

        assertInstanceOf(ErrorMessage.class, received);
        assertEquals("Server error: boom", ((ErrorMessage) received).error());

        c.close(handler);
    }

    @Test
    void run_whenUnknownMessageReceived_sendsUnknownMessageError() throws Exception {
        TestConnection c = newConnection();
        Server server = mock(Server.class);
        SocketClientHandler handler = new SocketClientHandler(c.serverSideSocket, server);
        ObjectInputStream clientIn = new ObjectInputStream(c.clientSocket.getInputStream());

        new Thread(handler).start();

        c.clientOut.writeObject(new UnknownTestMessage());
        c.clientOut.flush();

        Object received = clientIn.readObject();

        assertInstanceOf(ErrorMessage.class, received);
        assertTrue(((ErrorMessage) received).error().contains("Unknown message type"));

        c.close(handler);
    }

    @Test
    void showUpdate_gameListEvent_sendsEventToClient() throws Exception {
        GameListEvent event = new GameListEvent(new ArrayList<>(), false);
        assertObjectSent(event, handler -> handler.showUpdate(event));
    }

    @Test
    void showUpdate_gameCreatedEvent_sendsEventToClient() throws Exception {
        GameCreatedEvent event = new GameCreatedEvent(1, "Alice", Totem.values()[0], 2);
        assertObjectSent(event, handler -> handler.showUpdate(event));
    }

    @Test
    void showUpdate_gameStartedEvent_sendsEventToClient() throws Exception {
        GameStartedEvent event = new GameStartedEvent(
                List.of("Alice", "Bob"),
                List.of(Totem.values()[0], Totem.values()[1]),
                Map.of("Alice", 2, "Bob", 3),
                List.of('B', 'C', 'D'),
                List.of(1, 2),
                List.of(3, 4),
                List.of(96),
                List.of(84),
                List.of(87),
                Era.I,
                1
        );

        assertObjectSent(event, handler -> handler.showUpdate(event));
    }

    @Test
    void showUpdate_cardPickedEvent_sendsEventToClient() throws Exception {
        CardPickedEvent event = new CardPickedEvent(
                "Alice",
                null,
                3,
                5,
                1,
                0,
                true
        );

        assertObjectSent(event, handler -> handler.showUpdate(event));
    }

    @Test
    void showUpdate_foodBonusPickedEvent_sendsEventToClient() throws Exception {
        FoodBonusPickedEvent event = new FoodBonusPickedEvent(
                "Alice",
                2,
                null,
                null
        );

        assertObjectSent(event, handler -> handler.showUpdate(event));
    }

    @Test
    void showUpdate_endOfTurnEvent_sendsEventToClient() throws Exception {
        EndOfTurnEvent event = new EndOfTurnEvent(null, null, true);
        assertObjectSent(event, handler -> handler.showUpdate(event));
    }

    @Test
    void showUpdate_rowsUpdatedEvent_sendsEventToClient() throws Exception {
        RowsUpdatedEvent event = new RowsUpdatedEvent(null, null, Era.I, 1);
        assertObjectSent(event, handler -> handler.showUpdate(event));
    }

    @Test
    void showUpdate_totemPlacedEvent_sendsEventToClient() throws Exception {
        TotemPlacedEvent event = new TotemPlacedEvent("Alice", null, null);
        assertObjectSent(event, handler -> handler.showUpdate(event));
    }

    @Test
    void showUpdate_gameEndedEvent_sendsEventToClient() throws Exception {
        GameEndedEvent event = new GameEndedEvent(
                1,
                Map.of("Alice", 20, "Bob", 15),
                Map.of("Alice", 3, "Bob", 1)
        );

        assertObjectSent(event, handler -> handler.showUpdate(event));
    }

    @Test
    void showUpdate_cavePaintingResolvedEvent_sendsEventToClient() throws Exception {
        CavePaintingResolvedEvent event = new CavePaintingResolvedEvent(
                Map.of("Alice", 3, "Bob", -2)
        );

        assertObjectSent(event, handler -> handler.showUpdate(event));
    }

    @Test
    void showUpdate_shamanicRitualResolvedEvent_sendsEventToClient() throws Exception {
        ShamanicRitualResolvedEvent event = new ShamanicRitualResolvedEvent(
                Map.of("Alice", 10),
                Map.of("Bob", -5)
        );

        assertObjectSent(event, handler -> handler.showUpdate(event));
    }

    @Test
    void showUpdate_sustenanceResolvedEvent_sendsEventToClient() throws Exception {
        SustenanceResolvedEvent event = new SustenanceResolvedEvent(
                Map.of("Alice", -2),
                Map.of("Alice", -3)
        );

        assertObjectSent(event, handler -> handler.showUpdate(event));
    }

    @Test
    void showUpdate_playerJoinedEvent_sendsEventToClient() throws Exception {
        PlayerJoinedEvent event = new PlayerJoinedEvent("Bob", Totem.values()[0], 1);
        assertObjectSent(event, handler -> handler.showUpdate(event));
    }

    @Test
    void showUpdate_turnChangedEvent_sendsEventToClient() throws Exception {
        TurnChangedEvent event = new TurnChangedEvent("Alice", "PLACE_TOTEM", true);
        assertObjectSent(event, handler -> handler.showUpdate(event));
    }

    @Test
    void showUpdate_skippedExtraPickEvent_sendsEventToClient() throws Exception {
        SkippedExtraPickEvent event = new SkippedExtraPickEvent("Alice");
        assertObjectSent(event, handler -> handler.showUpdate(event));
    }

    @Test
    void showUpdate_huntResolvedEvent_sendsEventToClient() throws Exception {
        HuntResolvedEvent event = new HuntResolvedEvent(
                Map.of("Alice", 4),
                Map.of("Alice", 2)
        );

        assertObjectSent(event, handler -> handler.showUpdate(event));
    }

    @Test
    void close_closesSocket() throws Exception {
        TestConnection c = newConnection();
        Server server = mock(Server.class);
        SocketClientHandler handler = new SocketClientHandler(c.serverSideSocket, server);

        handler.close();

        assertTrue(c.serverSideSocket.isClosed());

        c.clientSocket.close();
        c.serverSocket.close();
    }

    @Test
    void run_whenClientDisconnects_threadTerminatesCleanly() throws Exception {
        TestConnection c = newConnection();
        Server server = mock(Server.class);
        SocketClientHandler handler = new SocketClientHandler(c.serverSideSocket, server);

        Thread thread = new Thread(handler);
        thread.start();

        verify(server, timeout(1000)).connect(handler);

        c.clientSocket.close();
        thread.join(1000);
        assertFalse(thread.isAlive());
        assertTrue(c.serverSideSocket.isClosed());

        c.serverSocket.close();
    }

    @Test
    void send_whenIOExceptionOccurs_shouldNotThrowException() throws Exception {
        TestConnection c = newConnection();
        Server server = mock(Server.class);
        SocketClientHandler handler = new SocketClientHandler(c.serverSideSocket, server);

        c.clientSocket.close();
        GameListEvent event = new GameListEvent(new ArrayList<>(), false);

        assertDoesNotThrow(() -> handler.showUpdate(event));

        c.serverSocket.close();
    }

    private void assertObjectSent(Object expected, ThrowingConsumer<SocketClientHandler> action) throws Exception {
        TestConnection c = newConnection();
        Server server = mock(Server.class);
        SocketClientHandler handler = new SocketClientHandler(c.serverSideSocket, server);
        ObjectInputStream clientIn = new ObjectInputStream(c.clientSocket.getInputStream());

        action.accept(handler);

        Object received = clientIn.readObject();

        assertEquals(expected, received);

        c.close(handler);
    }

    private TestConnection newConnection() throws Exception {
        ServerSocket serverSocket = new ServerSocket(0);
        Socket clientSocket = new Socket("localhost", serverSocket.getLocalPort());
        Socket serverSideSocket = serverSocket.accept();

        ObjectOutputStream clientOut =
                new ObjectOutputStream(clientSocket.getOutputStream());
        clientOut.flush();

        return new TestConnection(serverSocket, clientSocket, serverSideSocket, clientOut);
    }

    private record TestConnection(
            ServerSocket serverSocket,
            Socket clientSocket,
            Socket serverSideSocket,
            ObjectOutputStream clientOut
    ) {
        void close(SocketClientHandler handler) throws Exception {
            clientSocket.close();
            serverSocket.close();
            handler.close();
        }
    }

    @FunctionalInterface
    private interface ThrowingConsumer<T> {
        void accept(T t) throws Exception;
    }

    private record UnknownTestMessage() implements Message {
        @Override
        public MessageType getType() {
            return null;
        }
    }
}

 */