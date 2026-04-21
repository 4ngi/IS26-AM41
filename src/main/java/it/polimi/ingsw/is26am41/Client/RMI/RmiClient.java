package it.polimi.ingsw.is26am41.Client.RMI;

import it.polimi.ingsw.is26am41.Client.ClientActionsInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.CreateGameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.JoinGameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PlaceTotemException;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;
import it.polimi.ingsw.is26am41.Server.RMI.RmiVirtualView;
import it.polimi.ingsw.is26am41.Client.ClientModel;
import it.polimi.ingsw.is26am41.VirtualServer;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

public class RmiClient extends UnicastRemoteObject implements RmiVirtualView, ClientActionsInterface {

    private final RmiVirtualServer server;
    private final ClientModel model;
    private String token;

    private RmiClient(RmiVirtualServer server, ClientModel model) throws RemoteException {
        super();
        this.server = server;
        this.model = model;
    }

    public static RmiClient connect(String host, ClientModel model)
            throws RemoteException, NotBoundException {
        final String serverName = "MesosServer";
        Registry registry = LocateRegistry.getRegistry(host, 1234);
        RmiVirtualServer server = (RmiVirtualServer) registry.lookup(serverName);
        RmiClient client = new RmiClient(server, model);
        server.connect(client);
        return client;
    }

    public void setToken(String token) throws RemoteException {
        this.token = token;
    }

//    // ===== show updates for each event =====
     public void showUpdate(GameEventInterface event){
        model.update();
     }
//    public void showUpdate(CardPickedEvent) throws RemoteException {
//        model.visit(CardPickedEvent);
//    }
//    public void showUpdate(FoodBonusPickedEvent) throws RemoteException {
//        model.visit(FoodBonusPickedEvent);
//    }
//    public void showUpdate(GameEndedEvent) throws RemoteException {
//        model.visit(GameEndedEvent);
//    }
//    public void showUpdate(GameStartedEvent) throws RemoteException {
//        model.visit(GameStartedEvent);
//    }
//    public void showUpdate(PlayerJoinedEvent) throws RemoteException {
//        model.visit(PlayerJoinedEvent);
//    }
//    public void showUpdate(ScoreUpdatedEvent) throws RemoteException {
//        model.visit(ScoreUpdatedEvent);
//    }
//    public void showUpdate(TotemPlacedEvent) throws RemoteException {
//        model.visit(TotemPlacedEvent);
//    }
//    public void showUpdate(TurnChangedEvent) throws RemoteException {
//        model.visit(TurnChangedEvent);
//    }

    // ===== client actions sent to server =====

    @Override
    public void createGame(int numPlayers, String nickname, Totem totem) throws CreateGameException, RemoteException {
        server.createGame(token, numPlayers, nickname, totem);
    }

    @Override
    public void joinGame(int gameId, String nickname, Totem totem) throws JoinGameException, RemoteException {
        server.joinGame(token, gameId, nickname, totem);
    }

    @Override
    public void placeTotem(char tileId) throws PlaceTotemException, RemoteException {
        server.placeTotem(token, tileId);
    }

    @Override
    public void pickCard(int cardId, boolean isUpperRow) throws PickCardException {
        server.pickCard(token, cardId, isUpperRow);
    }
}