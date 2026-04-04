package it.polimi.ingsw.is26am41.Cards.BuildingStrategies.FakeStuff;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Cards.Era;
import it.polimi.ingsw.is26am41.Cards.EventCardInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

import java.util.List;

/**
 * fake di EventCardInterface con parametri configurabili.
 */
public class FakeEventCard implements EventCardInterface {

    private final int ppWinner;
    private final int ppLoser;
    private final int minArtistsToWin;
    private final boolean isFinal;

    public FakeEventCard(int ppWinner, int ppLoser, int minArtistsToWin, boolean isFinal) {
        this.ppWinner        = ppWinner;
        this.ppLoser         = ppLoser;
        this.minArtistsToWin = minArtistsToWin;
        this.isFinal         = isFinal;
    }

    @Override public int     getPPWinner()        { return ppWinner; }
    @Override public int     getPPLoser()         { return ppLoser; }
    @Override public int     getMinArtistsToWin() { return minArtistsToWin; }
    @Override public boolean isFinal()            { return isFinal; }

    @Override public void resolveEvent(EventCardInterface e, List<PlayerInterface> p) {}
    @Override public void addToRow(CardRowInterface r)    {}

    // sotto dono impostati a caso, non mi interessa testarli ???
    @Override
    public Era getEra() {
        return null;
    }

    @Override
    public int getMinPlayers() {
        return 0;
    }

    @Override
    public int getId() {
        return 0;
    }
}
