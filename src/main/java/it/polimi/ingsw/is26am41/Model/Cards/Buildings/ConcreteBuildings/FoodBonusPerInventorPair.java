package it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings;


import it.polimi.ingsw.is26am41.Model.Cards.Buildings.Building;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

/**DESCRIPTION:
 * From the moment you have this Building, take 3 Food every time you get a pair of equal Inventors.
 * Do not take Food for the couples already owned at the moment of acquisition of the Building.
 * */

public class FoodBonusPerInventorPair extends Building {

    private final int[] completedPairs;
    private boolean acquired;

    public FoodBonusPerInventorPair(Era era, int id, int foodCost, int PP) {
        super(era, id, foodCost, PP);
        completedPairs = new int[10];
        acquired = false;
    }

    @Override
    public void onCardAdded(PlayerInterface player) {
        int[] count = player.getTribe().getInventorIconCounts();
        if (!acquired) {
            for (int icon = 0; icon < 10; icon++) {
                completedPairs[icon] = count[icon] / 2;
            }
            acquired = true;
            return;
        }
        for ( int icon = 0; icon < 10; icon++) {
            int currentPairs = count[icon]/2;
            if (currentPairs > completedPairs[icon]) {
                player.addFood((currentPairs - completedPairs[icon]) * 3);
                completedPairs[icon] = currentPairs;
            }
        }
    }
}