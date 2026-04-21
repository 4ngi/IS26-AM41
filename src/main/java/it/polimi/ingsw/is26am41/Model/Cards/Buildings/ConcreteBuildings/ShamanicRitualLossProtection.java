package it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings;


import it.polimi.ingsw.is26am41.Model.Cards.Buildings.Building;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribe;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

/**DESCRIPTION:
 * During the Shamanic Ritual Event, don't lose Prestige Points if you have fewer stars than other players.
 * */

public class ShamanicRitualLossProtection extends Building {
    public ShamanicRitualLossProtection(Era era, int id, int foodCost, int PP) {
        super(era, id, foodCost, PP);
    }

    @Override
    public void onAdditionToTribe(PlayerInterface player) {
        player.getTribe().addAddedValue(MyTribe.AddedValue.SHAMAN_IMMUNITY);
    }
}