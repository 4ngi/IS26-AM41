package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Player.PlayerInterface;
import java.util.stream.Stream;

public class SixTimesFive implements BuildingStrategy {
    private int madeSets = 0;
    private boolean acquired = false;
    /*private final int food;

    public SixTimesFive(int food) {
        this.food = food;
    }
     se voglio tenere food, allora devo mettere nel json che add 5 food*/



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
