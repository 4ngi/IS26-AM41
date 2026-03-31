package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class AdditionalCard implements BuildingStrategy {
    @Override
    public void onEndRound(PlayerInterface player) {
        player.getBContext().addAddedValue(BuildingContext.AddedValue.EXTRA_PICK);
    }
}
