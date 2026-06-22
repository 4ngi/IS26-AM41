package it.polimi.ingsw.is26am41.Model.Cards.Events;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCard;
import it.polimi.ingsw.is26am41.Model.Enums.Era;

public abstract class Event extends TribeCard implements EventInterface {

    private boolean isFinal;
    protected int PPWinner;
    protected int PPLoser;
    protected int minArtistsToWin;

    public Event(boolean isFinal,
                 int PPWinner,
                 int PPLoser,
                 int minArtistsToWin,
                 int id,
                 Era era){
        super(id, era);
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