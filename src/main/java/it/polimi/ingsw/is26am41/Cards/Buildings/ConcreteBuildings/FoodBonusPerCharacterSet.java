package it.polimi.ingsw.is26am41.Cards.Buildings.ConcreteBuildings;

import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCard;
import it.polimi.ingsw.is26am41.Enums.Era;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

import java.util.stream.Stream;

public class FoodBonusPerCharacterSet extends BuildingCard {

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
