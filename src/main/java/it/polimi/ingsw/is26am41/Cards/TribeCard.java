package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRow;

public abstract class TribeCard {
    private Era era;
    private int id;
    public abstract void addToRow(CardRow cardRow);

    public Era getEra() {
        return era;
    }
}
