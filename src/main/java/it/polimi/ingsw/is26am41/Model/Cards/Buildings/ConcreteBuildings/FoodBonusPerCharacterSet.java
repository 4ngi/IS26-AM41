package it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings;



import it.polimi.ingsw.is26am41.Model.Cards.Buildings.Building;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.stream.Stream;

/**DESCRIPTION:
 * From the moment you have this Building, take 5 Food each time you complete
 * a set of 6 Character cards of different types.
 * Do not take Food for sets possibly already completed at the time of acquisition of the Building.
 * */

public class FoodBonusPerCharacterSet extends Building {

    private int madeSets = 0;
    private boolean acquired = false;

    public FoodBonusPerCharacterSet(Era era, int id, int foodCost, int pointsPP) {
        super(era, id, foodCost, pointsPP);
    }

    @Override
    public void onCardAdded(PlayerInterface player) {
        int currMin = Stream.of(
                        player.getTribe().getHunterCount(),   player.getTribe().getShamanCount(),
                        player.getTribe().getArtistCount(),   player.getTribe().getBuilderCount(),
                        player.getTribe().getInventorCount(), player.getTribe().getGathererCount()
                )
                .min(Integer::compare)
                .get();
        if (!acquired) {
            madeSets = currMin;
            acquired = true;
            return;
        }
        if (currMin > madeSets) {
            player.addFood(5*(currMin-madeSets));
            madeSets = currMin;
        }
    }
}
