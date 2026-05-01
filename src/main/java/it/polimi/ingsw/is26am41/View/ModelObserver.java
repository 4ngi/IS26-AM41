package it.polimi.ingsw.is26am41.View;

import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientCardRow;
import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientOfferTile;
import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientPlayer;
import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientTurnOrderSlot;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.CavePaintingResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.HuntResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.ShamanicRitualResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.SustenanceResolvedEvent;

import java.util.List;

public interface ModelObserver {
    void onError(GameException e);

    void showDelta(GameCreatedEvent e);
    void showDelta(PlayerJoinedEvent e);
    void showDelta(GameStartedEvent e);
    void showDelta(TotemPlacedEvent e);
    void showDelta(CardPickedEvent e);
    void showDelta(FoodBonusPickedEvent e);
    void showDelta(TurnChangedEvent e);
    void showDelta(GameEndedEvent e);
    void showDelta(EndOfTurnEvent e);
    void showDelta(RowsUpdatedEvent e);

    // events
    void showDelta(HuntResolvedEvent e);
    void showDelta(SustenanceResolvedEvent e);
    void showDelta(CavePaintingResolvedEvent e);
    void showDelta(ShamanicRitualResolvedEvent e);

    void showBoard (ClientCardRow upperRow, ClientCardRow lowerRow,
                    List<ClientTurnOrderSlot> turnOrderTile, List<ClientOfferTile> offerTrack,
                    Era currentEra, int currentRound, String currentPlayer,
                    List<ClientPlayer> players);

    void showDelta(SkippedExtraPickEvent e);
}
