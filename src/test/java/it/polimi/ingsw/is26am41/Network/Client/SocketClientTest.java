/*package it.polimi.ingsw.is26am41.Network.Client;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.*;
import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientModelInterface;
import it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages.*;
import it.polimi.ingsw.is26am41.Network.SocketMessages.ServerMessages.ErrorMessage;
import org.junit.jupiter.api.Test;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class SocketClientTest {

    private static final String TOKEN = "token123";
    private static final Totem TOTEM_1 = Totem.values()[0];
    private static final Totem TOTEM_2 = Totem.values()[1];

    @Test
    void createGame_shouldSendCreateGameRequestWithCorrectParameters() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);
        setToken(c.client, TOKEN);

        c.client.createGame(2, "Alice", TOTEM_1);

        Object received = c.serverIn.readObject();

        assertInstanceOf(CreateGameRequest.class, received);
        assertEquals(TOKEN, property(received, "token"));
        assertEquals(2, property(received, "numPlayers"));
        assertEquals("Alice", property(received, "nickname"));
        assertEquals(TOTEM_1, property(received, "totem"));

        c.close();
    }

    @Test
    void joinGame_shouldSendJoinGameRequestWithCorrectParameters() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);
        setToken(c.client, TOKEN);

        c.client.joinGame(7, "Bob", TOTEM_2);

        Object received = c.serverIn.readObject();

        assertInstanceOf(JoinGameRequest.class, received);
        assertEquals(TOKEN, property(received, "token"));
        assertEquals(7, property(received, "gameId"));
        assertEquals("Bob", property(received, "nickname"));
        assertEquals(TOTEM_2, property(received, "totem"));

        c.close();
    }

    @Test
    void placeTotem_shouldSendPlaceTotemRequestWithCorrectParameters() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);
        setToken(c.client, TOKEN);

        c.client.placeTotem('B');

        Object received = c.serverIn.readObject();

        assertInstanceOf(PlaceTotemRequest.class, received);
        assertEquals(TOKEN, property(received, "token"));
        assertEquals('B', property(received, "tileId"));

        c.close();
    }

    @Test
    void pickCard_shouldSendPickCardRequestWithCorrectParameters() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);
        setToken(c.client, TOKEN);

        c.client.pickCard(42);

        Object received = c.serverIn.readObject();

        assertInstanceOf(PickCardRequest.class, received);
        assertEquals(TOKEN, property(received, "token"));
        assertEquals(42, property(received, "cardId"));

        c.close();
    }

    @Test
    void skipExtraPick_shouldSendSkipExtraPickRequestWithCorrectToken() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);
        setToken(c.client, TOKEN);

        c.client.skipExtraPick();

        Object received = c.serverIn.readObject();

        assertInstanceOf(SkipExtraPickRequest.class, received);
        assertEquals(TOKEN, property(received, "token"));

        c.close();
    }

    @Test
    void showGames_shouldSendGetGamesRequestWithCorrectToken() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);
        setToken(c.client, TOKEN);

        c.client.showGames();

        Object received = c.serverIn.readObject();

        assertInstanceOf(GetGamesRequest.class, received);
        assertEquals(TOKEN, property(received, "token"));

        c.close();
    }

    @Test
    void refreshGames_shouldSendRefreshGamesRequestWithCorrectToken() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);
        setToken(c.client, TOKEN);

        c.client.refreshGames();

        Object received = c.serverIn.readObject();

        assertInstanceOf(RefreshGamesRequest.class, received);
        assertEquals(TOKEN, property(received, "token"));

        c.close();
    }

    @Test
    void handleServerMessage_whenErrorMessageReceived_shouldNotifyModelError() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);

        handleServerMessage(c.client, new ErrorMessage("errore di gioco"));

        verify(model).notifyError(argThat(error ->
                error.getMessage().equals("errore di gioco")
        ));

        c.close();
    }

    @Test
    void handleServerMessage_whenGameCreatedEventReceived_shouldVisitModel() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);

        GameCreatedEvent event = new GameCreatedEvent(1, "Alice", TOTEM_1, 2);

        handleServerMessage(c.client, event);

        verify(model).visit(event);

        c.close();
    }

    @Test
    void handleServerMessage_whenPlayerJoinedEventReceived_shouldVisitModel() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);

        PlayerJoinedEvent event = new PlayerJoinedEvent("Bob", TOTEM_2, 1);

        handleServerMessage(c.client, event);

        verify(model).visit(event);

        c.close();
    }

    @Test
    void handleServerMessage_whenGameStartedEventReceived_shouldVisitModel() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);

        GameStartedEvent event = validGameStartedEvent();

        handleServerMessage(c.client, event);

        verify(model).visit(event);

        c.close();
    }

    @Test
    void handleServerMessage_whenTotemPlacedEventReceived_shouldVisitModel() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);

        SlotClearedDTO cleared = mock(SlotClearedDTO.class);
        TileBusyDTO occupied = mock(TileBusyDTO.class);

        TotemPlacedEvent event = new TotemPlacedEvent(
                "Alice",
                cleared,
                occupied
        );

        handleServerMessage(c.client, event);

        verify(model).visit(event);

        c.close();
    }

    @Test
    void handleServerMessage_whenCardPickedEventReceived_shouldVisitModel() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);

        CardAcquiredDTO cardAcquired = mock(CardAcquiredDTO.class);

        CardPickedEvent event = new CardPickedEvent(
                "Alice",
                cardAcquired,
                3,
                5,
                1,
                0,
                true
        );

        handleServerMessage(c.client, event);

        verify(model).visit(event);

        c.close();
    }

    @Test
    void handleServerMessage_whenFoodBonusPickedEventReceived_shouldVisitModel() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);

        TileFreedDTO freed = mock(TileFreedDTO.class);
        SlotSetDTO slotSet = mock(SlotSetDTO.class);

        FoodBonusPickedEvent event = new FoodBonusPickedEvent(
                "Alice",
                2,
                freed,
                slotSet
        );

        handleServerMessage(c.client, event);

        verify(model).visit(event);

        c.close();
    }

    @Test
    void handleServerMessage_whenTurnChangedEventReceived_shouldVisitModel() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);

        TurnChangedEvent event = new TurnChangedEvent("Alice", "PLACE_TOTEM", true);

        handleServerMessage(c.client, event);

        verify(model).visit(event);

        c.close();
    }

    @Test
    void handleServerMessage_whenEndOfTurnEventReceived_shouldVisitModel() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);

        SlotSetDTO slot = mock(SlotSetDTO.class);
        TileFreedDTO tile = mock(TileFreedDTO.class);

        EndOfTurnEvent event = new EndOfTurnEvent(
                slot,
                tile,
                true
        );

        handleServerMessage(c.client, event);

        verify(model).visit(event);

        c.close();
    }

    @Test
    void handleServerMessage_whenRowsUpdatedEventReceived_shouldVisitModel() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);

        RowDTO upper = mock(RowDTO.class);
        RowDTO lower = mock(RowDTO.class);

        RowsUpdatedEvent event = new RowsUpdatedEvent(
                upper,
                lower,
                Era.I,
                1
        );

        handleServerMessage(c.client, event);

        verify(model).visit(event);

        c.close();
    }

    @Test
    void handleServerMessage_whenGameEndedEventReceived_shouldVisitModel() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);

        GameEndedEvent event = new GameEndedEvent(
                1,
                Map.of("Alice", 20, "Bob", 15),
                Map.of("Alice", 3, "Bob", 1)
        );

        handleServerMessage(c.client, event);

        verify(model).visit(event);

        c.close();
    }

    @Test
    void handleServerMessage_whenSkippedExtraPickEventReceived_shouldVisitModel() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);

        SkippedExtraPickEvent event = new SkippedExtraPickEvent("Alice");

        handleServerMessage(c.client, event);

        verify(model).visit(event);

        c.close();
    }

    @Test
    void handleServerMessage_whenGameListEventReceived_shouldVisitModel() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);

        GameListEvent event = new GameListEvent(new ArrayList<>(), false);

        handleServerMessage(c.client, event);

        verify(model).visit(event);

        c.close();
    }

    @Test
    void handleServerMessage_whenHuntResolvedEventReceived_shouldVisitModel() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);

        HuntResolvedEvent event = new HuntResolvedEvent(
                Map.of("Alice", 4),
                Map.of("Alice", 2)
        );

        handleServerMessage(c.client, event);

        verify(model).visit(event);

        c.close();
    }

    @Test
    void handleServerMessage_whenSustenanceResolvedEventReceived_shouldVisitModel() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);

        SustenanceResolvedEvent event = new SustenanceResolvedEvent(
                Map.of("Alice", -2),
                Map.of("Alice", -3)
        );

        handleServerMessage(c.client, event);

        verify(model).visit(event);

        c.close();
    }

    @Test
    void handleServerMessage_whenCavePaintingResolvedEventReceived_shouldVisitModel() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);

        CavePaintingResolvedEvent event = new CavePaintingResolvedEvent(
                Map.of("Alice", 3, "Bob", -2)
        );

        handleServerMessage(c.client, event);

        verify(model).visit(event);

        c.close();
    }

    @Test
    void handleServerMessage_whenShamanicRitualResolvedEventReceived_shouldVisitModel() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);

        ShamanicRitualResolvedEvent event = new ShamanicRitualResolvedEvent(
                Map.of("Alice", 10),
                Map.of("Bob", -5)
        );

        handleServerMessage(c.client, event);

        verify(model).visit(event);

        c.close();
    }

    @Test
    void handleServerMessage_whenUnexpectedObjectReceived_shouldNotUpdateModel() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);

        handleServerMessage(c.client, "unexpected");

        verifyNoInteractions(model);

        c.close();
    }

    @Test
    void close_shouldCloseSocket() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);

        c.client.close();

        assertTrue(c.clientSocket.isClosed());

        c.serverSideSocket.close();
        c.serverSocket.close();
    }

    @Test
    void send_whenSocketIsClosed_shouldNotThrowException() throws Exception {
        ClientModelInterface model = mock(ClientModelInterface.class);
        TestConnection c = newConnectionWithClient(model);
        setToken(c.client, TOKEN);

        c.serverSideSocket.close();

        assertDoesNotThrow(() ->
                c.client.createGame(2, "Alice", TOTEM_1)
        );

        c.client.close();
        c.serverSocket.close();
    }

    private TestConnection newConnectionWithClient(ClientModelInterface model) throws Exception {
        ServerSocket serverSocket = new ServerSocket(0);
        Socket clientSocket = new Socket("localhost", serverSocket.getLocalPort());
        Socket serverSideSocket = serverSocket.accept();

        ObjectOutputStream serverOut =
                new ObjectOutputStream(serverSideSocket.getOutputStream());
        serverOut.flush();

        SocketClient client = newSocketClient(clientSocket, model);

        ObjectInputStream serverIn =
                new ObjectInputStream(serverSideSocket.getInputStream());

        return new TestConnection(
                serverSocket,
                clientSocket,
                serverSideSocket,
                serverOut,
                serverIn,
                client
        );
    }

    private SocketClient newSocketClient(Socket socket, ClientModelInterface model) throws Exception {
        Constructor<SocketClient> constructor =
                SocketClient.class.getDeclaredConstructor(Socket.class, ClientModelInterface.class);

        constructor.setAccessible(true);

        return constructor.newInstance(socket, model);
    }

    private void setToken(SocketClient client, String token) throws Exception {
        Field tokenField = SocketClient.class.getDeclaredField("token");
        tokenField.setAccessible(true);
        tokenField.set(client, token);
    }

    private void handleServerMessage(SocketClient client, Object message) throws Exception {
        Method method = SocketClient.class.getDeclaredMethod("handleServerMessage", Object.class);
        method.setAccessible(true);
        method.invoke(client, message);
    }

    private Object property(Object object, String propertyName) throws Exception {
        try {
            Method accessor = object.getClass().getDeclaredMethod(propertyName);
            accessor.setAccessible(true);
            return accessor.invoke(object);
        } catch (NoSuchMethodException ignored) {
            Field field = object.getClass().getDeclaredField(propertyName);
            field.setAccessible(true);
            return field.get(object);
        }
    }

    private GameStartedEvent validGameStartedEvent() {
        return new GameStartedEvent(
                List.of("Alice", "Bob"),
                List.of(TOTEM_1, TOTEM_2),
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
    }

    private record TestConnection(
            ServerSocket serverSocket,
            Socket clientSocket,
            Socket serverSideSocket,
            ObjectOutputStream serverOut,
            ObjectInputStream serverIn,
            SocketClient client
    ) {
        void close() throws Exception {
            client.close();
            serverSideSocket.close();
            serverSocket.close();
        }
    }
}

 */