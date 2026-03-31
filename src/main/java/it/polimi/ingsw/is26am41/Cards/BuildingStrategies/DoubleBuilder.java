package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class DoubleBuilder implements BuildingStrategy{
    @Override
    public void onEndGame(PlayerInterface player) {
        player.addPP(player.getTribe().getBuildersPP());
    }
}
