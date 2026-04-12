package it.polimi.ingsw.is26am41.Cards.Events;

import it.polimi.ingsw.is26am41.Enums.Era;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

import java.util.List;

public class CavePainting extends EventCard {
    public CavePainting(boolean isFinal, int PPWinner, int PPLoser, int minArtistsToWin, int id, Era era, int minPlayers) {
        super(isFinal, PPWinner, PPLoser, minArtistsToWin, id, era, minPlayers);
    }

    @Override
    public void resolveEvent(List<PlayerInterface> players) {

        for (PlayerInterface p : players) {
            p.getTribe().getBuildings().forEach(building -> building.onCavePainting(p));

            int count = p.getTribe().getArtistCount();
            int pp;

            if (count >= minArtistsToWin) {
                pp = count * PPWinner;
            } else {
                pp = PPLoser;
            }
            p.addPP(pp);
        }
    }
}
