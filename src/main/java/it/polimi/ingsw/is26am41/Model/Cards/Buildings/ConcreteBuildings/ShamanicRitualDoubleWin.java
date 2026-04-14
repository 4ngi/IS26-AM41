package it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings;

import it.polimi.ingsw.is26am41.Model.Player.BuildingContext;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.Building;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

public class ShamanicRitualDoubleWin extends Building {
    public ShamanicRitualDoubleWin(Era era, int id, int foodCost, int PP) {
        super(era, id, foodCost, PP);
    }

    @Override
    public void onShamanicRitual(PlayerInterface player) {
        player.getBContext().addAddedValue(BuildingContext.AddedValue.SHAMAN_DOUBLE_WIN);
    }
}
