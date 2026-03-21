package it.polimi.ingsw.is26am41.Cards.Strategies;

import it.polimi.ingsw.is26am41.Cards.EventCard;
import it.polimi.ingsw.is26am41.Player.Player;

import java.util.List;

public class HunterStrategy implements EventStrategy {
    @Override
    public void resolve(EventCard eventCard, List<Player> players) {

    }
    @Override
    public boolean isLast() {
        return false;
    }
}
