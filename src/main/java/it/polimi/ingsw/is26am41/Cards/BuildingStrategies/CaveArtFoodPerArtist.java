package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.EventCard;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class CaveArtFoodPerArtist implements BuildingStrategy {
    @Override
    public void onEvent(PlayerInterface player, EventCard eventCard) {
        if (!eventCard.isArtistEvent()) return;
        player.addFood(player.getTribe().getArtistCount());
    }
}
