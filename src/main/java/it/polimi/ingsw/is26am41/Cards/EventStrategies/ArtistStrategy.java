package it.polimi.ingsw.is26am41.Cards.EventStrategies;

import it.polimi.ingsw.is26am41.Cards.EventCardInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

import java.util.List;

public class ArtistStrategy implements EventStrategy {
    @Override
    public void resolve(EventCardInterface eventCardInterface, List<PlayerInterface> playerInterfaces) {
        for (PlayerInterface p : playerInterfaces) {
            p.getTribe().getBuildings().forEach(building -> building.onArtistEvent(p));

            int count = p.getTribe().getArtistCount();
            int pp;
            if (count >= eventCardInterface.getMinArtistsToWin()) {
                pp = count * eventCardInterface.getPPWinner();
            } else {
                pp = -eventCardInterface.getPPLoser();
            }
            p.addPP(pp);
        }
    }
}