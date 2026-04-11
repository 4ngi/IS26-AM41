package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.Characters.CharacterType;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class PPPerCardType implements BuildingStrategy {
    private final CharacterType character;
    private final int pointsPP;

    public PPPerCardType (CharacterType character, int pointsPP) {
        this.character = character;
        this.pointsPP = pointsPP;
    }

    @Override
    public void onEndGame(PlayerInterface player) {
        int count = player.getTribe().getCountByType(character);
        if (count > 0) {
            player.addPP(count * pointsPP);
        }
    }
}
