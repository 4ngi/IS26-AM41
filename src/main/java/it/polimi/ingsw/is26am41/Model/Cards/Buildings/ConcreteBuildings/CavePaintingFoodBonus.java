package it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings;


import it.polimi.ingsw.is26am41.Model.Cards.Buildings.Building;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

/**DESCRIPTION:
 * During the Cave Painting Event, take 1 Food for every Artist in your tribe.
 * */

public class CavePaintingFoodBonus extends Building {

    public CavePaintingFoodBonus(Era era, int id, int foodCost, int PP) {
        super(era, id, foodCost, PP);
    }

    @Override
    public void onCavePainting(PlayerInterface player) {
        player.addFood(player.getTribe().getArtistCount());
    }
}