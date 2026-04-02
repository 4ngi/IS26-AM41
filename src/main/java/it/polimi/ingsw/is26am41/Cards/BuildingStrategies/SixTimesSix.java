package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Player.PlayerInterface;

import java.util.stream.Stream;

public class SixTimesSix implements BuildingStrategy{
    /*private final int points;

    public SixTimesSix(int points) {
        this.points = points;
    }
    se voglio tenere food, allora devo mettere nel json che add 6 PP*/

    @Override
    public void onEndGame(PlayerInterface player) {
        int completedSets = Stream.of(
                        player.getTribe().getHunterCount(),   player.getTribe().getShamanCount(),
                        player.getTribe().getArtistCount(),   player.getTribe().getBuilderCount(),
                        player.getTribe().getInventorCount(), player.getTribe().getGathererCount()
                )
                .min(Integer::compare)
                .get();
        player.addPP(completedSets * 6);
    }
}
