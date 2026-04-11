package it.polimi.ingsw.is26am41.Cards.Buildings.ConcreteBuildings;

import it.polimi.ingsw.is26am41.Player.BuildingContext;
import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCard;
import it.polimi.ingsw.is26am41.Enums.Era;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class ShamanicRitualDoubleWin extends BuildingCard {
    public ShamanicRitualDoubleWin(Era era, int id, int foodCost, int pointsPP) {
        super(era, id, foodCost, pointsPP);
    }

    @Override
    public void onShamanicRitual(PlayerInterface player) {
        player.getBContext().addAddedValue(BuildingContext.AddedValue.SHAMAN_DOUBLE_WIN);
    }
}
