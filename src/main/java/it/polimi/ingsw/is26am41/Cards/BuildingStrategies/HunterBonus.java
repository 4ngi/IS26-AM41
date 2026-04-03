package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class HunterBonus implements BuildingStrategy {
    @Override
    public void onHunterEvent(PlayerInterface player) {
        int count = player.getTribe().getHunterCount();
        player.addFood(count);
        player.addPP(count);
    }
}
