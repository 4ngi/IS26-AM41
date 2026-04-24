package it.polimi.ingsw.is26am41.Client.CModel;


import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;

import java.util.ArrayList;

public interface ClientModelInterface {
    String getCurrentPlayerByNickname();
     int getNumPlayers();
     ClientCardRow getCardRow(boolean upper);
     ArrayList<ClientBoard.ClientTurnOrderSlot> getTurnOrderTile();
     ArrayList<ClientBoard.ClientOfferTile> getOfferTrack();
     Era getCurrentEra();
     int getCurrentRound();
     ArrayList<ClientPlayer> getPlayers();
     ClientPlayer getCurrentPlayer();

    void visit(GameStartedEvent e);
    void visit(PlayerJoinedEvent e);
    void visit(TotemPlacedEvent e);
    void visit(CardPickedEvent e);
    void visit(FoodBonusPickedEvent e);
    void visit(TurnChangedEvent e);
    void visit(ScoreUpdatedEvent e);
    //void visit(GameEndedEvent e);
    void visit(EndOfTurnEvent e);
    void visit(RowsUpdatedEvent e);

    void notifyError(GameException e);
}