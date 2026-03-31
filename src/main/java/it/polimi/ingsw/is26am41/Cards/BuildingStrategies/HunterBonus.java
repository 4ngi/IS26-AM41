package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.EventCard;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class HunterBonus implements BuildingStrategy {
    @Override
    public void onEvent(PlayerInterface player, EventCard eventCard) {
        if (!eventCard.isHunterEvent()) return;
        int count = player.getTribe().getHunterCount();
        player.addFood(count);
        player.addPP(count);
    }
}
