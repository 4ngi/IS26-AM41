package it.polimi.ingsw.is26am41.Model.Cards.Events;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.HuntResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


/**
 * Represents a hunt event card.
 */
public class Hunt extends Event {
    /**
     * Creates a hunt event card.
     *
     * @param isFinal whether this is a final event
     * @param PPWinner the prestige points awarded per hunter
     * @param PPLoser the prestige points awarded to unsuccessful players
     * @param minArtistsToWin the minimum number of artists required to succeed
     * @param id the identifier of the event card
     * @param era the era of the event card
     */
    public Hunt(boolean isFinal, int PPWinner, int PPLoser, int minArtistsToWin, int id, Era era) {
        super(isFinal, PPWinner, PPLoser, minArtistsToWin, id, era);
    }

    /**
     * Resolves the hunt by awarding food and prestige points according to each player's hunters.
     *
     * @param players the players affected by the event
     * @return the event containing the food and prestige point changes
     */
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
