package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class PPBonus implements BuildingStrategy {
    /*private final int points;

    public PPBonus(int points) {
        this.points = points;
    }*/

    @Override
    public void onEndGame(PlayerInterface player) {
        player.addPP(25);
    }
}
