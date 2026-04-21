package it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings;


import it.polimi.ingsw.is26am41.Model.Cards.Buildings.Building;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribe;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

/**description:
 * During the Shamanic Ritual Event, your tribe has 3 additional icons.
 * */

public class ShamanicRitualStarBonus extends Building {
    public ShamanicRitualStarBonus(Era era, int id, int foodCost, int pointsPP) {
        super(era, id, foodCost, pointsPP);
    }

    @Override
    public void onAdditionToTribe(PlayerInterface player) {
        player.getTribe().addAddedValue(MyTribe.AddedValue.SHAMAN_STARS_BONUS);
    }
}