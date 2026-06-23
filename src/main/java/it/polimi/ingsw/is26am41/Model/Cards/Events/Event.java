package it.polimi.ingsw.is26am41.Model.Cards.Events;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCard;
import it.polimi.ingsw.is26am41.Model.Enums.Era;

/**
 * Base implementation for event cards.
 */
public abstract class Event extends TribeCard implements EventInterface {

    private boolean isFinal;
    protected int PPWinner;
    protected int PPLoser;
    protected int minArtistsToWin;

    /**
     * Creates an event card with its resolution parameters.
     *
     * @param isFinal whether this is a final event
     * @param PPWinner the prestige points awarded to successful players
     * @param PPLoser the prestige points awarded to unsuccessful players
     * @param minArtistsToWin the minimum number of artists required to succeed
     * @param id the identifier of the event card
     * @param era the era of the event card
     */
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

    /**
     * Indicates whether this is a final event.
     *
     * @return {@code true} if this event is final
     */
    @Override
    public boolean isFinal(){
        return isFinal;
    }
    /**
     * Returns the prestige points awarded to successful players.
     *
     * @return the winner prestige points
     */
    @Override
    public int getPPWinner() {
        return PPWinner;
    }
    /**
     * Returns the prestige points awarded to unsuccessful players.
     *
     * @return the loser prestige points
     */
    @Override
    public int getPPLoser() {
        return PPLoser;
    }
    /**
     * Returns the minimum number of artists required to succeed.
     *
     * @return the required artist count
     */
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
    /**
     * Adds this event to the specified card row.
     *
     * @param cardRow the row receiving this event
     */
    @Override
    public void addToRow(CardRowInterface cardRow) {
        cardRow.addEventCard(this);
    }

}