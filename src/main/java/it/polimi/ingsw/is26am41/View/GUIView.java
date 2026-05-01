package it.polimi.ingsw.is26am41.View;

import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientCardRow;
import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientOfferTile;
import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientPlayer;
import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientTurnOrderSlot;
import it.polimi.ingsw.is26am41.Network.Client.ClientActionsInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.CavePaintingResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.HuntResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.ShamanicRitualResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.SustenanceResolvedEvent;

import java.util.List;

public class GUIView extends ViewInterface{

    public GUIView(ClientActionsInterface client) {
        super(client);
    }

    @Override
    public void run() {}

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

    }

    @Override
    public void showDelta(SkippedExtraPickEvent e) {

    }
}
