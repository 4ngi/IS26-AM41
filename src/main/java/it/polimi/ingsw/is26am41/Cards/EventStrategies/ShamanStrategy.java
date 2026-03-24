package it.polimi.ingsw.is26am41.Cards.EventStrategies;

import it.polimi.ingsw.is26am41.Cards.EventCard;
import it.polimi.ingsw.is26am41.Player.Player;

import java.util.List;

public class ShamanStrategy implements EventStrategy {
    @Override
    public void resolve(EventCard eventCard, List<Player> players) {
        int maxStars = players.stream()
                .mapToInt(p -> p.getTribe().getShamanStars())
                .max()
                .orElse(0);
        int minStars = players.stream()
                .mapToInt(p -> p.getTribe().getShamanStars())
                .min()
                .orElse(0);

        players.stream()
                .filter(p -> p.getTribe().getShamanStars() == maxStars)
                .forEach(p -> p.addPP(eventCard.getPPWinner()));
        players.stream()
                .filter(p -> p.getTribe().getShamanStars() == minStars)
                .forEach(p -> p.addPP(-eventCard.getPPLoser()));
    }

    @Override
    public boolean isLast() {
        return false;
    }

}
