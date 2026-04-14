package it.polimi.ingsw.is26am41.Model.Cards.Events;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.List;

public class CavePainting extends Event {
    public CavePainting(boolean isFinal, int PPWinner, int PPLoser, int minArtistsToWin, int id, Era era) {
        super(isFinal, PPWinner, PPLoser, minArtistsToWin, id, era);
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
