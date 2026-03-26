package it.polimi.ingsw.is26am41.Cards.EventStrategies;

import it.polimi.ingsw.is26am41.Cards.EventCardInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

import java.util.List;

public class ShamanStrategy implements EventStrategy {
    @Override
    public void resolve(EventCardInterface eventCardInterface, List<PlayerInterface> playerInterfaces) {
        int maxStars = playerInterfaces.stream()
                .mapToInt(p -> p.getTribe().getShamanStars())
                .max()
                .orElse(0);
        int minStars = playerInterfaces.stream()
                .mapToInt(p -> p.getTribe().getShamanStars())
                .min()
                .orElse(0);

        playerInterfaces.stream()
                .filter(p -> p.getTribe().getShamanStars() == maxStars)
                .forEach(p -> p.addPP(eventCardInterface.getPPWinner()));
        playerInterfaces.stream()
                .filter(p -> p.getTribe().getShamanStars() == minStars)
                .forEach(p -> p.addPP(-eventCardInterface.getPPLoser()));
    }

    @Override
    public boolean isLast() {
        return false;
    }

}
