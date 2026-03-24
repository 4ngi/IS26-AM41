package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRow;

public class EventCard extends TribeCard{

    private boolean isFinal;
   // private EventStrategy eventStrategy;
    private int PPWinner;
    private int PPLoser;
    private int minArtistsToWin;

    public EventCard(boolean isFinal,
                     int PPWinner,
                     int PPLoser,
                     int minArtistsToWin){
        this.isFinal = isFinal;
        this.PPWinner = PPWinner;
        this.PPLoser = PPLoser;
        this.minArtistsToWin = minArtistsToWin;
    }

    public boolean isFinal(){
        return isFinal;
    }
    public int getPPWinner() {
        return PPWinner;
    }
    public int getPPLoser() {
        return PPLoser;
    }
    public int getMinArtistsToWin() {
        return minArtistsToWin;
    }

    /*
    public void resolveEvent(){
        eventStrategy.resolve();
    }*/

    @Override
    public void addToRow(CardRow cardRow) {
        cardRow.addEventCard(this);
    }
}
