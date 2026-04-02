package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class ShamanDoubleWin implements BuildingStrategy{
    @Override
    public void onShamanEvent(PlayerInterface player) {
        player.getBContext().addAddedValue(BuildingContext.AddedValue.SHAMAN_DOUBLE_WIN);
    }
}
