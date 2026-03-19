package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRow;

public class EventCard extends TribeCard{
    @Override
    public void addToRow(CardRow cardRow) {

    }
    public boolean isFinal() {
        return false;
    }
    public void resolveEvent(){};
}
