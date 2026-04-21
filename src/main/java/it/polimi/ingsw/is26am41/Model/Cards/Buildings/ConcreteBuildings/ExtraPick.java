package it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings;


import it.polimi.ingsw.is26am41.Model.Cards.Buildings.Building;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribe;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

/**DESCRIPTION:
 * After solving all actions (once that all Totems have returned to the Turn Order Tile)
 * and before the End phase of the Round, you can take 1 Character or Building Card(paying the cost)
 * from the upper row.
 * */

public class ExtraPick extends Building {

    public ExtraPick(Era era, int id, int foodCost, int PP) {
        super(era, id, foodCost, PP);
    }

    @Override
    public void onEndRound(PlayerInterface player) {
        player.getTribe().addAddedValue(MyTribe.AddedValue.EXTRA_PICK);
    }
}