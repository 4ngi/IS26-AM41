package it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings;


import it.polimi.ingsw.is26am41.Model.Cards.Buildings.Building;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.stream.Stream;

/**DESCRIPTION:
 * At the end of the game, earn 6 Prestige Points for each set of 6 Character Cards
 * */

public class PrestigeBonusPerCharacterSet extends Building {
    public PrestigeBonusPerCharacterSet(Era era, int id, int foodCost, int pointsPP) {
        super(era, id, foodCost, pointsPP);
    }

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