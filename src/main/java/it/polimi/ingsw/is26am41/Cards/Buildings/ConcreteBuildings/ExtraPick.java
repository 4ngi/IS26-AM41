package it.polimi.ingsw.is26am41.Cards.Buildings.ConcreteBuildings;


import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCard;
import it.polimi.ingsw.is26am41.Player.BuildingContext;
import it.polimi.ingsw.is26am41.Enums.Era;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class ExtraPick extends BuildingCard {

    public ExtraPick(Era era, int id, int foodCost, int PP) {
        super(era, id, foodCost, PP);
    }

    @Override
    public void onEndRound(PlayerInterface player) {
        player.getBContext().addAddedValue(BuildingContext.AddedValue.EXTRA_PICK);
    }
}
