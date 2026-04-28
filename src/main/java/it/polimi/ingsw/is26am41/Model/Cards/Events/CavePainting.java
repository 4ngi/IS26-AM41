package it.polimi.ingsw.is26am41.Model.Cards.Events;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.CavePaintingResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CavePainting extends Event {
    public CavePainting(boolean isFinal, int PPWinner, int PPLoser, int minArtistsToWin, int id, Era era) {
        super(isFinal, PPWinner, PPLoser, minArtistsToWin, id, era);
    }

    @Override
    public GameEventInterface resolveEvent(List<PlayerInterface> players) {

        // for deltas
        Map<String, Integer> ppChanges = new LinkedHashMap<>();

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
            ppChanges.put(p.getNickname(), pp);
        }
        return new CavePaintingResolvedEvent( ppChanges);
    }
}
