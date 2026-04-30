package it.polimi.ingsw.is26am41.Model.Cards.Events;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.ShamanicRitualResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Model.Player.MyTribe;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ShamanicRitual extends Event {
    public ShamanicRitual(boolean isFinal, int PPWinner, int PPLoser, int minArtistsToWin, int id, Era era) {
        super(isFinal, PPWinner, PPLoser, minArtistsToWin, id, era);
    }

    private int calcTotStars(PlayerInterface p) {
        int tot = p.getTribe().getShamanStars();
        if (p.getTribe().hasAddedValue(MyTribe.AddedValue.SHAMAN_STARS_BONUS)) {
            tot += 3;
        }
        return tot;
    }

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
