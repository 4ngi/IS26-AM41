package it.polimi.ingsw.is26am41.Cards.EventStrategies;

import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.BuildingContext;
import it.polimi.ingsw.is26am41.Cards.EventCardInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

import java.util.List;

public class HunterStrategy implements EventStrategy {
    @Override
    public void resolve(EventCardInterface eventCardInterface, List<PlayerInterface> playerInterfaces) {
        for (PlayerInterface playerInterface : playerInterfaces) {
            int hunters = playerInterface.getTribe().getHunterCount();
            playerInterface.addFood(hunters);
            playerInterface.addPP(hunters * eventCardInterface.getPPWinner());
        }
    }
/*    @Override
    public boolean isLast() {
        return false;
    }*/
    @Override
    public boolean isHunterEvent() {
        return true;
    }
}
