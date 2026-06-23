package it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings;


import it.polimi.ingsw.is26am41.Model.Cards.Buildings.Building;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribe;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;


/**
 * Represents a building that grants the owning player an extra card pick.
 */
public class ExtraPick extends Building {

    /**
     * Creates an extra-pick building card.
     *
     * @param era the era of the building card
     * @param id the identifier of the building card
     * @param foodCost the food cost required to acquire the building
     * @param PP the prestige points associated with the building
     */
    public ExtraPick(Era era, int id, int foodCost, int PP) {
        super(era, id, foodCost, PP);
    }

    /**
     * Grants the player the extra-pick effect when the building is added to the tribe.
     *
     * @param player the player receiving the building effect
     */
    @Override
    public void onAdditionToTribe(PlayerInterface player) {
        player.getTribe().addAddedValue(MyTribe.AddedValue.EXTRA_PICK);
    }
}
