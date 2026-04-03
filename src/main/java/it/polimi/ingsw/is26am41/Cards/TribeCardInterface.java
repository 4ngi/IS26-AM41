package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;

public interface TribeCardInterface {
    void addToRow(CardRowInterface cardRowInterface);
    Era getEra();
    int getMinPlayers();
    int getId();
}
