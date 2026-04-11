package it.polimi.ingsw.is26am41.Cards.Buildings.ConcreteBuildings;

import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCard;
import it.polimi.ingsw.is26am41.Enums.Era;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class HuntFoodAndPrestigeBonus extends BuildingCard {
    public HuntFoodAndPrestigeBonus(Era era, int id, int foodCost, int PP) {
        super(era, id, foodCost, PP);
    }

    @Override
    public void onHunt(PlayerInterface player) {
        int count = player.getTribe().getHunterCount();
        player.addFood(count);
        player.addPP(count);
    }
}
