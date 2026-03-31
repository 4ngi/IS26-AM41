package it.polimi.ingsw.is26am41.Cards.EventStrategies;

import it.polimi.ingsw.is26am41.Cards.EventCardInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

import java.util.List;

public class ArtistStrategy implements EventStrategy {
    @Override
    public void resolve(EventCardInterface eventCardInterface, List<PlayerInterface> playerInterfaces) {
        playerInterfaces.forEach(p -> p.addPP(
                p.getTribe().getArtistCount() >= eventCardInterface.getMinArtistsToWin()
                        ? p.getTribe().getArtistCount() * eventCardInterface.getPPWinner()
                        : -eventCardInterface.getPPLoser()
        ));
    }

/*    @Override
    public boolean isLast() {
        return false;
    }*/
    @Override
    public boolean isArtistEvent() {
        return true;
    }
}
