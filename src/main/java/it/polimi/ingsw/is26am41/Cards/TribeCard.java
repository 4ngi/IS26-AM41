package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRow;

public abstract class TribeCard {
    public final int id; // da inizializzare

    public abstract void addToRow(CardRow cardRow);
}
