package it.polimi.ingsw.is26am41.Model.Cards;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;

public interface TribeCardInterface {
    void addToRow(CardRowInterface cardRow);
    Era getEra();
    int getId();
}
