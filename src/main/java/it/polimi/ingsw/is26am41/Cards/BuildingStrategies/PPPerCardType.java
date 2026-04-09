package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.Characters.CharacterCard;
import it.polimi.ingsw.is26am41.Cards.Characters.CharacterCardInterface;
import it.polimi.ingsw.is26am41.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class PPPerCardType implements BuildingStrategy {
    private final CharacterCardInterface characterCard;
    private final int pointsPP;

    public PPPerCardType (CharacterCardInterface characterCard, int pointsPP) {
        this.characterCard = characterCard;
        this.pointsPP = pointsPP;
    }

    @Override
    public void onEndGame(PlayerInterface player) {
        MyTribeInterface tribe = player.getTribe();
        int count = characterCard.getCountFromTribe(tribe);
        if (count > 0) {
            player.addPP(count * pointsPP);
        }
    }
}
