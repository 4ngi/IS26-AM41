package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRow;
import it.polimi.ingsw.is26am41.Cards.Strategies.EventStrategy;

public class EventCard extends TribeCard{

    private Era era; // devo mettere final????
    private boolean isFinal;
    private final EventStrategy strategy;
    private final int ppLoser;
    private final int ppWinner;
    private final int minArtistsToWin;


    public EventCard(int id, boolean isFinal, EventStrategy strategy, int ppLoser, int ppWinner, int minArtistsToWin) {
        super(id); // sistema id in tribe card
        this.era = era;
        this.strategy = strategy;
        this.isFinal = isFinal;
        this.ppLoser = ppLoser;
        this.ppWinner = ppWinner;
        this.minArtistsToWin = minArtistsToWin;
    }

    @Override
    public void addToRow(CardRow cardRow) {

    }

    public void resolveEvent(){};
}
