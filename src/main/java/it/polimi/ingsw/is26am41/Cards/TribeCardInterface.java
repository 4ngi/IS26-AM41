package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Enums.Era;

public interface TribeCardInterface {
    void addToRow(CardRowInterface cardRow);
    Era getEra();
    int getMinPlayers();
    int getId();
}
