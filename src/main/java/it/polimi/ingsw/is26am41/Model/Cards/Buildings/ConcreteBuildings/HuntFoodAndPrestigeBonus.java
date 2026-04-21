package it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings;


import it.polimi.ingsw.is26am41.Model.Cards.Buildings.Building;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

/**DEESCRIPTION:
 * During the Hunt Event, for each Hunter in your tribe, take 1 Food and 1 additional Prestige Point.
 * */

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