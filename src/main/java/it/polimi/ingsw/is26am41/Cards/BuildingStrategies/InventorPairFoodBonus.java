package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class InventorPairFoodBonus implements BuildingStrategy {
    private final int[] completedPairs = new int[10];
    /*private final int food;

    public InventorPairFoodBonus(int food) {
        this.food = food;
    }
     se voglio tenere food, allora devo mettere nel json che add 3 food*/

    @Override
    public void onCardAdded(PlayerInterface player) {
        int[] count = player.getTribe().getInventorIconCounts();
        for ( int icon = 0; icon < 10; icon++) {
            int currentPairs = count[icon]/2;
            if (currentPairs > completedPairs[icon]) {
                player.addFood((currentPairs - completedPairs[icon]) * 3);
                completedPairs[icon] = currentPairs;
            }
        }
    }
}