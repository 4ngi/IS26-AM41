package it.polimi.ingsw.is26am41.Network.Client;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.CavePaintingResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.HuntResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.ShamanicRitualResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.SustenanceResolvedEvent;
import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientModelInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.rmi.RemoteException;
import java.util.ArrayList;

import static org.mockito.Mockito.*;

class RmiClientTest {

    private VirtualServer server;
    private ClientModelInterface model;
    private RmiClient client;

    @BeforeEach
    void setUp() throws Exception {
        server = mock(VirtualServer.class);
        model = mock(ClientModelInterface.class);
        client = newRmiClient(server, model);
        client.setToken("token123");
    }

    @Test
    void createGame_shouldForwardRequestToServerWithToken() throws Exception {
        client.createGame(2, "Alice", Totem.RED);

        verify(server).createGame("token123", 2, "Alice", Totem.RED);
    }

    @Test
    void joinGame_shouldForwardRequestToServerWithToken() throws Exception {
        client.joinGame(7, "Bob", Totem.BLUE);

        verify(server).joinGame("token123", 7, "Bob", Totem.BLUE);
    }

    @Test
    void placeTotem_shouldForwardRequestToServerWithToken() throws Exception {
        client.placeTotem('B');

        verify(server).placeTotem("token123", 'B');
    }

    @Test
    void pickCard_shouldForwardRequestToServerWithToken() throws Exception {
        client.pickCard(42);

        verify(server).pickCard("token123", 42);
    }

    @Test
    void skipExtraPick_shouldForwardRequestToServerWithToken() throws Exception {
        client.skipExtraPick();

        verify(server).skipExtraPick("token123");
    }

    @Test
    void showGames_shouldForwardRequestToServerWithToken() throws Exception {
        client.showGames();

        verify(server).getGames("token123");
    }

    @Test
    void refreshGames_shouldForwardRequestToServerWithToken() throws Exception {
        client.refreshGames();

        verify(server).refreshGames("token123");
    }

    @Test
    void reportError_shouldNotifyModel() throws Exception {
        GameException exception = mock(GameException.class);

        client.reportError(exception);

        verify(model).notifyError(exception);
    }

    @Test
    void showUpdate_gameCreatedEvent_shouldVisitModel() throws Exception {
        GameCreatedEvent event = mock(GameCreatedEvent.class);

        client.showUpdate(event);

        verify(model).visit(event);
    }

    @Test
    void showUpdate_cardPickedEvent_shouldVisitModel() throws Exception {
        CardPickedEvent event = mock(CardPickedEvent.class);

        client.showUpdate(event);

        verify(model).visit(event);
    }

    @Test
    void showUpdate_foodBonusPickedEvent_shouldVisitModel() throws Exception {
        FoodBonusPickedEvent event = mock(FoodBonusPickedEvent.class);

        client.showUpdate(event);

        verify(model).visit(event);
    }

    @Test
    void showUpdate_gameStartedEvent_shouldVisitModel() throws Exception {
        GameStartedEvent event = mock(GameStartedEvent.class);

        client.showUpdate(event);

        verify(model).visit(event);
    }

    @Test
    void showUpdate_playerJoinedEvent_shouldVisitModel() throws Exception {
        PlayerJoinedEvent event = mock(PlayerJoinedEvent.class);

        client.showUpdate(event);

        verify(model).visit(event);
    }

    @Test
    void showUpdate_gameEndedEvent_shouldVisitModel() throws Exception {
        GameEndedEvent event = mock(GameEndedEvent.class);

        client.showUpdate(event);

        verify(model).visit(event);
    }

    @Test
    void showUpdate_totemPlacedEvent_shouldVisitModel() throws Exception {
        TotemPlacedEvent event = mock(TotemPlacedEvent.class);

        client.showUpdate(event);

        verify(model).visit(event);
    }

    @Test
    void showUpdate_turnChangedEvent_shouldVisitModel() throws Exception {
        TurnChangedEvent event = mock(TurnChangedEvent.class);

        client.showUpdate(event);

        verify(model).visit(event);
    }

    @Test
    void showUpdate_endOfTurnEvent_shouldVisitModel() throws Exception {
        EndOfTurnEvent event = mock(EndOfTurnEvent.class);

        client.showUpdate(event);

        verify(model).visit(event);
    }

    @Test
    void showUpdate_rowsUpdatedEvent_shouldVisitModel() throws Exception {
        RowsUpdatedEvent event = mock(RowsUpdatedEvent.class);

        client.showUpdate(event);

        verify(model).visit(event);
    }

    @Test
    void showUpdate_huntResolvedEvent_shouldVisitModel() throws Exception {
        HuntResolvedEvent event = mock(HuntResolvedEvent.class);

        client.showUpdate(event);

        verify(model).visit(event);
    }

    @Test
    void showUpdate_sustenanceResolvedEvent_shouldVisitModel() throws Exception {
        SustenanceResolvedEvent event = mock(SustenanceResolvedEvent.class);

        client.showUpdate(event);

        verify(model).visit(event);
    }

    @Test
    void showUpdate_cavePaintingResolvedEvent_shouldVisitModel() throws Exception {
        CavePaintingResolvedEvent event = mock(CavePaintingResolvedEvent.class);

        client.showUpdate(event);

        verify(model).visit(event);
    }

    @Test
    void showUpdate_shamanicRitualResolvedEvent_shouldVisitModel() throws Exception {
        ShamanicRitualResolvedEvent event = mock(ShamanicRitualResolvedEvent.class);

        client.showUpdate(event);

        verify(model).visit(event);
    }

    @Test
    void showUpdate_skippedExtraPickEvent_shouldVisitModel() throws Exception {
        SkippedExtraPickEvent event = mock(SkippedExtraPickEvent.class);

        client.showUpdate(event);

        verify(model).visit(event);
    }

    @Test
    void showUpdate_gameListEvent_shouldVisitModel() throws Exception {
        GameListEvent event = new GameListEvent(new ArrayList<>(), false);

        client.showUpdate(event);

        verify(model).visit(event);
    }

    @Test
    void createGame_whenServerThrowsRemoteException_shouldPropagateException() throws Exception {
        doThrow(new RemoteException()).when(server)
                .createGame("token123", 2, "Alice", Totem.RED);

        org.junit.jupiter.api.Assertions.assertThrows(RemoteException.class, () ->
                client.createGame(2, "Alice", Totem.RED)
        );
    }

    private RmiClient newRmiClient(
            VirtualServer server,
            ClientModelInterface model
    ) throws Exception {
        Constructor<RmiClient> constructor =
                RmiClient.class.getDeclaredConstructor(VirtualServer.class, ClientModelInterface.class);

        constructor.setAccessible(true);

        return constructor.newInstance(server, model);
    }
}