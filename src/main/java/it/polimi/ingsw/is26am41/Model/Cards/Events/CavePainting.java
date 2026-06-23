package it.polimi.ingsw.is26am41.Model.Cards.Events;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.CavePaintingResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


/**
 * Represents a cave painting event card.
 */
public class CavePainting extends Event {
    /**
     * Creates a cave painting event card.
     *
     * @param isFinal whether this is a final event
     * @param PPWinner the prestige points awarded per artist to successful players
     * @param PPLoser the prestige points awarded to unsuccessful players
     * @param minArtistsToWin the minimum number of artists required to succeed
     * @param id the identifier of the event card
     * @param era the era of the event card
     */
    public CavePainting(boolean isFinal, int PPWinner, int PPLoser, int minArtistsToWin, int id, Era era) {
        super(isFinal, PPWinner, PPLoser, minArtistsToWin, id, era);
    }

    /**
     * Resolves the event by awarding prestige points according to each player's artist count.
     *
     * @param players the players affected by the event
     * @return the event containing the prestige point changes
     */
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
