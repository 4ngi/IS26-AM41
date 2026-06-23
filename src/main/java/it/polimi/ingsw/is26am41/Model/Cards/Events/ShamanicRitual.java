package it.polimi.ingsw.is26am41.Model.Cards.Events;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.ShamanicRitualResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Model.Player.MyTribe;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


/**
 * Represents a shamanic ritual event card.
 */
public class ShamanicRitual extends Event {
    /**
     * Creates a shamanic ritual event card.
     *
     * @param isFinal whether this is a final event
     * @param PPWinner the prestige points awarded to players with the most stars
     * @param PPLoser the prestige points awarded to players with the fewest stars
     * @param minArtistsToWin the minimum number of artists required to succeed
     * @param id the identifier of the event card
     * @param era the era of the event card
     */
    public ShamanicRitual(boolean isFinal, int PPWinner, int PPLoser, int minArtistsToWin, int id, Era era) {
        super(isFinal, PPWinner, PPLoser, minArtistsToWin, id, era);
    }

    /**
     * Calculates the total shaman stars available to a player, including bonuses.
     *
     * @param p the player whose stars are calculated
     * @return the player's total shaman stars
     */
    private int calcTotStars(PlayerInterface p) {
        int tot = p.getTribe().getShamanStars();
        if (p.getTribe().hasAddedValue(MyTribe.AddedValue.SHAMAN_STARS_BONUS)) {
            tot += 3;
        }
        return tot;
    }

    /**
     * Resolves the ritual by rewarding players with the most stars and penalizing
     * eligible players with the fewest stars.
     *
     * @param players the players affected by the event
     * @return the event containing the resulting prestige point changes
     */
    @Override
    public GameEventInterface resolveEvent(List<PlayerInterface> players) {

        // for deltas
        Map<String, Integer> winners =  new LinkedHashMap<>();
        Map<String, Integer> losers =  new LinkedHashMap<>();

        int maxStars = players.stream()
                .mapToInt(p -> calcTotStars(p))
                .max()
                .orElse(0);
        int minStars = players.stream()
                .mapToInt(p -> calcTotStars(p))
                .min()
                .orElse(0);

        players.forEach(p -> {
            int count = calcTotStars(p);
            if (count == maxStars) {
                int points = PPWinner;
                if (p.getTribe().hasAddedValue(MyTribe.AddedValue.SHAMAN_DOUBLE_WIN)) points *= 2;
                p.addPP(points);
                winners.put(p.getNickname(), points);
            }
            if (count == minStars && !p.getTribe().hasAddedValue(MyTribe.AddedValue.SHAMAN_IMMUNITY)) {
                p.addPP(PPLoser);
                losers.put(p.getNickname(), PPLoser);
            }
        });

        return new ShamanicRitualResolvedEvent(winners, losers);
    }
}
