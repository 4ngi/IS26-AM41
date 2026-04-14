package it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings;

import it.polimi.ingsw.is26am41.Model.Cards.Buildings.Building;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

public class HuntFoodAndPrestigeBonus extends Building {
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
