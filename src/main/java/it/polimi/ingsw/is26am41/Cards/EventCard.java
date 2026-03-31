package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Cards.EventStrategies.EventStrategy;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

import java.util.List;

public class EventCard extends TribeCard implements EventCardInterface {

    private boolean isFinal;
    private EventStrategy eventStrategy;
    private int PPWinner;
    private int PPLoser;
    private int minArtistsToWin;

    public EventCard(boolean isFinal,
                     EventStrategy eventStrategy,
                     int PPWinner,
                     int PPLoser,
                     int minArtistsToWin){
        this.isFinal = isFinal;
        this.eventStrategy = eventStrategy;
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


    @Override
    public void resolveEvent(EventCardInterface eventCardInterface, List<PlayerInterface> playerInterfaces){
        eventStrategy.resolve(eventCardInterface, playerInterfaces );
    }

    @Override
    public void addToRow(CardRowInterface cardRowInterface) {
        cardRowInterface.addEventCard(this);
    }

    public boolean isArtistEvent() {
        return eventStrategy.isArtistEvent(); // Delega alla strategia
    }
    public boolean isHunterEvent() {
        return eventStrategy.isHunterEvent(); // Delega alla strategia
    }
    public boolean isShamanEvent() {
        return eventStrategy.isShamanEvent(); // Delega alla strategia
    }
    public boolean isSusEvent() {
        return eventStrategy.isSusEvent(); // Delega alla strategia
    }

}