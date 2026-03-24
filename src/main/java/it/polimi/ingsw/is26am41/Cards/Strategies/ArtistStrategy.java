package it.polimi.ingsw.is26am41.Cards.Strategies;

import it.polimi.ingsw.is26am41.Cards.EventCard;
import it.polimi.ingsw.is26am41.Player.Player;

import java.util.List;

public class ArtistStrategy implements EventStrategy {
    @Override
    public void resolve(EventCard eventCard,  List<Player> players) {
        int artists = p.getTribe().getArtistCount()
        players.forEach(p -> p.addPP(
                artists >= eventCard.getMinArtistsToWin()
                        ? artists * eventCard.getPPWinner()
                        : -eventCard.getPPLoser()
        ));
    }

    @Override
    public boolean isLast() {
        return false;
    }
}
