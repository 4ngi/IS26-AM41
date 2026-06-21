package it.polimi.ingsw.is26am41.Network.Client.CModel;


import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.CavePaintingResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.HuntResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.ShamanicRitualResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.SustenanceResolvedEvent;

import java.util.ArrayList;

public interface ClientModelInterface {
     int getNumPlayers();
     ClientCardRow getCardRow(boolean upper);
     ClientTurnOrderTile getTurnOrderTile();
     ArrayList<ClientOfferTile> getOfferTrack();
     Era getCurrentEra();
     int getCurrentRound();
     ArrayList<ClientPlayer> getPlayers();
     ClientPlayer getCurrentPlayer();

    void visit(GameCreatedEvent e);
    void visit(GameStartedEvent e);
    void visit(PlayerJoinedEvent e);
    void visit(TotemPlacedEvent e);
    void visit(CardPickedEvent e);
    void visit(FoodBonusPickedEvent e);
    void visit(TurnChangedEvent e);
    void visit(GameEndedEvent e);
    void visit(EndOfTurnEvent e);
    void visit(RowsUpdatedEvent e);
    void visit(SkippedExtraPickEvent e);
    void visit (GameListEvent e);

    // events
    void visit(HuntResolvedEvent e);
    void visit(SustenanceResolvedEvent e);
    void visit(CavePaintingResolvedEvent e);
    void visit(ShamanicRitualResolvedEvent e);

    void notifyError(GameException e);

    void visit(PlayerQuitEvent e);

    void visit(LeaderboardEvent e);

    void notifyConnectionLost();
}