package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRow;
import it.polimi.ingsw.is26am41.Cards.EventStrategies.EventStrategy;
import it.polimi.ingsw.is26am41.Player.Player;

import java.util.List;

public class EventCard extends TribeCard{

    private boolean isFinal;
    private EventStrategy eventStrategy;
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


    public void resolveEvent(EventCard eventCard, List<Player> players){
        eventStrategy.resolve(eventCard,players);
    }

    @Override
    public void addToRow(CardRow cardRow) {
        cardRow.addEventCard(this);
    }
}
