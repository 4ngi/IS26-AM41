package it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings;


import it.polimi.ingsw.is26am41.Model.Cards.Buildings.Building;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

/**DESCRIPTION:
 * At the end of the game, earn 25 Prestige Points.
 * */

public class PrestigeBonus extends Building {
    public PrestigeBonus(Era era, int id, int foodCost, int PP) {
        super(era, id, foodCost, PP);
    }

    @Override
    public void onEndGame(PlayerInterface player) {
        player.addPP(25);
    }
}