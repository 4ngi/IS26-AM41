package it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings;


import it.polimi.ingsw.is26am41.Model.Cards.Buildings.Building;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribe;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

/**DESCRIPTION:
 * During the Shamanic Ritual Event, if you win or tie the Event,
 * earn the double the Prestige Points indicated.
 * */

public class ShamanicRitualDoubleWin extends Building {
    public ShamanicRitualDoubleWin(Era era, int id, int foodCost, int pointsPP) {
        super(era, id, foodCost, pointsPP);
    }

    @Override
    public void onAdditionToTribe(PlayerInterface player) {
        player.getTribe().addAddedValue(MyTribe.AddedValue.SHAMAN_DOUBLE_WIN);
    }
}