package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.Characters.CharacterType;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class SustenanceDiscount implements  BuildingStrategy {
    private final CharacterType character;
    private int prevCount = 0;
    //basta solo un int previousCount: ogni tipo tiene traccia

    public SustenanceDiscount(CharacterType character) {
        this.character = character;
    }

    @Override
    public void onSusEvent(PlayerInterface player) {
        int currCount = player.getTribe().getCountByType(character);
        int toAdd = currCount - prevCount;
        if (toAdd > 0) {
            player.getBContext().addSusDiscount(toAdd);
            prevCount = currCount;
        }
    }
}