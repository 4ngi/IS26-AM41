package it.polimi.ingsw.is26am41.Cards.Buildings.ConcreteBuildings;

import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCard;
import it.polimi.ingsw.is26am41.Enums.Era;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class PrestigeBonus extends BuildingCard {
    public PrestigeBonus(Era era, int id, int foodCost, int PP) {
        super(era, id, foodCost, PP);
    }

    @Override
    public void onEndGame(PlayerInterface player) {
        player.addPP(25);
    }
}
