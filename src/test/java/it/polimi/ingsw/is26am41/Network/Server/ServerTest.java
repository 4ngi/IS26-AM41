package it.polimi.ingsw.is26am41.Network.Server;

import it.polimi.ingsw.is26am41.Controller.Controller;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameListEvent;
import it.polimi.ingsw.is26am41.Network.Client.CModel.GameInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.AbstractExecutorService;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ServerTest {

    private Controller controller;
    private Server server;

    @BeforeEach
    void setUp() throws RemoteException {
        controller = mock(Controller.class);
        server = new Server(controller, new DirectExecutorService());
    }

    @Test
    void connect_shouldAssignTokenToClient() throws RemoteException {
        VirtualView client = mock(VirtualView.class);

        String token = connectClient(client);

        verify(client).setToken(token);
    }

    @Test
    void connect_shouldAssignDifferentTokensToDifferentClients() throws RemoteException {
        VirtualView client1 = mock(VirtualView.class);
        VirtualView client2 = mock(VirtualView.class);

        String token1 = connectClient(client1);
        String token2 = connectClient(client2);

        assertNotEquals(token1, token2);
    }

    @Test
    void createGame_shouldCallControllerWithGameIdZeroAndClientView() throws Exception {
        VirtualView client = mock(VirtualView.class);
        String token = connectClient(client);

        server.createGame(token, 2, "Alice", Totem.RED);

        verify(controller).createGame("Alice", Totem.RED, 2, 0, client, server);
    }

    @Test
    void createGame_shouldIncrementGameIdForEachNewGame() throws Exception {
        VirtualView client1 = mock(VirtualView.class);
        VirtualView client2 = mock(VirtualView.class);

        String token1 = connectClient(client1);
        String token2 = connectClient(client2);

        server.createGame(token1, 2, "Alice", Totem.RED);
        server.createGame(token2, 2, "Bob", Totem.BLUE);

        verify(controller).createGame("Alice", Totem.RED, 2, 0, client1, server);
        verify(controller).createGame("Bob", Totem.BLUE, 2, 1, client2, server);
    }

    @Test
    void createGame_shouldSaveClientInfoUsedByNextMoves() throws Exception {
        VirtualView client = mock(VirtualView.class);
        String token = connectClient(client);

        server.createGame(token, 2, "Alice", Totem.RED);

        server.placeTotem(token, 'B');
        server.pickCard(token, 42);
        server.skipExtraPick(token);

        verify(controller).placeTotem(0, "Alice", 'B');
        verify(controller).pickCard(0, "Alice", 42);
        verify(controller).skipExtraPick(0, "Alice");
    }

    @Test
    void createGame_whenControllerThrowsGameException_shouldReportErrorToClient() throws Exception {
        VirtualView client = mock(VirtualView.class);
        String token = connectClient(client);
        GameException exception = mock(GameException.class);

        doThrow(exception).when(controller)
                .createGame(anyString(), any(), anyInt(), anyInt(), any(),  any());

        server.createGame(token, 2, "Alice", Totem.RED);

        verify(client).reportError(exception);
    }

    @Test
    void createGame_whenReportErrorThrowsRemoteException_shouldNotPropagateException() throws Exception {
        VirtualView client = mock(VirtualView.class);
        String token = connectClient(client);
        GameException exception = mock(GameException.class);

        doThrow(exception).when(controller)
                .createGame(anyString(), any(), anyInt(), anyInt(), any(),  any());
        doThrow(new RemoteException()).when(client).reportError(exception);

        assertDoesNotThrow(() ->
                server.createGame(token, 2, "Alice", Totem.RED)
        );
    }

    @Test
    void joinGame_shouldCallControllerWithCorrectArguments() throws Exception {
        VirtualView client = mock(VirtualView.class);
        String token = connectClient(client);

        server.joinGame(token, 7, "Alice", Totem.RED);

        verify(controller).joinGame(7, "Alice", Totem.RED, client);
    }

    @Test
    void joinGame_shouldSaveClientInfoUsedByNextMoves() throws Exception {
        VirtualView client = mock(VirtualView.class);
        String token = connectClient(client);

        server.joinGame(token, 7, "Alice", Totem.RED);

        server.placeTotem(token, 'C');
        server.pickCard(token, 11);
        server.skipExtraPick(token);

        verify(controller).placeTotem(7, "Alice", 'C');
        verify(controller).pickCard(7, "Alice", 11);
        verify(controller).skipExtraPick(7, "Alice");
    }

    @Test
    void joinGame_whenControllerThrowsGameException_shouldReportErrorToClient() throws Exception {
        VirtualView client = mock(VirtualView.class);
        String token = connectClient(client);
        GameException exception = mock(GameException.class);

        doThrow(exception).when(controller)
                .joinGame(anyInt(), anyString(), any(), any());

        server.joinGame(token, 7, "Alice", Totem.RED);

        verify(client).reportError(exception);
    }

    @Test
    void joinGame_whenReportErrorThrowsRemoteException_shouldNotPropagateException() throws Exception {
        VirtualView client = mock(VirtualView.class);
        String token = connectClient(client);
        GameException exception = mock(GameException.class);

        doThrow(exception).when(controller)
                .joinGame(anyInt(), anyString(), any(), any());
        doThrow(new RemoteException()).when(client).reportError(exception);

        assertDoesNotThrow(() ->
                server.joinGame(token, 7, "Alice", Totem.RED)
        );
    }

    @Test
    void placeTotem_whenControllerThrowsGameException_shouldReportErrorToClient() throws Exception {
        VirtualView client = mock(VirtualView.class);
        String token = connectClient(client);
        server.joinGame(token, 3, "Alice", Totem.RED);

        GameException exception = mock(GameException.class);
        doThrow(exception).when(controller).placeTotem(3, "Alice", 'B');

        server.placeTotem(token, 'B');

        verify(client).reportError(exception);
    }

    @Test
    void placeTotem_whenReportErrorThrowsRemoteException_shouldNotPropagateException() throws Exception {
        VirtualView client = mock(VirtualView.class);
        String token = connectClient(client);
        server.joinGame(token, 3, "Alice", Totem.RED);

        GameException exception = mock(GameException.class);
        doThrow(exception).when(controller).placeTotem(anyInt(), anyString(), anyChar());
        doThrow(new RemoteException()).when(client).reportError(exception);

        assertDoesNotThrow(() ->
                server.placeTotem(token, 'B')
        );
    }

    @Test
    void pickCard_whenControllerThrowsGameException_shouldReportErrorToClient() throws Exception {
        VirtualView client = mock(VirtualView.class);
        String token = connectClient(client);
        server.joinGame(token, 4, "Alice", Totem.RED);

        GameException exception = mock(GameException.class);
        doThrow(exception).when(controller).pickCard(4, "Alice", 12);

        server.pickCard(token, 12);

        verify(client).reportError(exception);
    }

    @Test
    void pickCard_whenReportErrorThrowsRemoteException_shouldNotPropagateException() throws Exception {
        VirtualView client = mock(VirtualView.class);
        String token = connectClient(client);
        server.joinGame(token, 4, "Alice", Totem.RED);

        GameException exception = mock(GameException.class);
        doThrow(exception).when(controller).pickCard(anyInt(), anyString(), anyInt());
        doThrow(new RemoteException()).when(client).reportError(exception);

        assertDoesNotThrow(() ->
                server.pickCard(token, 12)
        );
    }

    @Test
    void skipExtraPick_whenControllerThrowsGameException_shouldReportErrorToClient() throws Exception {
        VirtualView client = mock(VirtualView.class);
        String token = connectClient(client);
        server.joinGame(token, 5, "Alice", Totem.RED);

        GameException exception = mock(GameException.class);
        doThrow(exception).when(controller).skipExtraPick(5, "Alice");

        server.skipExtraPick(token);

        verify(client).reportError(exception);
    }

    @Test
    void skipExtraPick_whenReportErrorThrowsRemoteException_shouldNotPropagateException() throws Exception {
        VirtualView client = mock(VirtualView.class);
        String token = connectClient(client);
        server.joinGame(token, 5, "Alice", Totem.RED);

        GameException exception = mock(GameException.class);
        doThrow(exception).when(controller).skipExtraPick(anyInt(), anyString());
        doThrow(new RemoteException()).when(client).reportError(exception);

        assertDoesNotThrow(() ->
                server.skipExtraPick(token)
        );
    }

    @Test
    void getGames_shouldSendGameListEventWithSilentFalseToClient() throws Exception {
        VirtualView client = mock(VirtualView.class);
        String token = connectClient(client);
        ArrayList<GameInfo> games = new ArrayList<>();

        when(controller.getGames()).thenReturn(games);

        server.getGames(token);

        ArgumentCaptor<GameListEvent> captor = ArgumentCaptor.forClass(GameListEvent.class);

        verify(controller).getGames();
        verify(client).showUpdate(captor.capture());

        GameListEvent event = captor.getValue();

        assertSame(games, event.games());
        assertFalse(event.silent());
    }

    @Test
    void refreshGames_shouldSendGameListEventWithSilentTrueToClient() throws Exception {
        VirtualView client = mock(VirtualView.class);
        String token = connectClient(client);
        ArrayList<GameInfo> games = new ArrayList<>();

        when(controller.getGames()).thenReturn(games);

        server.refreshGames(token);

        ArgumentCaptor<GameListEvent> captor = ArgumentCaptor.forClass(GameListEvent.class);

        verify(controller).getGames();
        verify(client).showUpdate(captor.capture());

        GameListEvent event = captor.getValue();

        assertSame(games, event.games());
        assertTrue(event.silent());
    }

    @Test
    void getGames_whenClientThrowsRemoteException_shouldPropagateRemoteException() throws Exception {
        VirtualView client = mock(VirtualView.class);
        String token = connectClient(client);

        doThrow(new RemoteException()).when(client).showUpdate(any(GameListEvent.class));

        assertThrows(RemoteException.class, () ->
                server.getGames(token)
        );
    }

    @Test
    void refreshGames_whenClientThrowsRemoteException_shouldPropagateRemoteException() throws Exception {
        VirtualView client = mock(VirtualView.class);
        String token = connectClient(client);

        doThrow(new RemoteException()).when(client).showUpdate(any(GameListEvent.class));

        assertThrows(RemoteException.class, () ->
                server.refreshGames(token)
        );
    }

    private String connectClient(VirtualView client) throws RemoteException {
        final String[] token = new String[1];

        doAnswer(invocation -> {
            token[0] = invocation.getArgument(0);
            return null;
        }).when(client).setToken(anyString());

        server.connect(client);

        assertNotNull(token[0]);
        assertFalse(token[0].isBlank());

        return token[0];
    }

    private static class DirectExecutorService extends AbstractExecutorService {

        private boolean shutdown = false;

        @Override
        public void shutdown() {
            shutdown = true;
        }

        @Override
        public List<Runnable> shutdownNow() {
            shutdown = true;
            return new ArrayList<>();
        }

        @Override
        public boolean isShutdown() {
            return shutdown;
        }

        @Override
        public boolean isTerminated() {
            return shutdown;
        }

        @Override
        public boolean awaitTermination(long timeout, TimeUnit unit) {
            return shutdown;
        }

        @Override
        public void execute(Runnable command) {
            command.run();
        }
    }
}