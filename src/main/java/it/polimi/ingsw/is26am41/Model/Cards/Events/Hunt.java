package it.polimi.ingsw.is26am41.Model.Cards.Events;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.List;

public class Hunt extends Event {
    public Hunt(boolean isFinal, int PPWinner, int PPLoser, int minArtistsToWin, int id, Era era) {
        super(isFinal, PPWinner, PPLoser, minArtistsToWin, id, era);
    }

    @Override
    public void resolveEvent(List<PlayerInterface> players) {
        for (PlayerInterface p : players) {
            p.getTribe().getBuildings().forEach(b -> b.onHunt(p));
            int hunters = p.getTribe().getHunterCount();
            p.addFood(hunters);
            p.addPP(hunters * PPWinner);
        }
    }

}
