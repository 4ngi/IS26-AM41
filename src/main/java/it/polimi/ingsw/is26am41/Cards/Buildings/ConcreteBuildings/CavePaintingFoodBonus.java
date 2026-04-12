package it.polimi.ingsw.is26am41.Cards.Buildings.ConcreteBuildings;

import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCard;
import it.polimi.ingsw.is26am41.Enums.Era;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class CavePaintingFoodBonus extends BuildingCard {

    public CavePaintingFoodBonus(Era era, int id, int foodCost, int PP) {
        super(era, id, foodCost, PP);
    }

    @Override
    public void onCavePainting(PlayerInterface player) {
        player.addFood(player.getTribe().getArtistCount());
    }
}
