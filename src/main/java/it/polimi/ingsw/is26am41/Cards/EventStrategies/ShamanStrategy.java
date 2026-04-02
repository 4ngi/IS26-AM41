package it.polimi.ingsw.is26am41.Cards.EventStrategies;

import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.BuildingContext;
import it.polimi.ingsw.is26am41.Cards.EventCardInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

import java.util.List;

public class ShamanStrategy implements EventStrategy {

    private int calcTotStars(PlayerInterface p) {
        int tot = p.getTribe().getShamanStars();
        if (p.getBContext().hasAddedValue(BuildingContext.AddedValue.SHAMAN_STARS_BONUS)) {
            tot += 3;
        }
        return tot;
    }

    @Override
    public void resolve(EventCardInterface eventCardInterface, List<PlayerInterface> playerInterfaces) {
        playerInterfaces.forEach(p -> p.getTribe().getBuildings().forEach(b -> b.onShamanEvent(p)));

        int maxStars = playerInterfaces.stream()
                .mapToInt(p -> calcTotStars(p))
                .max()
                .orElse(0);
        int minStars = playerInterfaces.stream()
                .mapToInt(p -> calcTotStars(p))
                .min()
                .orElse(0);

        playerInterfaces.forEach(p -> {
            int count = calcTotStars(p);
            if (count == maxStars) {
                int points = eventCardInterface.getPPWinner();
                if (p.getBContext().hasAddedValue(BuildingContext.AddedValue.SHAMAN_DOUBLE_WIN)) {
                    points *= 2;
                }
                p.addPP(points);
            }
            if (count == minStars && !p.getBContext().hasAddedValue(BuildingContext.AddedValue.SHAMAN_IMMUNITY)) {
                p.addPP(-eventCardInterface.getPPLoser());
            }
        });
    }
}