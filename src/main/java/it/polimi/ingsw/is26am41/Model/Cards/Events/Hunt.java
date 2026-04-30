package it.polimi.ingsw.is26am41.Model.Cards.Events;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.CavePaintingResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.HuntResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Hunt extends Event {
    public Hunt(boolean isFinal, int PPWinner, int PPLoser, int minArtistsToWin, int id, Era era) {
        super(isFinal, PPWinner, PPLoser, minArtistsToWin, id, era);
    }

    @Override
    public GameEventInterface resolveEvent(List<PlayerInterface> players) {
        // for deltas
        Map<String, Integer> ppChanges = new LinkedHashMap<>();
        Map<String, Integer> foodChanges = new LinkedHashMap<>();
        for (PlayerInterface p : players) {
            p.getTribe().getBuildings().forEach(b -> b.onHunt(p));
            int hunters = p.getTribe().getHunterCount();
            p.addFood(hunters);
            p.addPP(hunters * PPWinner);
            ppChanges.put(p.getNickname(), hunters * PPWinner);
            foodChanges.put(p.getNickname(), hunters);
        }
        return new HuntResolvedEvent( ppChanges, foodChanges);
    }

}
