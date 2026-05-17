package it.polimi.ingsw.is26am41.View.GUI;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Network.Client.CModel.*;
import it.polimi.ingsw.is26am41.Network.Client.ClientActionsInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.CavePaintingResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.HuntResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.ShamanicRitualResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.SustenanceResolvedEvent;
import it.polimi.ingsw.is26am41.Network.Client.VirtualServer;
import it.polimi.ingsw.is26am41.View.GUI.controllers.BoardController;
import it.polimi.ingsw.is26am41.View.ViewInterface;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

public class GUIView extends ViewInterface implements GUIActionsHandler {

    private static VirtualServer server;
    private static ClientModel model;
    private BoardController boardController;

    public static void setServer(VirtualServer s) {
        server = s;
    }
    public static void setModel(ClientModel m) {
        model = m;
    }

    public GUIView(ClientActionsInterface client) {
        super(client);
    }

    @Override
    public void run() {
        GUIView.setServer(server);
        GUIView.setModel(model);
        JavaFXApp.setView(this);
        Application.launch(JavaFXApp.class);
    }

    @Override
    public void handleCreateGame(String nickname, int numPlayers, Totem totem) {
        try {
            client.createGame(numPlayers, nickname, totem);
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void handleJoinGame(String nickname, int gameId, Totem totem) {

    }

    @Override
    public void onError(GameException e) {
        System.out.println(e.getMessage());
    }

    @Override
    public void showDelta(GameCreatedEvent e) {

    }

    @Override
    public void showDelta(PlayerJoinedEvent e) {

    }

    @Override
    public void showDelta(GameStartedEvent e) {
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(
                        "/it/polimi/ingsw/is26am41/fxml/board.fxml"));
                Parent root = loader.load();

                boardController = loader.getController();
                boardController.setupOfferTrack(e.nicknames().size());

                JavaFXApp.getStage().setScene(new Scene(root));
                JavaFXApp.getStage().setMaximized(true);
            } catch (Exception ex) { ex.printStackTrace(); }
        });

    }

    @Override
    public void showDelta(TotemPlacedEvent e) {

    }

    @Override
    public void showDelta(CardPickedEvent e) {

    }

    @Override
    public void showDelta(FoodBonusPickedEvent e) {

    }

    @Override
    public void showDelta(TurnChangedEvent e) {

    }

    @Override
    public void showDelta(GameEndedEvent e) {

    }

    @Override
    public void showDelta(EndOfTurnEvent e) {

    }

    @Override
    public void showDelta(RowsUpdatedEvent e) {
    }

    //events
    @Override
    public void showDelta(HuntResolvedEvent e) {

    }

    @Override
    public void showDelta(SustenanceResolvedEvent e) {

    }

    @Override
    public void showDelta(CavePaintingResolvedEvent e) {

    }

    @Override
    public void showDelta(ShamanicRitualResolvedEvent e) {

    }

    @Override
    public void showBoard( ClientCardRow upperRow, ClientCardRow lowerRow,
                           List<ClientTurnOrderSlot> turnOrderTile, List<ClientOfferTile> offerTrack,
                           Era currentEra, int currentRound, String currentPlayer,
                           List<ClientPlayer> players) {
        Platform.runLater(() -> {
            if (boardController == null) {
                System.out.println("boardController is null!");
                return;
            }
            System.out.println("showBoard called, updating board...");
            boardController.updateBoard(upperRow, lowerRow, turnOrderTile, offerTrack,
                    currentEra, currentRound, currentPlayer, players);
        });
    }

    @Override
    public void showDelta(SkippedExtraPickEvent e) {

    }

    @Override
    public void showEntry(ArrayList<GameInfo> games, boolean silent) {

    }

    @Override
    public void showDelta(PlayerQuitEvent e) {

    }
}
