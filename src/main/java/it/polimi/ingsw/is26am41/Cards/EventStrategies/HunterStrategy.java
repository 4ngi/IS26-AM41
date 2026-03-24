package it.polimi.ingsw.is26am41.Cards.EventStrategies;

import it.polimi.ingsw.is26am41.Cards.EventCard;
import it.polimi.ingsw.is26am41.Player.Player;

import java.util.List;

public class HunterStrategy implements EventStrategy {
    @Override
    public void resolve(EventCard eventCard, List<Player> players) {
        for (Player player : players) {
            int hunters = player.getTribe().getHunterCount();
            player.addFood(hunters);
            player.addPP(hunters * eventCard.getPPWinner());
        }
    }
    @Override
    public boolean isLast() {
        return false;
    }
}
