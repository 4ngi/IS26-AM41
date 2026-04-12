package it.polimi.ingsw.is26am41.Cards.Events;

import it.polimi.ingsw.is26am41.Player.BuildingContext;
import it.polimi.ingsw.is26am41.Enums.Era;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

import java.util.List;

public class ShamanicRitual extends EventCard{
    public ShamanicRitual(boolean isFinal, int PPWinner, int PPLoser, int minArtistsToWin, int id, Era era, int minPlayers) {
        super(isFinal, PPWinner, PPLoser, minArtistsToWin, id, era, minPlayers);
    }

    private int calcTotStars(PlayerInterface p) {
        int tot = p.getTribe().getShamanStars();
        if (p.getBContext().hasAddedValue(BuildingContext.AddedValue.SHAMAN_STARS_BONUS)) {
            tot += 3;
        }
        return tot;
    }

    @Override
    public void resolveEvent(List<PlayerInterface> players) {
        players.forEach(p -> p.getTribe().getBuildings().forEach(b -> b.onShamanicRitual(p)));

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
                if (p.getBContext().hasAddedValue(BuildingContext.AddedValue.SHAMAN_DOUBLE_WIN)) {
                    points *= 2;
                }
                p.addPP(points);
            }
            if (count == minStars && !p.getBContext().hasAddedValue(BuildingContext.AddedValue.SHAMAN_IMMUNITY)) {
                p.addPP(PPLoser);
            }
        });
    }
}
