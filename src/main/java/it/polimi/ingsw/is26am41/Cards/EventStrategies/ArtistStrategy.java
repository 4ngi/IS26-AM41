package it.polimi.ingsw.is26am41.Cards.EventStrategies;

import it.polimi.ingsw.is26am41.Cards.EventCard;
import it.polimi.ingsw.is26am41.Player.Player;

import java.util.List;

public class ArtistStrategy implements EventStrategy {
    @Override
    public void resolve(EventCard eventCard,  List<Player> players) {
        players.forEach(p -> p.addPP(
                p.getTribe().getArtistCount() >= eventCard.getMinArtistsToWin()
                        ? p.getTribe().getArtistCount() * eventCard.getPPWinner()
                        : -eventCard.getPPLoser()
        ));
    }

    @Override
    public boolean isLast() {
        return false;
    }
}
