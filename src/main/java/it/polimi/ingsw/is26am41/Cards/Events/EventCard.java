package it.polimi.ingsw.is26am41.Cards.Events;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Cards.TribeCard;
import it.polimi.ingsw.is26am41.Enums.Era;

public abstract class EventCard extends TribeCard implements EventCardInterface {

    private boolean isFinal;
    protected int PPWinner;
    protected int PPLoser;
    protected int minArtistsToWin;

    public EventCard(boolean isFinal,
                     int PPWinner,
                     int PPLoser,
                     int minArtistsToWin,
                     int id,
                     Era era,
                     int minPlayers){
        super(id, era, minPlayers);
        this.isFinal = isFinal;
        this.PPWinner = PPWinner;
        this.PPLoser = PPLoser;
        this.minArtistsToWin = minArtistsToWin;
    }

    @Override
    public boolean isFinal(){
        return isFinal;
    }
    @Override
    public int getPPWinner() {
        return PPWinner;
    }
    @Override
    public int getPPLoser() {
        return PPLoser;
    }
    @Override
    public int getMinArtistsToWin() {
        return minArtistsToWin;
    }
    /*
    @Override
    public void resolveEvent(List<PlayerInterface> players){
        eventStrategy.resolve(this, players);
    }
*/
    @Override
    public void addToRow(CardRowInterface cardRow) {
        cardRow.addEventCard(this);
    }

}