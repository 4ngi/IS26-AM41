package it.polimi.ingsw.is26am41.Cards.EventStrategies;

import it.polimi.ingsw.is26am41.Cards.EventCardInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

import java.util.List;

public class HunterStrategy implements EventStrategy {
    @Override
    public void resolve(EventCardInterface eventCardInterface, List<PlayerInterface> playerInterfaces) {
        for (PlayerInterface playerInterface : playerInterfaces) {
            playerInterface.getTribe().getBuildings().forEach(b -> b.onHunterEvent(playerInterface));
            int hunters = playerInterface.getTribe().getHunterCount();
            playerInterface.addFood(hunters);
            playerInterface.addPP(hunters * eventCardInterface.getPPWinner());
        }
    }
}
