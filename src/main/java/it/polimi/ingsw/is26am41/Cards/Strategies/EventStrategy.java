package it.polimi.ingsw.is26am41.Cards.Strategies;

import it.polimi.ingsw.is26am41.Cards.EventCard;
import it.polimi.ingsw.is26am41.Player.Player;

import java.util.ArrayList;
import java.util.List;

public interface EventStrategy {
    void resolve(EventCard eventCard, List<Player> players );
    boolean isLast();
}
