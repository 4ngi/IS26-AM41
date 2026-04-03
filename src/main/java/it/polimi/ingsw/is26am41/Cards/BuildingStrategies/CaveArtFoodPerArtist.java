package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class CaveArtFoodPerArtist implements BuildingStrategy {
    @Override
    public void onArtistEvent(PlayerInterface player) {
        player.addFood(player.getTribe().getArtistCount());
    }
}
