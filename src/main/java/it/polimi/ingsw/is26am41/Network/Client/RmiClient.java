package it.polimi.ingsw.is26am41.Network.Client;

import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientModelInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.CavePaintingResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.HuntResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.ShamanicRitualResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.SustenanceResolvedEvent;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.net.SocketException;
import java.net.UnknownHostException;
import java.rmi.NotBoundException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

public class RmiClient extends UnicastRemoteObject implements ClientActionsInterface, Remote, VirtualView {

    private final VirtualServer server;
    private final ClientModelInterface model;
    private String token;

    private RmiClient(VirtualServer server, ClientModelInterface model) throws RemoteException {
        super(6000);
        this.server = server;
        this.model = model;
    }

    public static RmiClient connect(String host, ClientModelInterface model)
            throws RemoteException, NotBoundException {
        /*
        String myIp;
        try (java.net.DatagramSocket socket = new java.net.DatagramSocket()) {
            socket.connect(java.net.InetAddress.getByName("8.8.8.8"), 80);
            myIp = socket.getLocalAddress().getHostAddress();
        } catch (UnknownHostException | SocketException e ) {
            myIp = "localhost";
            System.out.println("Could not determine local ip, using localhost");
        }
        System.setProperty("java.rmi.server.hostname", myIp);
        */
        final String serverName = "MesosServer";
        System.setProperty("java.rmi.server.hostname", "172.20.10.5");
        Registry registry = LocateRegistry.getRegistry(host, 1234);
        VirtualServer server = (VirtualServer) registry.lookup(serverName);
        System.out.println("AAA");
        System.out.flush();
        RmiClient client = new RmiClient(server, model);
        System.out.println("BBB");
        System.out.flush();
        server.connect(client);
        System.out.println("CCC");
        System.out.flush();
        return client;
    }

    public void setToken(String token) throws RemoteException {
        this.token = token;
        System.out.println("Successfully connected to online server");
    }

    /* da aggiungere */
    @Override
    public void reportError(GameException e) throws RemoteException {
        model.notifyError(e);
    }

    @Override
    public void showUpdate(GameCreatedEvent e) throws RemoteException {
        model.visit(e);
    }

    public void showUpdate(CardPickedEvent e) throws RemoteException {
        model.visit(e);
    }
    public void showUpdate(FoodBonusPickedEvent e) throws RemoteException {
        model.visit(e);
    }

    public void showUpdate(GameStartedEvent e) throws RemoteException {
        model.visit(e);
    }
    public void showUpdate(PlayerJoinedEvent e) throws RemoteException {
        model.visit(e);
    }
    public void showUpdate(GameEndedEvent e) throws RemoteException {
        model.visit(e);
    }
    public void showUpdate(TotemPlacedEvent e) throws RemoteException {
        model.visit(e);
    }
    public void showUpdate(TurnChangedEvent e) throws RemoteException {
        model.visit(e);
    }

    @Override
    public void showUpdate(EndOfTurnEvent e) throws RemoteException {
        model.visit(e);
    }

    @Override
    public void showUpdate(RowsUpdatedEvent e) throws RemoteException {
        model.visit(e);
    }

    //events

    @Override
    public void showUpdate(HuntResolvedEvent e) throws RemoteException {
        model.visit(e);
    }

    @Override
    public void showUpdate(SustenanceResolvedEvent e) throws RemoteException {
        model.visit(e);
    }

    @Override
    public void showUpdate(CavePaintingResolvedEvent e) throws RemoteException {
        model.visit(e);
    }

    @Override
    public void showUpdate(ShamanicRitualResolvedEvent e) throws RemoteException {
        model.visit(e);
    }

    @Override
    public void showUpdate(SkippedExtraPickEvent e) throws RemoteException {
        model.visit(e);
    }

    @Override
    public void showUpdate(GameListEvent e) throws RemoteException {
        model.visit(e);
    }

    // ===== client actions sent to server =====

    @Override
    public void createGame(int numPlayers, String nickname, Totem totem) throws RemoteException {
        server.createGame(token, numPlayers, nickname, totem);
    }

    @Override
    public void joinGame(int gameId, String nickname, Totem totem) throws RemoteException {
        server.joinGame(token, gameId, nickname, totem);
    }

    @Override
    public void placeTotem(char tileId) throws RemoteException {
        server.placeTotem(token, tileId);
    }

    @Override
    public void pickCard(int cardId) throws RemoteException {
        server.pickCard(token, cardId);
    }

    @Override
    public void skipExtraPick() throws RemoteException {
        server.skipExtraPick(token);
    }

    @Override
    public void showGames() throws RemoteException{
        server.getGames(token);
    }

    @Override
    public void refreshGames() throws RemoteException {
        server.refreshGames(token);
    }
}