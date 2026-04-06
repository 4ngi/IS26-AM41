package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.Characters.CharacterCardInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class SustenanceDiscount implements  BuildingStrategy {
    private final CharacterCardInterface characterCard;
    private int prevCount = 0;
    //basta solo un int previousCount: ogni tipo tiene traccia

    public SustenanceDiscount(CharacterCardInterface characterCard) {
        this.characterCard = characterCard;
    }

    @Override
    public void onSusEvent(PlayerInterface player) {
        int currCount = characterCard.getCountFromTribe(player.getTribe());
        int toAdd = currCount - prevCount;
        if (toAdd > 0) {
            player.getBContext().addSusDiscount(toAdd);
            prevCount = currCount;
        }
    }
}