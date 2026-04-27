package it.polimi.ingsw.is26am41.Client.CModel;


import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;

import java.util.ArrayList;

public interface ClientModelInterface {
     int getNumPlayers();
     ClientCardRow getCardRow(boolean upper);
     ArrayList<ClientTurnOrderSlot> getTurnOrderTile();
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
    void visit(ScoreUpdatedEvent e);
    void visit(EndOfTurnEvent e);
    void visit(RowsUpdatedEvent e);

    void notifyError(GameException e);
}