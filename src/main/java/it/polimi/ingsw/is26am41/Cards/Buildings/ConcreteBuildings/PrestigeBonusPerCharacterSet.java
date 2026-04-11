package it.polimi.ingsw.is26am41.Cards.Buildings.ConcreteBuildings;

import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCard;
import it.polimi.ingsw.is26am41.Enums.Era;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

import java.util.stream.Stream;

public class PrestigeBonusPerCharacterSet extends BuildingCard {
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
