package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.Characters.CharacterType;
import it.polimi.ingsw.is26am41.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class PPPerCardType implements BuildingStrategy {
    // TODO: da modificare il json
    private final CharacterType charType;
    private final int pointsPP;

    public PPPerCardType (CharacterType charType, int pointsPP) {
        this.charType   = charType;
        this.pointsPP = pointsPP;
    }

    @Override
    public void onEndGame(PlayerInterface player) {
        MyTribeInterface tribe = player.getTribe();
        int count = 0;

        // Mappiamo il CharacterType al metodo getter corrispondente in MyTribe
        switch (charType) {
            case HUNTER ->   count = tribe.getHunterCount();
            case ARTIST ->   count = tribe.getArtistCount();
            case SHAMAN ->   count = tribe.getShamanCount();
            case GATHERER -> count = tribe.getGathererCount();
            case BUILDER ->  count = tribe.getBuilderCount();
            case INVENTOR -> count = tribe.getInventorCount();
        }

        if (count > 0) {
            player.addPP(count * pointsPP);
        }
    }
}
