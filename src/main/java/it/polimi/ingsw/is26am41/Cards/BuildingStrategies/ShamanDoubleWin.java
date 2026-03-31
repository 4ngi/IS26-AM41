package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.EventCard;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class ShamanDoubleWin implements BuildingStrategy{
    @Override
    public void onEvent(PlayerInterface player, EventCard eventCard) {
        if (!eventCard.isShamanEvent()) return;
        player.getBContext().addAddedValue(BuildingContext.AddedValue.SHAMAN_DOUBLE_WIN);
    }
}
